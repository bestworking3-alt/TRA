package com.example.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.TempDemoTrades
import com.example.data.TradeEntity
import com.example.data.TradeRepository
import com.example.ui.info.InfoTopic
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class TradeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TradeRepository
    private val prefs: SharedPreferences = application.getSharedPreferences("tradesway_user_settings", Context.MODE_PRIVATE)

    val trades: StateFlow<List<TradeEntity>>

    private val _selectedTab = MutableStateFlow(0) // 0: Home, 1: Add, 2: History, 3: Behaviour, 4: My Trader
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Capital & Risk Configuration with Persistence
    private val _startingCapital = MutableStateFlow(prefs.getFloat(KEY_STARTING_CAPITAL, 100000.0f).toDouble())
    val startingCapital: StateFlow<Double> = _startingCapital.asStateFlow()

    private val _riskPercentPerTrade = MutableStateFlow(prefs.getFloat(KEY_RISK_PERCENT, 1.0f).toDouble())
    val riskPercentPerTrade: StateFlow<Double> = _riskPercentPerTrade.asStateFlow()

    private val _dailyLossLimit = MutableStateFlow(prefs.getFloat(KEY_DAILY_LOSS_LIMIT, 5000.0f).toDouble())
    val dailyLossLimit: StateFlow<Double> = _dailyLossLimit.asStateFlow()

    private val _dailyQuotaLimit = MutableStateFlow(prefs.getInt(KEY_DAILY_QUOTA, 3))
    val dailyQuotaLimit: StateFlow<Int> = _dailyQuotaLimit.asStateFlow()

    private val _isTerminalLockoutEnabled = MutableStateFlow(prefs.getBoolean(KEY_LOCKOUT_ENABLED, true))
    val isTerminalLockoutEnabled: StateFlow<Boolean> = _isTerminalLockoutEnabled.asStateFlow()

    // Desktop-only trading warning banner visibility (shows on fresh app open)
    private val _showDesktopWarning = MutableStateFlow(true)
    val showDesktopWarning: StateFlow<Boolean> = _showDesktopWarning.asStateFlow()

    // Temporary 20-Trade Demo Data indicator (easily removable in 1 tap)
    private val _isDemoDataActive = MutableStateFlow(prefs.getBoolean(KEY_TEMP_DEMO_ACTIVE, false))
    val isDemoDataActive: StateFlow<Boolean> = _isDemoDataActive.asStateFlow()

    // Custom Persisted Non-Negotiable Trading Rules
    private val _userRules = MutableStateFlow(loadPersistedRules())
    val userRules: StateFlow<List<TradingRule>> = _userRules.asStateFlow()

    // EMERGENCY TILT GUARD & 15-MINUTE TIMEOUT OVERLAY STATE
    private val _isTiltGuardActive = MutableStateFlow(false)
    val isTiltGuardActive: StateFlow<Boolean> = _isTiltGuardActive.asStateFlow()

    private val _tiltTriggerReason = MutableStateFlow("")
    val tiltTriggerReason: StateFlow<String> = _tiltTriggerReason.asStateFlow()

    private val _tiltRemainingSeconds = MutableStateFlow(RESET_TIMEOUT_SECONDS)
    val tiltRemainingSeconds: StateFlow<Int> = _tiltRemainingSeconds.asStateFlow()

    private val _isTiltOverridden = MutableStateFlow(false)
    val isTiltOverridden: StateFlow<Boolean> = _isTiltOverridden.asStateFlow()

    private val _showTiltModal = MutableStateFlow(false)
    val showTiltModal: StateFlow<Boolean> = _showTiltModal.asStateFlow()

    private var tiltTimerJob: Job? = null

    // Fast 0.5s Action Loader State (Tab switches are instant; major actions take 0.5s max)
    private val _isLoadingAction = MutableStateFlow(false)
    val isLoadingAction: StateFlow<Boolean> = _isLoadingAction.asStateFlow()

    private var actionLoadingJob: Job? = null
    private var pendingActionCallback: (suspend () -> Unit)? = null

    // Info (i) Details System with English / Hindi Toggle
    private val _currentInfoTopic = MutableStateFlow<InfoTopic?>(null)
    val currentInfoTopic: StateFlow<InfoTopic?> = _currentInfoTopic.asStateFlow()

    private val _infoLanguage = MutableStateFlow(prefs.getString(KEY_INFO_LANGUAGE, "EN") ?: "EN")
    val infoLanguage: StateFlow<String> = _infoLanguage.asStateFlow()

    init {
        val tradeDao = AppDatabase.getInstance(application).tradeDao()
        repository = TradeRepository(tradeDao)
        trades = repository.allTrades.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        seedTemp20DemoTradesIfNeeded()
    }

    private fun seedTemp20DemoTradesIfNeeded() {
        val alreadySeeded = prefs.getBoolean(KEY_TEMP_DEMO_SEEDED, false)
        if (!alreadySeeded) {
            viewModelScope.launch {
                repository.clearAllTrades()
                TempDemoTrades.build20Trades().forEach { trade ->
                    repository.insertTrade(trade)
                }
                prefs.edit()
                    .putBoolean(KEY_TEMP_DEMO_SEEDED, true)
                    .putBoolean(KEY_TEMP_DEMO_ACTIVE, true)
                    .apply()
                _isDemoDataActive.value = true
            }
        }
    }

    private fun loadPersistedRules(): List<TradingRule> {
        val serialized = prefs.getString(KEY_CUSTOM_RULES, null)
        if (serialized.isNullOrBlank()) {
            return listOf(
                TradingRule("Never move Stop Loss once set", true),
                TradingRule("Max 3 trades per session", true),
                TradingRule("Risk maximum 1% per trade", true),
                TradingRule("No revenge trading after a loss", true),
                TradingRule("Trade only on Computer / Desktop", true)
            )
        }
        return serialized.split(RULE_ENTRY_SEP)
            .mapNotNull { entry ->
                val parts = entry.split(RULE_FIELD_SEP)
                if (parts.size == 2 && parts[0].isNotBlank()) {
                    TradingRule(title = parts[0], isCompleted = parts[1] == "1")
                } else null
            }
            .ifEmpty {
                listOf(
                    TradingRule("Never move Stop Loss once set", true),
                    TradingRule("Risk maximum 1% per trade", true)
                )
            }
    }

    private fun persistRules(rules: List<TradingRule>) {
        val serialized = rules.joinToString(RULE_ENTRY_SEP) { rule ->
            val safeTitle = rule.title.replace(RULE_ENTRY_SEP, " ").replace(RULE_FIELD_SEP, " ")
            "$safeTitle$RULE_FIELD_SEP${if (rule.isCompleted) "1" else "0"}"
        }
        prefs.edit().putString(KEY_CUSTOM_RULES, serialized).apply()
    }

    fun dismissDesktopWarning() {
        _showDesktopWarning.value = false
    }

    /**
     * Instant tab switching (zero blocking delay, responsive UX).
     */
    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    /**
     * Instant execution for all persistence actions (loading overlay removed per user request).
     */
    fun executeActionWithBriefLoader(
        durationMs: Long = 0L,
        action: suspend () -> Unit
    ) {
        actionLoadingJob?.cancel()
        _isLoadingAction.value = false
        actionLoadingJob = viewModelScope.launch {
            action()
        }
    }

    fun skipLoading() {
        _isLoadingAction.value = false
    }

    // Info Details Dialog Methods
    fun showInfo(topic: InfoTopic) {
        _currentInfoTopic.value = topic
    }

    fun dismissInfo() {
        _currentInfoTopic.value = null
    }

    fun setInfoLanguage(lang: String) {
        val safeLang = if (lang.equals("HI", ignoreCase = true)) "HI" else "EN"
        _infoLanguage.value = safeLang
        prefs.edit().putString(KEY_INFO_LANGUAGE, safeLang).apply()
    }

    fun setDailyQuota(limit: Int) {
        val clamped = limit.coerceIn(1, 10)
        _dailyQuotaLimit.value = clamped
        prefs.edit().putInt(KEY_DAILY_QUOTA, clamped).apply()
    }

    fun updateCapitalArchitecture(
        startingCap: Double,
        riskPct: Double,
        dailyLoss: Double,
        maxTrades: Int,
        lockoutEnabled: Boolean
    ) {
        val sCap = startingCap.coerceAtLeast(1000.0)
        val rPct = riskPct.coerceIn(0.5, 5.0)
        val dLoss = dailyLoss.coerceAtLeast(100.0)
        val mTrades = maxTrades.coerceIn(1, 10)

        _startingCapital.value = sCap
        _riskPercentPerTrade.value = rPct
        _dailyLossLimit.value = dLoss
        _dailyQuotaLimit.value = mTrades
        _isTerminalLockoutEnabled.value = lockoutEnabled

        prefs.edit()
            .putFloat(KEY_STARTING_CAPITAL, sCap.toFloat())
            .putFloat(KEY_RISK_PERCENT, rPct.toFloat())
            .putFloat(KEY_DAILY_LOSS_LIMIT, dLoss.toFloat())
            .putInt(KEY_DAILY_QUOTA, mTrades)
            .putBoolean(KEY_LOCKOUT_ENABLED, lockoutEnabled)
            .apply()
    }

    fun toggleRule(index: Int) {
        val current = _userRules.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(isCompleted = !current[index].isCompleted)
            _userRules.value = current
            persistRules(current)
        }
    }

    fun addRule(ruleTitle: String) {
        val trimmed = ruleTitle.trim()
        if (trimmed.isEmpty()) return
        val updated = _userRules.value + TradingRule(title = trimmed, isCompleted = true)
        _userRules.value = updated
        persistRules(updated)
    }

    fun removeRule(index: Int) {
        val current = _userRules.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _userRules.value = current
            persistRules(current)
        }
    }

    fun saveTrade(trade: TradeEntity) {
        executeActionWithBriefLoader(durationMs = 500L) {
            repository.insertTrade(trade)

            // Trigger C: User just logged a trade flagged with isRevenge = true or isSlMoved = true
            if (trade.isRevenge || trade.isSlMoved) {
                val violation = if (trade.isRevenge && trade.isSlMoved) {
                    "Revenge Entry + Stop-Loss Manipulation"
                } else if (trade.isRevenge) {
                    "Revenge Entry Violation"
                } else {
                    "Stop-Loss Manipulation Violation"
                }
                armTiltGuard("Trigger C: High-Risk Emotional Meltdown ($violation) detected on latest trade.")
            } else {
                // Check Trigger A (Daily loss breach) and Trigger B (Quota breach)
                val currentTodayTrades = todayTrades.value
                val updatedTodayTrades = currentTodayTrades + trade
                val updatedLoss = updatedTodayTrades.sumOf { it.netPnL }
                val lossLimit = _dailyLossLimit.value
                val quotaLimit = _dailyQuotaLimit.value

                if (updatedLoss < 0 && kotlin.math.abs(updatedLoss) >= lossLimit) {
                    armTiltGuard(
                        "Trigger A: Daily Loss Limit Breached (-₹${String.format("%.2f", kotlin.math.abs(updatedLoss))} exceeded ₹${String.format("%.2f", lossLimit)} limit)."
                    )
                } else if (updatedTodayTrades.size >= quotaLimit && _isTerminalLockoutEnabled.value) {
                    armTiltGuard(
                        "Trigger B: Daily Trade Quota Reached (${updatedTodayTrades.size}/$quotaLimit trades logged)."
                    )
                }
            }

            // Auto switch to Behaviour Report so user immediately sees their updated audit, or History
            _selectedTab.value = 2
        }
    }

    fun deleteTrade(trade: TradeEntity) {
        viewModelScope.launch {
            repository.deleteTrade(trade)
        }
    }

    fun clearAllTrades() {
        resetJournalToZero()
    }

    fun loadDummyTrades() {
        executeActionWithBriefLoader(durationMs = 300L) {
            repository.clearAllTrades()
            TempDemoTrades.build20Trades().forEach { trade ->
                repository.insertTrade(trade)
            }
            prefs.edit()
                .putBoolean(KEY_TEMP_DEMO_SEEDED, true)
                .putBoolean(KEY_TEMP_DEMO_ACTIVE, true)
                .apply()
            _isDemoDataActive.value = true
            _isTiltGuardActive.value = false
            _showTiltModal.value = false
            _isTiltOverridden.value = false
            _tiltRemainingSeconds.value = RESET_TIMEOUT_SECONDS
            tiltTimerJob?.cancel()
            tiltTimerJob = null
        }
    }

    fun removeDummyTrades() {
        executeActionWithBriefLoader(durationMs = 300L) {
            repository.clearAllTrades()
            prefs.edit()
                .putBoolean(KEY_TEMP_DEMO_SEEDED, true)
                .putBoolean(KEY_TEMP_DEMO_ACTIVE, false)
                .apply()
            _isDemoDataActive.value = false
            _isTiltGuardActive.value = false
            _showTiltModal.value = false
            _isTiltOverridden.value = false
            _tiltRemainingSeconds.value = RESET_TIMEOUT_SECONDS
            tiltTimerJob?.cancel()
            tiltTimerJob = null
        }
    }

    fun toggleDummyTrades() {
        if (_isDemoDataActive.value && trades.value.isNotEmpty()) {
            removeDummyTrades()
        } else {
            loadDummyTrades()
        }
    }

    fun resetJournalToZero() {
        executeActionWithBriefLoader(durationMs = 500L) {
            repository.clearAllTrades()
            prefs.edit()
                .putBoolean(KEY_TEMP_DEMO_SEEDED, true)
                .putBoolean(KEY_TEMP_DEMO_ACTIVE, false)
                .apply()
            _isDemoDataActive.value = false
            _isTiltGuardActive.value = false
            _showTiltModal.value = false
            _isTiltOverridden.value = false
            _tiltRemainingSeconds.value = RESET_TIMEOUT_SECONDS
            tiltTimerJob?.cancel()
            tiltTimerJob = null
            _selectedTab.value = 0
        }
    }

    // Tilt Guard Protocol Control
    fun armTiltGuard(reason: String) {
        if (_isTiltOverridden.value) return
        _tiltTriggerReason.value = reason
        _isTiltGuardActive.value = true
        _showTiltModal.value = true
        startTiltTimer()
    }

    fun openTiltModal() {
        _showTiltModal.value = true
    }

    fun dismissTiltModal() {
        _showTiltModal.value = false
    }

    fun overrideTiltGuard(typedSentence: String): Boolean {
        val normalizedExpected = CONFIRMATION_OVERRIDE_PHRASE.trim()
        val normalizedActual = typedSentence.trim()
        if (normalizedActual.equals(normalizedExpected, ignoreCase = false)) {
            _isTiltOverridden.value = true
            _isTiltGuardActive.value = false
            _showTiltModal.value = false
            tiltTimerJob?.cancel()
            tiltTimerJob = null
            return true
        }
        return false
    }

    private fun startTiltTimer() {
        if (tiltTimerJob != null && tiltTimerJob?.isActive == true) return
        _tiltRemainingSeconds.value = RESET_TIMEOUT_SECONDS
        tiltTimerJob = viewModelScope.launch {
            while (_tiltRemainingSeconds.value > 0 && !_isTiltOverridden.value) {
                delay(1000L)
                _tiltRemainingSeconds.value -= 1
            }
            if (_tiltRemainingSeconds.value <= 0) {
                _isTiltGuardActive.value = false
                _showTiltModal.value = false
            }
        }
    }

    // Computed Stats
    val todayTrades: StateFlow<List<TradeEntity>> = combine(trades) { allTradesList ->
        val list = allTradesList.firstOrNull() ?: emptyList()
        val calendar = Calendar.getInstance()
        val todayYear = calendar.get(Calendar.YEAR)
        val todayDay = calendar.get(Calendar.DAY_OF_YEAR)

        list.filter { trade ->
            val tradeCal = Calendar.getInstance().apply { timeInMillis = trade.timestamp }
            tradeCal.get(Calendar.YEAR) == todayYear && tradeCal.get(Calendar.DAY_OF_YEAR) == todayDay
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayNetPnL: StateFlow<Double> = combine(todayTrades) { list ->
        list[0].sumOf { it.netPnL }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalNetPnL: StateFlow<Double> = combine(trades) { list ->
        list[0].sumOf { it.netPnL }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val overallWinRate: StateFlow<Int> = combine(trades) { list ->
        val all = list[0]
        if (all.isEmpty()) 0 else ((all.count { it.netPnL > 0 }.toDouble() / all.size) * 100).toInt()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalBehaviorLeakCost: StateFlow<Double> = combine(trades) { list ->
        list[0].sumOf { it.behaviorCost }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val currentCapital: StateFlow<Double> = combine(trades, startingCapital) { all: List<TradeEntity>, startCap: Double ->
        startCap + all.sumOf { it.netPnL }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100000.0)

    val maxLossPerTradeRupees: StateFlow<Double> = combine(startingCapital, riskPercentPerTrade) { cap: Double, pct: Double ->
        (cap * pct) / 100.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1000.0)

    val isLockoutActive: StateFlow<Boolean> = combine(
        todayTrades,
        dailyQuotaLimit,
        todayNetPnL,
        dailyLossLimit,
        isTerminalLockoutEnabled,
        isTiltGuardActive,
        isTiltOverridden
    ) { args: Array<Any> ->
        val today = args[0] as List<TradeEntity>
        val quota = args[1] as Int
        val todayPnl = args[2] as Double
        val maxLossLimit = args[3] as Double
        val lockoutEnabled = args[4] as Boolean
        val tiltActive = args[5] as Boolean
        val tiltOverridden = args[6] as Boolean

        if (tiltActive && !tiltOverridden) {
            true
        } else if (!lockoutEnabled) {
            false
        } else {
            val quotaBreached = today.size >= quota
            val lossBreached = todayPnl < 0 && kotlin.math.abs(todayPnl) >= maxLossLimit
            quotaBreached || lossBreached
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val disciplineIndex: StateFlow<Int> = combine(trades, todayTrades, dailyQuotaLimit) { all: List<TradeEntity>, today: List<TradeEntity>, quota: Int ->
        if (all.isEmpty()) {
            100
        } else {
            val disciplinedCount = all.count { it.isDisciplined }
            var baseScore = (disciplinedCount.toDouble() / all.size.toDouble() * 100).toInt()
            if (today.size > quota) {
                val excess = today.size - quota
                baseScore = (baseScore - (excess * 15)).coerceAtLeast(0)
            }
            baseScore.coerceIn(0, 100)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    companion object {
        const val CONFIRMATION_OVERRIDE_PHRASE = "I understand I am tilted and risking my hard-earned capital against my pre-set rules."
        const val RESET_TIMEOUT_SECONDS = 900 // 15:00 minutes

        private const val KEY_STARTING_CAPITAL = "pref_starting_capital"
        private const val KEY_RISK_PERCENT = "pref_risk_percent"
        private const val KEY_DAILY_LOSS_LIMIT = "pref_daily_loss_limit"
        private const val KEY_DAILY_QUOTA = "pref_daily_quota"
        private const val KEY_LOCKOUT_ENABLED = "pref_lockout_enabled"
        private const val KEY_INFO_LANGUAGE = "pref_info_language"
        private const val KEY_CUSTOM_RULES = "pref_custom_rules"
        private const val KEY_TEMP_DEMO_SEEDED = "pref_temp_20_demo_seeded_v1"
        private const val KEY_TEMP_DEMO_ACTIVE = "pref_temp_20_demo_active_v1"
        private const val RULE_ENTRY_SEP = "|||"
        private const val RULE_FIELD_SEP = ":::"
    }
}

data class TradingRule(
    val title: String,
    val isCompleted: Boolean
)
