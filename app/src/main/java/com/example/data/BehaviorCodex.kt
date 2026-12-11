package com.example.data

import java.util.Calendar

enum class BehaviorCategory {
    ENTRY_BIAS,
    EXIT_STOP_LOSS,
    POSITION_SIZING,
    EMOTIONAL_TILT,
    COGNITIVE_DISTORTION
}

data class BehaviorCodexItem(
    val code: String,              // Internal engine identifier only (never displayed in UI)
    val title: String,             // Clean display title, e.g. "FOMO Chasing"
    val category: BehaviorCategory,
    val triggerConditionName: String,
    val incidentCount: Int,
    val rupeeCost: Double,
    val clinicalDiagnosis: String,
    val prescription: String,
    val isTriggeredInLastTrade: Boolean = false
) {
    val categoryDisplayLabel: String
        get() = when (category) {
            BehaviorCategory.ENTRY_BIAS -> "Entry Discipline"
            BehaviorCategory.EXIT_STOP_LOSS -> "Exit & Stop Management"
            BehaviorCategory.POSITION_SIZING -> "Position Sizing & Risk"
            BehaviorCategory.EMOTIONAL_TILT -> "Emotional Control"
            BehaviorCategory.COGNITIVE_DISTORTION -> "Decision Psychology"
        }

    val whatToDo: String
        get() = when (code) {
            "BEH_01" -> "Wait for price to pull back into your pre-marked entry zone or let the setup pass completely. Enter only when risk-to-reward is at least 1:1.5."
            "BEH_02" -> "Wait for the 5-minute or 15-minute candle timer to hit 00:00 and close fully before clicking BUY or SELL."
            "BEH_03" -> "Pre-place limit orders at your planned trigger level or skip the trade if price has already moved more than 1.5% past your entry."
            "BEH_04" -> "Step away from the terminal between 11:30 AM and 1:30 PM unless an A+ high-volume breakout confirms."
            "BEH_05" -> "Execute only setups that you have personally charted and validated with your own entry, stop loss, and target."
            "BEH_06" -> "Demand candle closure and volume confirmation before committing capital, regardless of how confident you feel."
            "BEH_07" -> "Place a hard Stop Loss order in the broker system immediately upon entry and accept the planned loss if hit."
            "BEH_08" -> "Hold winning positions to your predetermined target or trail your stop loss beneath structure instead of panic-booking tiny gains."
            "BEH_09" -> "Book partial profits at 1:1.5 R:R and trail your stop loss to breakeven once open MTM profit crosses your target threshold."
            "BEH_10" -> "Exit immediately the moment your planned Stop Loss price is breached on the chart."
            "BEH_11" -> "Use automated system Stop Loss orders in your broker terminal so you never rely on manual clicking during fast drawdowns."
            "BEH_12" -> "Keep your position size constant or reduce it by 50% immediately following a losing trade."
            "BEH_13" -> "Use your standard fixed-fractional position size on every validated A+ setup to allow winners to pay for normal losses."
            "BEH_14" -> "Calculate safe quantity using the Position Size Calculator before entering so planned risk never exceeds your per-trade risk percentage."
            "BEH_15" -> "Select At-The-Money (ATM) or slightly In-The-Money (ITM) strikes with healthy delta and intrinsic value."
            "BEH_16" -> "Respect your initial Stop Loss on losing positions and only scale into trades that are moving in your favor."
            "BEH_17" -> "Take a mandatory 15-minute break away from your desk after any stop-loss hit before evaluating the next chart."
            "BEH_18" -> "Close your broker terminal for the rest of the day as soon as your daily trade quota is reached."
            "BEH_19" -> "Shut down trading immediately when your cumulative daily loss touches your configured Daily Loss Limit."
            "BEH_20" -> "Avoid initiating fresh speculative trades after 2:45 PM; use the final session window only to manage or close existing positions."
            "BEH_21" -> "Keep your risk per trade strictly unchanged after 3 consecutive wins and enforce the same entry checklist."
            "BEH_22" -> "Take a 15-minute screen break every 2 hours and stop trading when you feel mentally fatigued or distracted."
            "BEH_23" -> "Acknowledge that profits earned by breaking your trading rules are statistical luck, and recommit to your entry/exit plan."
            "BEH_24" -> "Write down the exact chart level that invalidates your trade idea before placing the order."
            "BEH_25" -> "Evaluate open trades based purely on current market structure and support/resistance, not your original entry price."
            "BEH_26" -> "Treat each new setup as a fresh, independent statistical event regardless of whether the previous trade won or lost."
            "BEH_27" -> "Grade every trade by whether you followed your entry, sizing, and stop-loss rules rather than by its P&L outcome."
            "BEH_28" -> "Treat morning profits as core account capital; lock in at least 60% of morning gains and trade smaller size in the afternoon."
            "BEH_29" -> "Increase lot size only gradually at the end of the month after a verified 20-to-30 trade sample size."
            "BEH_30" -> "Continue executing valid A+ setups with standard controlled risk even during normal statistical drawdowns."
            "BEH_31" -> "Write a clear execution note on every losing trade explaining what happened while the lesson is fresh."
            "BEH_32" -> "Stick to one core strategy for at least 20–30 logged trades before modifying its rules or switching systems."
            else -> prescription
        }

    val whatNotToDo: String
        get() = when (code) {
            "BEH_01" -> "Do not chase vertical green or red candles after the move has already expanded away from support or resistance."
            "BEH_02" -> "Do not jump into a forming candle 1–3 minutes early out of fear that the price will run away without you."
            "BEH_03" -> "Do not freeze at your trigger price and then impulsively enter late at an exhausted price with poor stop-loss placement."
            "BEH_04" -> "Do not take random low-conviction trades during flat midday chop just to feel active or relieve boredom."
            "BEH_05" -> "Do not copy trades from Telegram channels, social media calls, or unverified tips during live market hours."
            "BEH_06" -> "Do not front-run breakouts based on prediction or gut feeling before the actual price trigger occurs."
            "BEH_07" -> "Do not drag, widen, or cancel your Stop Loss order when price approaches your invalidation level."
            "BEH_08" -> "Do not snatch small profits at less than 1:0.5 R:R out of fear while your setup structure remains completely intact."
            "BEH_09" -> "Do not watch a significant unrealized profit reverse all the way back to zero or a loss without trailing your stop."
            "BEH_10" -> "Do not hold a losing trade past your planned Stop Loss hoping the market will miraculously bounce back."
            "BEH_11" -> "Do not trade without a hard system Stop Loss or freeze during sharp counter-trend spikes."
            "BEH_12" -> "Do not double your lot size (Martingale) after a loss in an attempt to win back lost money in a single trade."
            "BEH_13" -> "Do not slash your quantity to tiny size on your best A+ setups while trading full size on impulsive setups."
            "BEH_14" -> "Do not risk more than 2x your allowed per-trade capital limit on any single trade idea."
            "BEH_15" -> "Do not buy ultra-cheap deep Out-Of-The-Money (OTM) lottery options that decay rapidly from theta."
            "BEH_16" -> "Do not add extra lots to a losing trade (averaging down) to bring your average entry price closer."
            "BEH_17" -> "Do not re-enter the market within 3 minutes of a loss out of anger or a compulsion to 'get your money back'."
            "BEH_18" -> "Do not take extra trades after hitting your daily trade quota, even if the market looks tempting."
            "BEH_19" -> "Do not keep placing orders after your daily loss limit is breached; emotional tilt compounds drawdowns."
            "BEH_20" -> "Do not force desperation recovery trades between 2:45 PM and 3:20 PM to turn a red day green."
            "BEH_21" -> "Do not assume you cannot lose after a winning streak or loosen your risk rules out of euphoria."
            "BEH_22" -> "Do not continue trading for 4+ uninterrupted hours when your focus and emotional patience are depleted."
            "BEH_23" -> "Do not reward or repeat reckless rule-breaking behavior just because a trade happened to close in profit."
            "BEH_24" -> "Do not search social media or news feeds during a trade just to find opinions that agree with your bias."
            "BEH_25" -> "Do not refuse to exit a broken setup simply because you are waiting for price to return to your exact entry level."
            "BEH_26" -> "Do not let the pain of your most recent loss paralyze you from executing the next valid setup."
            "BEH_27" -> "Do not judge a well-executed planned stop-loss as a 'bad trade' or a reckless lucky win as a 'good trade'."
            "BEH_28" -> "Do not treat morning gains like 'free casino money' and gamble them away on oversized afternoon trades."
            "BEH_29" -> "Do not abruptly multiply your lot size by 2x–3x after just two winning trades."
            "BEH_30" -> "Do not abandon your risk plan or micro-size every trade out of fear during a normal drawdown phase."
            "BEH_31" -> "Do not skip logging your notes or hide from your journal on days when you take a loss."
            "BEH_32" -> "Do not abandon your strategy and jump to a new setup after just two normal statistical losses."
            else -> "Do not deviate from your pre-defined risk, stop-loss, and entry confirmation rules."
        }
}

