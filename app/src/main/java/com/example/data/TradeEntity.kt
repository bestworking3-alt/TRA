package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "trades")
data class TradeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val instrument: String,         // e.g. "NIFTY", "BANKNIFTY", "FINNIFTY", "SENSEX", "EQUITY"
    val side: String,               // "BUY" or "SELL"
    val entryPrice: Double,
    val exitPrice: Double,
    val quantity: Int,
    val plannedSl: Double = 0.0,
    val actualSl: Double = 0.0,
    val plannedTarget: Double = 0.0,
    val peakProfitSurrendered: Double = 0.0,
    val exitReason: String = "Target Reached",
    val optionType: String = "NONE", // "CE", "PE", "NONE"
    val strikePrice: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val entryTimestamp: Long = System.currentTimeMillis(),
    val exitTimestamp: Long = System.currentTimeMillis(),
    val stateOfMind: String = "Calm & Focused (Optimal State)",

    // Behavioral Audit Parameters
    val isPlanFollowed: Boolean = true,
    val isFomo: Boolean = false,
    val isRevenge: Boolean = false,
    val isChased: Boolean = false,
    val isEarlyEntry: Boolean = false,
    val isLateEntry: Boolean = false,
    val isSlMoved: Boolean = false,
    val isExtraTrade: Boolean = false,
    val isAveragedDown: Boolean = false,

    // Tactile Sliders
    val confidenceLevel: Int = 3, // 1 to 5
    val urgeLevel: Int = 1,       // 1 to 5

    val notes: String = "",
    val strategy: String = "Price Action"
) {
    val netPnL: Double
        get() {
            return if (side.equals("BUY", ignoreCase = true)) {
                (exitPrice - entryPrice) * quantity
            } else {
                (entryPrice - exitPrice) * quantity
            }
        }

    val leakCount: Int
        get() {
            var count = 0
            if (!isPlanFollowed) count++
            if (isFomo) count++
            if (isRevenge) count++
            if (isChased) count++
            if (isEarlyEntry) count++
            if (isLateEntry) count++
            if (isSlMoved) count++
            if (isExtraTrade) count++
            if (isAveragedDown) count++
            return count
        }

    val isDisciplined: Boolean
        get() = isPlanFollowed && leakCount == 0

    val behaviorCost: Double
        get() {
            if (isDisciplined) return 0.0
            if (isSlMoved && actualSl > 0.0 && plannedSl > 0.0 && netPnL < 0) {
                val plannedLoss = kotlin.math.abs(entryPrice - plannedSl) * quantity
                val actualLoss = kotlin.math.abs(netPnL)
                val extraLoss = actualLoss - plannedLoss
                return if (extraLoss > 0) extraLoss else actualLoss
            }
            return if (netPnL < 0) kotlin.math.abs(netPnL) else 0.0
        }

    val pnlFormatted: String
        get() {
            val prefix = if (netPnL > 0) "+₹" else if (netPnL < 0) "-₹" else "₹"
            val absVal = kotlin.math.abs(netPnL)
            return prefix + String.format("%.2f", absVal)
        }

    val formattedDate: String
        get() {
            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }

    val displayInstrumentName: String
        get() {
            return if (optionType != "NONE" && strikePrice > 0) {
                "$instrument ${strikePrice.toInt()} $optionType"
            } else {
                instrument
            }
        }

    val riskRewardRatioFormatted: String
        get() {
            val riskPerUnit = kotlin.math.abs(entryPrice - plannedSl)
            val profitPerUnit = kotlin.math.abs(plannedTarget - entryPrice)
            if (riskPerUnit <= 0.0 || profitPerUnit <= 0.0) return "1:1.0"
            val ratio = profitPerUnit / riskPerUnit
            return "1:" + String.format("%.1f", ratio)
        }
}