data class CategoryLeakData(
    val category: BehaviorCategory,
    val title: String,
    val totalBehaviors: Int,
    val activeBehaviors: Int,
    val incidentCount: Int,
    val rupeeCost: Double,
    val percentageOfTotalLeak: Double
)

data class BehaviorCodexSummary(
    val totalBehaviors: Int = 32,
    val activeBehaviorsCount: Int,
    val totalIncidents: Int,
    val totalLeakCost: Double,
    val topViolatedBehaviors: List<BehaviorCodexItem>,
    val categoryBreakdown: List<CategoryLeakData>,
    val dominantLeakCategory: BehaviorCategory?,
    val behaviorCostPerTrade: Double,
    val cleanTradesCount: Int,
    val cleanTradesPercentage: Double,
    val lastTradeViolations: List<BehaviorCodexItem>
)

object BehaviorCodexEngine {

    fun isMiddayBoredomTime(timestampMs: Long): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY) // 0-23
        val minute = cal.get(Calendar.MINUTE)
        val timeInMinutes = hour * 60 + minute
        // 11:30 AM = 11*60 + 30 = 690 minutes
        // 1:30 PM = 13*60 + 30 = 810 minutes
        return timeInMinutes in 690..810
    }

    fun isTipFollower(trade: TradeEntity): Boolean {
        val combinedText = "${trade.notes} ${trade.strategy}".lowercase()
        return combinedText.contains("tip") || 
               combinedText.contains("telegram") || 
               combinedText.contains("herd") || 
               combinedText.contains("call") ||
               combinedText.contains("advisory")
    }

    fun evaluateEntryBiases(trades: List<TradeEntity>): List<BehaviorCodexItem> {
        val lastTrade = trades.maxByOrNull { it.timestamp }

        // BEH_01: FOMO Chasing
        val beh01Trades = trades.filter { it.isFomo || it.isChased }
        val beh01Cost = beh01Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh01 = BehaviorCodexItem(
            code = "BEH_01",
            title = "FOMO Chasing",
            category = BehaviorCategory.ENTRY_BIAS,
            triggerConditionName = "isFomo == true || isChased == true",
            incidentCount = beh01Trades.size,
            rupeeCost = beh01Cost,
            clinicalDiagnosis = "Entering extended price moves outside predetermined entry zones due to fear of missing out.",
            prescription = "Wait for pullbacks. Entering extended candles guarantees unfavorable risk:reward.",
            isTriggeredInLastTrade = lastTrade?.let { it.isFomo || it.isChased } ?: false
        )

        // BEH_02: Premature Trigger
        val beh02Trades = trades.filter { it.isEarlyEntry }
        val beh02Cost = beh02Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh02 = BehaviorCodexItem(
            code = "BEH_02",
            title = "Premature Trigger",
            category = BehaviorCategory.ENTRY_BIAS,
            triggerConditionName = "isEarlyEntry == true",
            incidentCount = beh02Trades.size,
            rupeeCost = beh02Cost,
            clinicalDiagnosis = "Jumping into setup 1-3 minutes before candle closure without waiting for complete confirmation.",
            prescription = "Enforce candle timer rule. No entry until timer reaches 00:00.",
            isTriggeredInLastTrade = lastTrade?.isEarlyEntry ?: false
        )

        // BEH_03: Hesitation Lag Entry
        val beh03Trades = trades.filter { it.isLateEntry }
        val beh03Cost = beh03Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh03 = BehaviorCodexItem(
            code = "BEH_03",
            title = "Hesitation Lag Entry",
            category = BehaviorCategory.ENTRY_BIAS,
            triggerConditionName = "isLateEntry == true",
            incidentCount = beh03Trades.size,
            rupeeCost = beh03Cost,
            clinicalDiagnosis = "Delayed execution caused by hesitation or fear, entering after ideal entry zone has passed.",
            prescription = "If ideal entry zone is breached by >2%, cancel the order immediately.",
            isTriggeredInLastTrade = lastTrade?.isLateEntry ?: false
        )

        // BEH_04: Boredom Gambling
        val beh04Trades = trades.filter { isMiddayBoredomTime(it.timestamp) && it.urgeLevel >= 4 }
        val beh04Cost = beh04Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh04 = BehaviorCodexItem(
            code = "BEH_04",
            title = "Boredom Gambling",
            category = BehaviorCategory.ENTRY_BIAS,
            triggerConditionName = "Time 11:30 AM - 1:30 PM & Urge Level >= 4",
            incidentCount = beh04Trades.size,
            rupeeCost = beh04Cost,
            clinicalDiagnosis = "Executing random trades during low-volume midday chop driven purely by boredom or high urge to trade.",
            prescription = "Step away during midday chop. True edge occurs during morning and closing sessions.",
            isTriggeredInLastTrade = lastTrade?.let { isMiddayBoredomTime(it.timestamp) && it.urgeLevel >= 4 } ?: false
        )

        // BEH_05: Tip / Herd Follower
        val beh05Trades = trades.filter { isTipFollower(it) }
        val beh05Cost = beh05Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh05 = BehaviorCodexItem(
            code = "BEH_05",
            title = "Tip / Herd Follower",
            category = BehaviorCategory.ENTRY_BIAS,
            triggerConditionName = "Notes/Strategy contains Tip, Telegram, or Herd",
            incidentCount = beh05Trades.size,
            rupeeCost = beh05Cost,
            clinicalDiagnosis = "Outsourcing trade setup to social channels, Telegram groups, or advisory calls without personal edge validation.",
            prescription = "Mute all Telegram/Twitter channels during market hours. Trade only personal setups.",
            isTriggeredInLastTrade = lastTrade?.let { isTipFollower(it) } ?: false
        )

        // BEH_06: Front-Running the Setup
        val beh06Trades = trades.filter { it.isEarlyEntry && (it.urgeLevel >= 3 || it.confidenceLevel >= 5) }
        val beh06Cost = beh06Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh06 = BehaviorCodexItem(
            code = "BEH_06",
            title = "Front-Running the Setup",
            category = BehaviorCategory.ENTRY_BIAS,
            triggerConditionName = "isEarlyEntry == true & Urge >= 3 / High Confidence",
            incidentCount = beh06Trades.size,
            rupeeCost = beh06Cost,
            clinicalDiagnosis = "Executing order before confirmation triggers based on anticipation rather than actual signal.",
            prescription = "Anticipation is gambling. Confirmation is trading.",
            isTriggeredInLastTrade = lastTrade?.let { it.isEarlyEntry && (it.urgeLevel >= 3 || it.confidenceLevel >= 5) } ?: false
        )

        return listOf(beh01, beh02, beh03, beh04, beh05, beh06)
    }

    fun evaluateExitTraps(trades: List<TradeEntity>): List<BehaviorCodexItem> {
        val lastTrade = trades.maxByOrNull { it.timestamp }

        // BEH_07: The Moving Goalpost (slMoved = true)
        val beh07Trades = trades.filter { it.isSlMoved }
        val beh07Cost = beh07Trades.filter { it.netPnL < 0 }.sumOf { trade ->
            val plannedLoss = kotlin.math.abs(trade.entryPrice - trade.plannedSl) * trade.quantity
            val actualLoss = kotlin.math.abs(trade.netPnL)
            kotlin.math.max(0.0, actualLoss - plannedLoss)
        }
        val beh07 = BehaviorCodexItem(
            code = "BEH_07",
            title = "The Moving Goalpost",
            category = BehaviorCategory.EXIT_STOP_LOSS,
            triggerConditionName = "isSlMoved == true",
            incidentCount = beh07Trades.size,
            rupeeCost = beh07Cost,
            clinicalDiagnosis = "Moving or widening stop loss further away during active drawdowns to avoid accepting a loss.",
            prescription = "Stop losses must be placed in broker order book at entry. Manual dragging is prohibited.",
            isTriggeredInLastTrade = lastTrade?.isSlMoved ?: false
        )

        // BEH_08: Premature Profit Snatch (< 1:0.5 R:R exit due to fear)
        val beh08Trades = trades.filter { trade ->
            if (trade.netPnL <= 0 || trade.plannedSl <= 0.0) return@filter false
            val riskPerUnit = kotlin.math.abs(trade.entryPrice - trade.plannedSl)
            if (riskPerUnit <= 0.0) return@filter false
            val achievedRewardPerUnit = trade.netPnL / trade.quantity
            val achievedRR = achievedRewardPerUnit / riskPerUnit
            achievedRR < 0.5 || trade.exitReason.lowercase().contains("fear") || trade.exitReason.lowercase().contains("snatch")
        }
        val beh08Cost = beh08Trades.sumOf { trade ->
            if (trade.plannedTarget > 0.0) {
                val fullTargetProfit = kotlin.math.abs(trade.plannedTarget - trade.entryPrice) * trade.quantity
                kotlin.math.max(0.0, fullTargetProfit - trade.netPnL)
            } else 0.0
        }
        val beh08 = BehaviorCodexItem(
            code = "BEH_08",
            title = "Premature Profit Snatch",
            category = BehaviorCategory.EXIT_STOP_LOSS,
            triggerConditionName = "Achieved R:R < 0.5 & NetPnL > 0 (Fear Exit)",
            incidentCount = beh08Trades.size,
            rupeeCost = beh08Cost,
            clinicalDiagnosis = "Exiting winning trades prematurely at less than 1:0.5 R:R due to fear despite profit target remaining intact.",
            prescription = "Let winners run to predetermined targets. Cutting winners destroys statistical expectancy.",
            isTriggeredInLastTrade = lastTrade?.let { trade ->
                if (trade.netPnL <= 0 || trade.plannedSl <= 0.0) false
                else {
                    val risk = kotlin.math.abs(trade.entryPrice - trade.plannedSl)
                    val reward = trade.netPnL / trade.quantity
                    (risk > 0 && reward / risk < 0.5) || trade.exitReason.lowercase().contains("fear")
                }
            } ?: false
        )

        // BEH_09: The Profit Bleeder (profitGiveback > 0 / peakProfitSurrendered > 0)
        val beh09Trades = trades.filter { it.peakProfitSurrendered > 0.0 }
        val beh09Cost = beh09Trades.sumOf { it.peakProfitSurrendered }
        val beh09 = BehaviorCodexItem(
            code = "BEH_09",
            title = "The Profit Bleeder",
            category = BehaviorCategory.EXIT_STOP_LOSS,
            triggerConditionName = "peakProfitSurrendered > 0",
            incidentCount = beh09Trades.size,
            rupeeCost = beh09Cost,
            clinicalDiagnosis = "Allowed open unrealized gains (>₹2,000) to reverse into negative exits or breakeven surrenders.",
            prescription = "Lock in 50% at 1:2 R:R. Trail remainder to breakeven.",
            isTriggeredInLastTrade = lastTrade?.let { it.peakProfitSurrendered > 0.0 } ?: false
        )

        // BEH_10: Hope-Holding Zombie (holding past planned SL without system order)
        val beh10Trades = trades.filter { trade ->
            val isZombieLoss = trade.netPnL < 0 && (trade.isSlMoved || trade.exitReason.lowercase().contains("hope") || trade.exitReason.lowercase().contains("zombie") || (trade.actualSl > 0.0 && trade.actualSl < trade.plannedSl))
            isZombieLoss
        }
        val beh10Cost = beh10Trades.sumOf { trade ->
            val plannedLoss = kotlin.math.abs(trade.entryPrice - trade.plannedSl) * trade.quantity
            val actualLoss = kotlin.math.abs(trade.netPnL)
            kotlin.math.max(0.0, actualLoss - plannedLoss)
        }
        val beh10 = BehaviorCodexItem(
            code = "BEH_10",
            title = "Hope-Holding Zombie",
            category = BehaviorCategory.EXIT_STOP_LOSS,
            triggerConditionName = "Held Past Planned SL without System Order",
            incidentCount = beh10Trades.size,
            rupeeCost = beh10Cost,
            clinicalDiagnosis = "Holding losing positions past pre-planned stop loss without hard system orders, hoping for a market bounce.",
            prescription = "Hope is not a trading strategy. Cut losses at predetermined price level immediately.",
            isTriggeredInLastTrade = lastTrade?.let { trade ->
                trade.netPnL < 0 && (trade.isSlMoved || trade.exitReason.lowercase().contains("hope") || trade.exitReason.lowercase().contains("zombie"))
            } ?: false
        )

        // BEH_11: Panic Button Disconnect (delaying manual exit during sharp counter-trend move)
        val beh11Trades = trades.filter { trade ->
            trade.netPnL < 0 && (trade.exitReason.lowercase().contains("panic") || trade.exitReason.lowercase().contains("emergency") || trade.exitReason.lowercase().contains("disconnect") || trade.urgeLevel >= 5)
        }
        val beh11Cost = beh11Trades.sumOf { trade ->
            val plannedLoss = kotlin.math.abs(trade.entryPrice - trade.plannedSl) * trade.quantity
            val actualLoss = kotlin.math.abs(trade.netPnL)
            if (plannedLoss > 0) kotlin.math.max(0.0, actualLoss - plannedLoss) else actualLoss
        }
        val beh11 = BehaviorCodexItem(
            code = "BEH_11",
            title = "Panic Button Disconnect",
            category = BehaviorCategory.EXIT_STOP_LOSS,
            triggerConditionName = "Panic/Emergency Manual Exit during Market Drawdown",
            incidentCount = beh11Trades.size,
            rupeeCost = beh11Cost,
            clinicalDiagnosis = "Delaying manual exit during sharp counter-trend move and freezing until panic selling at the worst price.",
            prescription = "Automate exits. Remove discretionary clicking during emergency drawdowns.",
            isTriggeredInLastTrade = lastTrade?.let { trade ->
                trade.netPnL < 0 && (trade.exitReason.lowercase().contains("panic") || trade.exitReason.lowercase().contains("emergency") || trade.exitReason.lowercase().contains("disconnect"))
            } ?: false
        )

        return listOf(beh07, beh08, beh09, beh10, beh11)
    }

    fun evaluatePositionSizingSins(
        trades: List<TradeEntity>,
        startingCapital: Double = 100000.0,
        riskPct: Double = 2.0
    ): List<BehaviorCodexItem> {
        val lastTrade = trades.maxByOrNull { it.timestamp }
        val sortedTrades = trades.sortedBy { it.timestamp }
        val maxAllowedRiskPerTrade = (startingCapital * riskPct) / 100.0

        // BEH_12: Martingale Doubler (Quantity >= 2x previous quantity immediately following a losing trade)
        val beh12Trades = mutableListOf<TradeEntity>()
        var beh12Cost = 0.0
        for (i in 1 until sortedTrades.size) {
            val prev = sortedTrades[i - 1]
            val curr = sortedTrades[i]
            if (prev.netPnL < 0 && curr.quantity >= 2 * prev.quantity) {
                beh12Trades.add(curr)
                if (curr.netPnL < 0) {
                    beh12Cost += kotlin.math.abs(curr.netPnL)
                }
            }
        }
        val beh12LastTriggered = if (sortedTrades.size >= 2) {
            val prev = sortedTrades[sortedTrades.size - 2]
            val curr = sortedTrades.last()
            prev.netPnL < 0 && curr.quantity >= 2 * prev.quantity
        } else false

        val beh12 = BehaviorCodexItem(
            code = "BEH_12",
            title = "Martingale Doubler",
            category = BehaviorCategory.POSITION_SIZING,
            triggerConditionName = "Qty >= 2x Previous Qty immediately after a Loss",
            incidentCount = beh12Trades.size,
            rupeeCost = beh12Cost,
            clinicalDiagnosis = "Doubling or multiplying position size immediately after a losing trade to quickly recover drawdown.",
            prescription = "After a loss, lot size must remain static or decrease by 50%. Never double down.",
            isTriggeredInLastTrade = beh12LastTriggered
        )

        // BEH_13: Micro-Sizing on A+ Setups (Drastically reducing size on prime setups due to recent loss fear)
        val avgQty = if (trades.isNotEmpty()) trades.map { it.quantity }.average() else 1.0
        val beh13Trades = trades.filter { trade ->
            val isPrimeSetup = trade.confidenceLevel >= 4 || trade.strategy.lowercase().contains("a+") || trade.strategy.lowercase().contains("prime")
            val isMicroSized = trade.quantity <= (avgQty * 0.5) || trade.quantity <= 1
            isPrimeSetup && isMicroSized
        }
        val beh13Cost = beh13Trades.sumOf { trade ->
            if (trade.netPnL > 0) {
                val expectedQty = kotlin.math.max(1.0, avgQty)
                val lostQty = kotlin.math.max(0.0, expectedQty - trade.quantity)
                val pricePerUnitGain = trade.netPnL / trade.quantity
                lostQty * pricePerUnitGain
            } else 0.0
        }
        val beh13 = BehaviorCodexItem(
            code = "BEH_13",
            title = "Micro-Sizing on A+ Setups",
            category = BehaviorCategory.POSITION_SIZING,
            triggerConditionName = "Confidence >= 4 / A+ Setup & Qty <= 50% Avg Size",
            incidentCount = beh13Trades.size,
            rupeeCost = beh13Cost,
            clinicalDiagnosis = "Drastically reducing position size on high-conviction prime setups due to fear from recent losses.",
            prescription = "Execute fixed fractional sizing regardless of emotional state.",
            isTriggeredInLastTrade = lastTrade?.let { trade ->
                (trade.confidenceLevel >= 4 || trade.strategy.lowercase().contains("a+")) && (trade.quantity <= (avgQty * 0.5))
            } ?: false
        )

        // BEH_14: Capital Exposure Violation (Single trade planned risk > 2x pre-set Risk Per Trade limit)
        val beh14Trades = trades.filter { trade ->
            val plannedRisk = if (trade.plannedSl > 0.0) {
                kotlin.math.abs(trade.entryPrice - trade.plannedSl) * trade.quantity
            } else {
                kotlin.math.abs(trade.netPnL)
            }
            plannedRisk > (2.0 * maxAllowedRiskPerTrade)
        }
        val beh14Cost = beh14Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh14 = BehaviorCodexItem(
            code = "BEH_14",
            title = "Capital Exposure Violation",
            category = BehaviorCategory.POSITION_SIZING,
            triggerConditionName = "Planned Risk > 2x Max Risk Per Trade Limit (₹${maxAllowedRiskPerTrade.toInt()})",
            incidentCount = beh14Trades.size,
            rupeeCost = beh14Cost,
            clinicalDiagnosis = "Exposing more than 2x of pre-set capital risk on a single trade, inviting severe drawdown risk.",
            prescription = "Risk exceeding 2% per trade mathematically leads to catastrophic ruin.",
            isTriggeredInLastTrade = lastTrade?.let { trade ->
                val plannedRisk = if (trade.plannedSl > 0.0) kotlin.math.abs(trade.entryPrice - trade.plannedSl) * trade.quantity else kotlin.math.abs(trade.netPnL)
                plannedRisk > (2.0 * maxAllowedRiskPerTrade)
            } ?: false
        )

        // BEH_15: Leverage / Deep OTM Addiction (Trading ultra-cheap OTM options with high lot sizes)
        val beh15Trades = trades.filter { trade ->
            val isOption = trade.optionType != "NONE" || trade.instrument.contains("NIFTY") || trade.instrument.contains("SENSEX")
            val isCheapPremium = trade.entryPrice in 0.1..50.0
            isOption && isCheapPremium
        }
        val beh15Cost = beh15Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh15 = BehaviorCodexItem(
            code = "BEH_15",
            title = "Leverage / Deep OTM Addiction",
            category = BehaviorCategory.POSITION_SIZING,
            triggerConditionName = "Option Premium < ₹50 (Deep OTM Speculation)",
            incidentCount = beh15Trades.size,
            rupeeCost = beh15Cost,
            clinicalDiagnosis = "Purchasing low-delta deep OTM option contracts seeking lottery-like leverage, suffering rapid theta decay.",
            prescription = "Deep OTM options have negative expected value due to rapid theta decay.",
            isTriggeredInLastTrade = lastTrade?.let { trade ->
                (trade.optionType != "NONE" || trade.instrument.contains("NIFTY")) && trade.entryPrice in 0.1..50.0
            } ?: false
        )

        // BEH_16: Averaging Down a Loser (isAveragedDown = true)
        val beh16Trades = trades.filter { it.isAveragedDown }
        val beh16Cost = beh16Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh16 = BehaviorCodexItem(
            code = "BEH_16",
            title = "Averaging Down a Loser",
            category = BehaviorCategory.POSITION_SIZING,
            triggerConditionName = "isAveragedDown == true",
            incidentCount = beh16Trades.size,
            rupeeCost = beh16Cost,
            clinicalDiagnosis = "Adding additional capital/lots to an existing losing position, multiplying risk exposure.",
            prescription = "Never add to a losing position. Winners add to winners; losers cut losers.",
            isTriggeredInLastTrade = lastTrade?.isAveragedDown ?: false
        )

        return listOf(beh12, beh13, beh14, beh15, beh16)
    }

    fun isDesperationTime(timestampMs: Long): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val timeInMinutes = hour * 60 + minute
        // 2:45 PM = 885, 3:20 PM = 920
        return timeInMinutes in 885..920
    }

    fun evaluateEmotionalMeltdowns(
        trades: List<TradeEntity>,
        maxTradesPerDay: Int = 3,
        dailyLossLimit: Double = 5000.0
    ): List<BehaviorCodexItem> {
        val lastTrade = trades.maxByOrNull { it.timestamp }
        val sortedTrades = trades.sortedBy { it.timestamp }

        // BEH_17: The Revenge Spiral (Entry within 180s of previous losing exit or isRevenge = true)
        val beh17Trades = mutableListOf<TradeEntity>()
        var beh17Cost = 0.0
        for (i in sortedTrades.indices) {
            val curr = sortedTrades[i]
            var isTriggered = curr.isRevenge || curr.stateOfMind.lowercase().contains("revenge")
            if (!isTriggered && i > 0) {
                val prev = sortedTrades[i - 1]
                if (prev.netPnL < 0) {
                    val prevExit = if (prev.exitTimestamp > 0) prev.exitTimestamp else prev.timestamp
                    val currEntry = if (curr.entryTimestamp > 0) curr.entryTimestamp else curr.timestamp
                    val timeDiffMs = currEntry - prevExit
                    if (timeDiffMs in 0..180000) { // 180 seconds (3 mins)
                        isTriggered = true
                    }
                }
            }
            if (isTriggered) {
                beh17Trades.add(curr)
                if (curr.netPnL < 0) {
                    beh17Cost += kotlin.math.abs(curr.netPnL)
                }
            }
        }
        val beh17LastTriggered = lastTrade?.let { curr ->
            var isTrig = curr.isRevenge || curr.stateOfMind.lowercase().contains("revenge")
            if (!isTrig && sortedTrades.size >= 2) {
                val prev = sortedTrades[sortedTrades.size - 2]
                if (prev.netPnL < 0) {
                    val prevExit = if (prev.exitTimestamp > 0) prev.exitTimestamp else prev.timestamp
                    val currEntry = if (curr.entryTimestamp > 0) curr.entryTimestamp else curr.timestamp
                    val timeDiffMs = currEntry - prevExit
                    if (timeDiffMs in 0..180000) isTrig = true
                }
            }
            isTrig
        } ?: false

        val beh17 = BehaviorCodexItem(
            code = "BEH_17",
            title = "The Revenge Spiral",
            category = BehaviorCategory.EMOTIONAL_TILT,
            triggerConditionName = "Entry < 180s after Losing Exit || isRevenge == true",
            incidentCount = beh17Trades.size,
            rupeeCost = beh17Cost,
            clinicalDiagnosis = "Impulsive re-entry into market within 3 minutes of taking a loss to force immediate recovery of lost capital.",
            prescription = "15-minute mandatory screen timeout immediately after taking any loss.",
            isTriggeredInLastTrade = beh17LastTriggered
        )

        // BEH_18: Quota Breaker / Overtrading (Trades taken today > maxTradesPerDay)
        val tradesByDay = sortedTrades.groupBy { trade ->
            val cal = Calendar.getInstance().apply { timeInMillis = trade.timestamp }
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
        }
        val beh18Trades = mutableListOf<TradeEntity>()
        var beh18Cost = 0.0
        tradesByDay.forEach { (_, dayTrades) ->
            if (dayTrades.size > maxTradesPerDay) {
                val extraTrades = dayTrades.drop(maxTradesPerDay)
                beh18Trades.addAll(extraTrades)
                extraTrades.filter { it.netPnL < 0 }.forEach {
                    beh18Cost += kotlin.math.abs(it.netPnL)
                }
            }
        }
        val beh18LastTriggered = lastTrade?.let { curr ->
            val cal = Calendar.getInstance().apply { timeInMillis = curr.timestamp }
            val dayKey = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            val sameDayTrades = tradesByDay[dayKey] ?: emptyList()
            sameDayTrades.size > maxTradesPerDay || curr.isExtraTrade
        } ?: false

        val beh18 = BehaviorCodexItem(
            code = "BEH_18",
            title = "Quota Breaker / Overtrading",
            category = BehaviorCategory.EMOTIONAL_TILT,
            triggerConditionName = "Trades Today > Max Limit (${maxTradesPerDay}) || isExtraTrade == true",
            incidentCount = beh18Trades.size,
            rupeeCost = beh18Cost,
            clinicalDiagnosis = "Violating daily trade quota limits due to boredom, overconfidence, or impulse trading beyond maximum threshold.",
            prescription = "Strict maximum trade limit reached. Hard stop trading for today.",
            isTriggeredInLastTrade = beh18LastTriggered
        )

        // BEH_19: Tilted Terminal Breach (Cumulative daily loss exceeds dailyLossLimit)
        val beh19Trades = mutableListOf<TradeEntity>()
        var beh19Cost = 0.0
        tradesByDay.forEach { (_, dayTrades) ->
            var runningPnL = 0.0
            dayTrades.forEach { t ->
                if (runningPnL < -dailyLossLimit) {
                    beh19Trades.add(t)
                    if (t.netPnL < 0) {
                        beh19Cost += kotlin.math.abs(t.netPnL)
                    }
                }
                runningPnL += t.netPnL
            }
        }
        val beh19LastTriggered = lastTrade?.let { curr ->
            val cal = Calendar.getInstance().apply { timeInMillis = curr.timestamp }
            val dayKey = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            val sameDayTrades = tradesByDay[dayKey] ?: emptyList()
            val priorPnL = sameDayTrades.takeWhile { it.id != curr.id }.sumOf { it.netPnL }
            priorPnL < -dailyLossLimit
        } ?: false

        val beh19 = BehaviorCodexItem(
            code = "BEH_19",
            title = "Tilted Terminal Breach",
            category = BehaviorCategory.EMOTIONAL_TILT,
            triggerConditionName = "Cumulative Daily Loss > Threshold (₹${dailyLossLimit.toInt()})",
            incidentCount = beh19Trades.size,
            rupeeCost = beh19Cost,
            clinicalDiagnosis = "Continuing to trade after breaching daily loss limit, triggering terminal tilt meltdowns.",
            prescription = "Daily drawdown limit hit. Close terminal immediately to preserve capital.",
            isTriggeredInLastTrade = beh19LastTriggered
        )

        // BEH_20: Desperation 3:00 PM Trading (Trades taken between 2:45 PM and 3:20 PM)
        val beh20Trades = trades.filter { isDesperationTime(it.timestamp) }
        val beh20Cost = beh20Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh20 = BehaviorCodexItem(
            code = "BEH_20",
            title = "Desperation 3:00 PM Trading",
            category = BehaviorCategory.EMOTIONAL_TILT,
            triggerConditionName = "Trade Time between 2:45 PM - 3:20 PM",
            incidentCount = beh20Trades.size,
            rupeeCost = beh20Cost,
            clinicalDiagnosis = "Taking forced, impulsive trades in the final 35 minutes of market session to recover daily P&L.",
            prescription = "Avoid late afternoon market noise and desperation recovery trades.",
            isTriggeredInLastTrade = lastTrade?.let { isDesperationTime(it.timestamp) } ?: false
        )

        // BEH_21: Euphoric Overconfidence (Trade taken immediately after 3 consecutive winning trades)
        val beh21Trades = mutableListOf<TradeEntity>()
        var beh21Cost = 0.0
        var winStreak = 0
        for (i in sortedTrades.indices) {
            val curr = sortedTrades[i]
            val isEuphoric = winStreak >= 3 || curr.stateOfMind.lowercase().contains("euphor") || curr.stateOfMind.lowercase().contains("confident")
            if (isEuphoric && i > 0) {
                beh21Trades.add(curr)
                if (curr.netPnL < 0) {
                    beh21Cost += kotlin.math.abs(curr.netPnL)
                }
            }
            if (curr.netPnL > 0) winStreak++ else winStreak = 0
        }
        val beh21LastTriggered = lastTrade?.let { curr ->
            if (sortedTrades.size < 2) false
            else {
                var streak = 0
                for (t in sortedTrades.dropLast(1)) {
                    if (t.netPnL > 0) streak++ else streak = 0
                }
                streak >= 3 || curr.stateOfMind.lowercase().contains("euphor")
            }
        } ?: false

        val beh21 = BehaviorCodexItem(
            code = "BEH_21",
            title = "Euphoric Overconfidence",
            category = BehaviorCategory.EMOTIONAL_TILT,
            triggerConditionName = "Entry after 3 Consecutive Winning Trades (Win Streak)",
            incidentCount = beh21Trades.size,
            rupeeCost = beh21Cost,
            clinicalDiagnosis = "Lowering trade standards and increasing risk after a win streak due to feeling invincible.",
            prescription = "Reset psychological baseline after win streaks. Overconfidence breeds sloppy execution.",
            isTriggeredInLastTrade = beh21LastTriggered
        )

        // BEH_22: Cognitive Fatigue Trading (Trading past 4 hours of session or trade count > 5 in a day or fatigue logged)
        val beh22Trades = mutableListOf<TradeEntity>()
        var beh22Cost = 0.0
        tradesByDay.forEach { (_, dayTrades) ->
            if (dayTrades.isNotEmpty()) {
                val firstTradeTime = dayTrades.first().timestamp
                dayTrades.forEachIndexed { idx, trade ->
                    val isFatiguedState = trade.stateOfMind.lowercase().contains("fatigu") || trade.stateOfMind.lowercase().contains("exhaust") || trade.stateOfMind.lowercase().contains("tired")
                    val isLateInSession = (trade.timestamp - firstTradeTime) > (4 * 3600 * 1000) // 4 hours
                    if (isFatiguedState || isLateInSession || idx >= 5) {
                        beh22Trades.add(trade)
                        if (trade.netPnL < 0) {
                            beh22Cost += kotlin.math.abs(trade.netPnL)
                        }
                    }
                }
            }
        }
        val beh22LastTriggered = lastTrade?.let { curr ->
            val cal = Calendar.getInstance().apply { timeInMillis = curr.timestamp }
            val dayKey = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            val sameDay = tradesByDay[dayKey] ?: emptyList()
            val firstTime = sameDay.firstOrNull()?.timestamp ?: curr.timestamp
            val isFatiguedState = curr.stateOfMind.lowercase().contains("fatigu") || curr.stateOfMind.lowercase().contains("exhaust")
            val isLate = (curr.timestamp - firstTime) > (4 * 3600 * 1000)
            isFatiguedState || isLate || sameDay.indexOf(curr) >= 5
        } ?: false

        val beh22 = BehaviorCodexItem(
            code = "BEH_22",
            title = "Cognitive Fatigue Trading",
            category = BehaviorCategory.EMOTIONAL_TILT,
            triggerConditionName = "Session Duration > 4 Hours || Trades > 5 || Fatigue State",
            incidentCount = beh22Trades.size,
            rupeeCost = beh22Cost,
            clinicalDiagnosis = "Trading continuously past 4 hours or when exhausted, leading to degraded risk analysis and cognitive impairment.",
            prescription = "Take hourly breaks. Cognitive fatigue destroys analytical decision-making.",
            isTriggeredInLastTrade = beh22LastTriggered
        )

        return listOf(beh17, beh18, beh19, beh20, beh21, beh22)
    }

    fun isMorningSession(timestampMs: Long): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return hour < 12
    }

    fun evaluateCognitiveDistortions(trades: List<TradeEntity>): List<BehaviorCodexItem> {
        val lastTrade = trades.maxByOrNull { it.timestamp }
        val sortedTrades = trades.sortedBy { it.timestamp }
        val tradesByDay = sortedTrades.groupBy {
            val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
        }

        // BEH_23: The Lucky Idiot Trap (isPlanFollowed == false AND Net P&L > 0)
        val beh23Trades = trades.filter { !it.isPlanFollowed && it.netPnL > 0 }
        val beh23Cost = 0.0
        val beh23 = BehaviorCodexItem(
            code = "BEH_23",
            title = "The Lucky Idiot Trap",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "isPlanFollowed == false AND Net P&L > 0",
            incidentCount = beh23Trades.size,
            rupeeCost = beh23Cost,
            clinicalDiagnosis = "This profit was produced by broken rules. It is toxic to your trading psychology.",
            prescription = "Do not celebrate rule-breaking profits. Unearned wins reinforce fatal trading habits.",
            isTriggeredInLastTrade = lastTrade?.let { !it.isPlanFollowed && it.netPnL > 0 } ?: false
        )

        // BEH_24: Confirmation Bias Blindness
        val beh24Trades = trades.filter {
            val txt = "${it.notes} ${it.stateOfMind} ${it.strategy}".lowercase()
            txt.contains("bias") || txt.contains("media") || txt.contains("twitter") || txt.contains("bullish only") || txt.contains("bearish only") || txt.contains("news") || txt.contains("call")
        }
        val beh24Cost = beh24Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh24 = BehaviorCodexItem(
            code = "BEH_24",
            title = "Confirmation Bias Blindness",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Seeking Only Bias-Confirming Media / Notes",
            incidentCount = beh24Trades.size,
            rupeeCost = beh24Cost,
            clinicalDiagnosis = "Ignoring chart invalidation signals and selecting only news or tweets that confirm pre-existing market bias.",
            prescription = "Actively write down 2 invalidation reasons for every trade setup before placing order.",
            isTriggeredInLastTrade = lastTrade?.let {
                val txt = "${it.notes} ${it.stateOfMind} ${it.strategy}".lowercase()
                txt.contains("bias") || txt.contains("media") || txt.contains("twitter") || txt.contains("bullish only") || txt.contains("bearish only")
            } ?: false
        )

        // BEH_25: Price Anchoring
        val beh25Trades = trades.filter {
            val txt = "${it.notes} ${it.stateOfMind} ${it.exitReason}".lowercase()
            txt.contains("anchor") || txt.contains("breakeven") || txt.contains("get back") || txt.contains("entry price") || txt.contains("cost basis")
        }
        val beh25Cost = beh25Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh25 = BehaviorCodexItem(
            code = "BEH_25",
            title = "Price Anchoring",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Refusing to Exit / Fixating on Entry Price",
            incidentCount = beh25Trades.size,
            rupeeCost = beh25Cost,
            clinicalDiagnosis = "Fixating on trade entry price rather than current market structure and real-time orderflow.",
            prescription = "The market does not know your entry price. Trade current price action, not your cost basis.",
            isTriggeredInLastTrade = lastTrade?.let {
                val txt = "${it.notes} ${it.stateOfMind} ${it.exitReason}".lowercase()
                txt.contains("anchor") || txt.contains("breakeven") || txt.contains("get back") || txt.contains("entry price")
            } ?: false
        )

        // BEH_26: Recency Bias Paralysis
        val beh26Trades = mutableListOf<TradeEntity>()
        var beh26Cost = 0.0
        for (i in 1 until sortedTrades.size) {
            val prev = sortedTrades[i - 1]
            val curr = sortedTrades[i]
            val prevWasLoss = prev.netPnL < 0
            val txt = "${curr.notes} ${curr.stateOfMind}".lowercase()
            val isHesitant = curr.isLateEntry || curr.confidenceLevel == 1 || txt.contains("scared") || txt.contains("hesitat") || txt.contains("recency")
            if (prevWasLoss && isHesitant) {
                beh26Trades.add(curr)
                if (curr.netPnL < 0) beh26Cost += kotlin.math.abs(curr.netPnL)
            }
        }
        val beh26LastTriggered = lastTrade?.let { curr ->
            val idx = sortedTrades.indexOf(curr)
            if (idx > 0) {
                val prev = sortedTrades[idx - 1]
                val txt = "${curr.notes} ${curr.stateOfMind}".lowercase()
                prev.netPnL < 0 && (curr.isLateEntry || curr.confidenceLevel == 1 || txt.contains("scared") || txt.contains("hesitat"))
            } else false
        } ?: false

        val beh26 = BehaviorCodexItem(
            code = "BEH_26",
            title = "Recency Bias Paralysis",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Freezing on Setup After Immediate Prior Loss",
            incidentCount = beh26Trades.size,
            rupeeCost = beh26Cost,
            clinicalDiagnosis = "Over-weighting immediate past trade outcome to freeze or hesitate on valid high-expectancy setups.",
            prescription = "Each trade is an independent event with fixed probability. Treat every setup freshly.",
            isTriggeredInLastTrade = beh26LastTriggered
        )

        // BEH_27: Outcome Bias
        val beh27Trades = trades.filter {
            (!it.isPlanFollowed && it.netPnL > 0) || (it.isPlanFollowed && it.netPnL < 0 && (it.notes.lowercase().contains("bad trade") || it.notes.lowercase().contains("mistake")))
        }
        val beh27Cost = beh27Trades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
        val beh27 = BehaviorCodexItem(
            code = "BEH_27",
            title = "Outcome Bias",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Evaluating Execution Quality Strictly by P&L Outcome",
            incidentCount = beh27Trades.size,
            rupeeCost = beh27Cost,
            clinicalDiagnosis = "Confusing trade outcome with trade execution quality, leading to strategy degradation.",
            prescription = "Grade execution purely on process compliance, completely independent of P&L result.",
            isTriggeredInLastTrade = lastTrade?.let {
                (!it.isPlanFollowed && it.netPnL > 0) || (it.isPlanFollowed && it.netPnL < 0 && it.notes.lowercase().contains("bad trade"))
            } ?: false
        )

        // BEH_28: The House Money Trap
        val beh28Trades = mutableListOf<TradeEntity>()
        var beh28Cost = 0.0
        tradesByDay.forEach { (_, dayTrades) ->
            val morningTrades = dayTrades.filter { isMorningSession(it.timestamp) }
            val morningPnL = morningTrades.sumOf { it.netPnL }
            if (morningPnL > 0) {
                val afternoonTrades = dayTrades.filter { !isMorningSession(it.timestamp) }
                val afternoonLoss = afternoonTrades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
                if (afternoonLoss > 0.5 * morningPnL) {
                    beh28Trades.addAll(afternoonTrades.filter { it.netPnL < 0 })
                    beh28Cost += afternoonLoss
                }
            }
        }
        val beh28LastTriggered = lastTrade?.let { curr ->
            val cal = Calendar.getInstance().apply { timeInMillis = curr.timestamp }
            val dayKey = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            val sameDay = tradesByDay[dayKey] ?: emptyList()
            val mPnL = sameDay.filter { isMorningSession(it.timestamp) }.sumOf { it.netPnL }
            val aLoss = sameDay.filter { !isMorningSession(it.timestamp) && it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) }
            mPnL > 0 && !isMorningSession(curr.timestamp) && aLoss > 0.5 * mPnL
        } ?: false

        val beh28 = BehaviorCodexItem(
            code = "BEH_28",
            title = "The House Money Trap",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Morning P&L > 0 followed by Afternoon Loss > 50% Morning Gain",
            incidentCount = beh28Trades.size,
            rupeeCost = beh28Cost,
            clinicalDiagnosis = "Treating morning profits as risk-free 'house money', leading to reckless afternoon size and profit giveback.",
            prescription = "Morning profits are real capital. Lock in morning gains and scale down position size in afternoon.",
            isTriggeredInLastTrade = beh28LastTriggered
        )

        // BEH_29: Fantasy Equity Compounding
        val beh29Trades = mutableListOf<TradeEntity>()
        var beh29Cost = 0.0
        var winCount = 0
        for (i in sortedTrades.indices) {
            val curr = sortedTrades[i]
            if (winCount >= 2 && i > 0) {
                val prev = sortedTrades[i - 1]
                if (curr.quantity >= 1.8 * prev.quantity) {
                    beh29Trades.add(curr)
                    if (curr.netPnL < 0) beh29Cost += kotlin.math.abs(curr.netPnL)
                }
            }
            if (curr.netPnL > 0) winCount++ else winCount = 0
        }
        val beh29LastTriggered = lastTrade?.let { curr ->
            val idx = sortedTrades.indexOf(curr)
            if (idx >= 2) {
                val prev1 = sortedTrades[idx - 1]
                val prev2 = sortedTrades[idx - 2]
                prev1.netPnL > 0 && prev2.netPnL > 0 && curr.quantity >= 1.8 * prev1.quantity
            } else false
        } ?: false

        val beh29 = BehaviorCodexItem(
            code = "BEH_29",
            title = "Fantasy Equity Compounding",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Unrealistic Lot Size Escalation (>=1.8x) After Wins",
            incidentCount = beh29Trades.size,
            rupeeCost = beh29Cost,
            clinicalDiagnosis = "Projecting linear win streaks into future trades and escalating position size prematurely.",
            prescription = "Maintain strict fixed fractional sizing. Compounding happens gradually over months, not days.",
            isTriggeredInLastTrade = beh29LastTriggered
        )

        // BEH_30: Loss Aversion Paralysis
        val beh30Trades = mutableListOf<TradeEntity>()
        var beh30Cost = 0.0
        var cumulativePnL = 0.0
        for (trade in sortedTrades) {
            val isInDrawdown = cumulativePnL < -2000.0
            val isHesitantOrMicro = trade.confidenceLevel == 1 || trade.isLateEntry || trade.urgeLevel <= 1
            if (isInDrawdown && isHesitantOrMicro) {
                beh30Trades.add(trade)
                if (trade.netPnL < 0) beh30Cost += kotlin.math.abs(trade.netPnL)
            }
            cumulativePnL += trade.netPnL
        }
        val beh30LastTriggered = lastTrade?.let { curr ->
            val priorPnL = sortedTrades.takeWhile { it.id != curr.id }.sumOf { it.netPnL }
            priorPnL < -2000.0 && (curr.confidenceLevel == 1 || curr.isLateEntry || curr.urgeLevel <= 1)
        } ?: false

        val beh30 = BehaviorCodexItem(
            code = "BEH_30",
            title = "Loss Aversion Paralysis",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Passing/Micro-Sizing Valid Setups During Drawdown",
            incidentCount = beh30Trades.size,
            rupeeCost = beh30Cost,
            clinicalDiagnosis = "Fearing loss more than valuing statistical edge, resulting in missed recovery trades during drawdown.",
            prescription = "Drawdowns are statistically normal. Trust the sample size and execute valid setups faithfully.",
            isTriggeredInLastTrade = beh30LastTriggered
        )

        // BEH_31: Post-Loss Journaling Amnesia
        val beh31Trades = trades.filter { it.netPnL < 0 && it.notes.isBlank() && it.strategy.isBlank() }
        val beh31Cost = beh31Trades.sumOf { kotlin.math.abs(it.netPnL) }
        val beh31 = BehaviorCodexItem(
            code = "BEH_31",
            title = "Post-Loss Journaling Amnesia",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Skipping Notes & Journaling on Loss Trades",
            incidentCount = beh31Trades.size,
            rupeeCost = beh31Cost,
            clinicalDiagnosis = "Avoiding post-trade journaling on losing days due to ego protection and emotional discomfort.",
            prescription = "Journaling losing trades is mandatory. Pain + Reflection = Progress.",
            isTriggeredInLastTrade = lastTrade?.let { it.netPnL < 0 && it.notes.isBlank() && it.strategy.isBlank() } ?: false
        )

        // BEH_32: Strategy Hopping Syndrome
        val beh32Trades = mutableListOf<TradeEntity>()
        var beh32Cost = 0.0
        for (i in 2 until sortedTrades.size) {
            val t1 = sortedTrades[i - 2]
            val t2 = sortedTrades[i - 1]
            val t3 = sortedTrades[i]
            if (t1.netPnL < 0 && t2.netPnL < 0 && t3.strategy != t2.strategy && t2.strategy.isNotBlank()) {
                beh32Trades.add(t3)
                if (t3.netPnL < 0) beh32Cost += kotlin.math.abs(t3.netPnL)
            }
        }
        val beh32LastTriggered = lastTrade?.let { curr ->
            val idx = sortedTrades.indexOf(curr)
            if (idx >= 2) {
                val t1 = sortedTrades[idx - 2]
                val t2 = sortedTrades[idx - 1]
                t1.netPnL < 0 && t2.netPnL < 0 && curr.strategy != t2.strategy && t2.strategy.isNotBlank()
            } else false
        } ?: false

        val beh32 = BehaviorCodexItem(
            code = "BEH_32",
            title = "Strategy Hopping Syndrome",
            category = BehaviorCategory.COGNITIVE_DISTORTION,
            triggerConditionName = "Changing Setup/Strategy After 2 Normal Losses",
            incidentCount = beh32Trades.size,
            rupeeCost = beh32Cost,
            clinicalDiagnosis = "Abandoning proven edge after 2 normal statistical losses due to lack of sample size understanding.",
            prescription = "Minimum 30-trade sample size required before evaluating or altering any strategy.",
            isTriggeredInLastTrade = beh32LastTriggered
        )

        return listOf(beh23, beh24, beh25, beh26, beh27, beh28, beh29, beh30, beh31, beh32)
    }

    fun evaluateAllBehaviors(
        trades: List<TradeEntity>,
        startingCapital: Double = 100000.0,
        riskPct: Double = 2.0,
        maxTradesPerDay: Int = 3,
        dailyLossLimit: Double = 5000.0
    ): List<BehaviorCodexItem> {
        val entry = evaluateEntryBiases(trades)
        val exit = evaluateExitTraps(trades)
        val sizing = evaluatePositionSizingSins(trades, startingCapital, riskPct)
        val tilt = evaluateEmotionalMeltdowns(trades, maxTradesPerDay, dailyLossLimit)
        val cognitive = evaluateCognitiveDistortions(trades)
        return entry + exit + sizing + tilt + cognitive
    }

    fun getAggregateLeakSummary(
        trades: List<TradeEntity>,
        startingCapital: Double = 100000.0,
        riskPct: Double = 2.0,
        maxTradesPerDay: Int = 3,
        dailyLossLimit: Double = 5000.0
    ): BehaviorCodexSummary {
        val allBehaviors = evaluateAllBehaviors(trades, startingCapital, riskPct, maxTradesPerDay, dailyLossLimit)
        val totalLeakCost = allBehaviors.sumOf { it.rupeeCost }
        val totalIncidents = allBehaviors.sumOf { it.incidentCount }
        val activeBehaviors = allBehaviors.filter { it.incidentCount > 0 }
        val activeBehaviorsCount = activeBehaviors.size

        val topViolated = allBehaviors
            .filter { it.incidentCount > 0 || it.rupeeCost > 0 }
            .sortedWith(compareByDescending<BehaviorCodexItem> { it.rupeeCost }.thenByDescending { it.incidentCount })
            .take(5)

        val categories = listOf(
            BehaviorCategory.ENTRY_BIAS to "Entry Biases",
            BehaviorCategory.EXIT_STOP_LOSS to "Exit & Stop Traps",
            BehaviorCategory.POSITION_SIZING to "Position Sizing Sins",
            BehaviorCategory.EMOTIONAL_TILT to "Emotional Meltdowns",
            BehaviorCategory.COGNITIVE_DISTORTION to "Cognitive Distortions"
        )

        val categoryBreakdown = categories.map { (cat, title) ->
            val catBehaviors = allBehaviors.filter { it.category == cat }
            val catCost = catBehaviors.sumOf { it.rupeeCost }
            val catIncidents = catBehaviors.sumOf { it.incidentCount }
            val catActive = catBehaviors.count { it.incidentCount > 0 }
            val pct = if (totalLeakCost > 0) (catCost / totalLeakCost) * 100.0 else 0.0
            CategoryLeakData(
                category = cat,
                title = title,
                totalBehaviors = catBehaviors.size,
                activeBehaviors = catActive,
                incidentCount = catIncidents,
                rupeeCost = catCost,
                percentageOfTotalLeak = pct
            )
        }

        val dominantCategory = categoryBreakdown.maxByOrNull { it.rupeeCost }?.let {
            if (it.rupeeCost > 0) it.category else categoryBreakdown.maxByOrNull { c -> c.incidentCount }?.takeIf { c -> c.incidentCount > 0 }?.category
        }

        val costPerTrade = if (trades.isNotEmpty()) totalLeakCost / trades.size else 0.0
        val cleanTrades = trades.filter {
            it.isPlanFollowed && !it.isFomo && !it.isChased && !it.isEarlyEntry &&
            !it.isLateEntry && !it.isSlMoved && !it.isAveragedDown && !it.isRevenge &&
            it.urgeLevel < 4
        }
        val cleanPercentage = if (trades.isNotEmpty()) (cleanTrades.size.toDouble() / trades.size) * 100.0 else 100.0
        val lastViolations = allBehaviors.filter { it.isTriggeredInLastTrade }

        return BehaviorCodexSummary(
            totalBehaviors = 32,
            activeBehaviorsCount = activeBehaviorsCount,
            totalIncidents = totalIncidents,
            totalLeakCost = totalLeakCost,
            topViolatedBehaviors = topViolated,
            categoryBreakdown = categoryBreakdown,
            dominantLeakCategory = dominantCategory,
            behaviorCostPerTrade = costPerTrade,
            cleanTradesCount = cleanTrades.size,
            cleanTradesPercentage = cleanPercentage,
            lastTradeViolations = lastViolations
        )
    }

    fun generateFullAuditReportText(
        trades: List<TradeEntity>,
        startingCapital: Double = 100000.0,
        riskPct: Double = 2.0,
        maxTradesPerDay: Int = 3,
        dailyLossLimit: Double = 5000.0
    ): String {
        val summary = getAggregateLeakSummary(trades, startingCapital, riskPct, maxTradesPerDay, dailyLossLimit)
        val triggeredBehaviors = evaluateAllBehaviors(trades, startingCapital, riskPct, maxTradesPerDay, dailyLossLimit)
            .filter { it.incidentCount > 0 }
            .sortedWith(compareByDescending<BehaviorCodexItem> { it.rupeeCost }.thenByDescending { it.incidentCount })

        val sb = StringBuilder()
        sb.append("================================================================================\n")
        sb.append("TRADESWAY CLINICAL BEHAVIORAL AUDIT REPORT\n")
        sb.append("================================================================================\n\n")

        sb.append("1. EXECUTIVE AUDIT SUMMARY\n")
        sb.append("--------------------------------------------------------------------------------\n")
        sb.append("• Total Analyzed Trades: ${trades.size}\n")
        sb.append("• Total Financial Capital Leaked: ₹${String.format("%.2f", summary.totalLeakCost)}\n")
        sb.append("• Average Leaked Capital Per Trade: ₹${String.format("%.2f", summary.behaviorCostPerTrade)}\n")
        sb.append("• Triggered Behavioral Patterns: ${triggeredBehaviors.size}\n")
        sb.append("• Total Rule Infractions Logged: ${summary.totalIncidents}\n")
        sb.append("• Clean Disciplined Execution Rate: ${String.format("%.1f", summary.cleanTradesPercentage)}% (${summary.cleanTradesCount}/${trades.size} trades)\n\n")

        if (trades.size < 20) {
            sb.append("2. BEHAVIORAL REPORT UNLOCK STATUS\n")
            sb.append("--------------------------------------------------------------------------------\n")
            sb.append("Your behavior report will show once you log 20 trades (${trades.size}/20 logged).\n\n")
        } else {
            sb.append("2. LEAK ATTRIBUTION BY PSYCHOLOGY DOMAIN\n")
            sb.append("--------------------------------------------------------------------------------\n")
            summary.categoryBreakdown.forEach { cat ->
                sb.append("• ${cat.title}: ₹${String.format("%.2f", cat.rupeeCost)} (${cat.incidentCount} incidents)\n")
            }
            sb.append("\n")

            sb.append("3. TRIGGERED BEHAVIORS & CLINICAL GUIDANCE\n")
            sb.append("--------------------------------------------------------------------------------\n")
            if (triggeredBehaviors.isEmpty()) {
                sb.append("No destructive behavioral patterns detected across your ${trades.size} trades.\n\n")
            } else {
                triggeredBehaviors.forEachIndexed { idx, item ->
                    sb.append("${idx + 1}. ${item.title} (${item.categoryDisplayLabel})\n")
                    sb.append("   - Impact: -₹${String.format("%.2f", item.rupeeCost)} across ${item.incidentCount} trade(s)\n")
                    sb.append("   - Behavioral Breakdown: ${item.clinicalDiagnosis}\n")
                    sb.append("   - What To Do: ${item.whatToDo}\n")
                    sb.append("   - What Not To Do: ${item.whatNotToDo}\n\n")
                }
            }
        }

        sb.append("================================================================================\n")
        sb.append("LEGAL & NO-LIABILITY DISCLAIMER:\n")
        sb.append("This behavioral report is generated strictly for educational self-auditing based\n")
        sb.append("on your self-logged trade entries. It does not constitute financial, investment,\n")
        sb.append("or trading advice. We are not responsible for any trading profits or losses.\n")
        sb.append("================================================================================\n")

        return sb.toString()
    }
}
