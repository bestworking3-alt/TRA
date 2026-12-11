package com.example.data

import java.util.Calendar

/**
 * TEMPORARY 20-TRADE DEMO DATASET (Requested by user for live preview & testing).
 * Easily removable with 1 tap via "Reset Journal to Zero" / "Remove Demo Data"
 * or by deleting this file when ready for production.
 */
object TempDemoTrades {

    private fun timeAt(daysAgo: Int, hourOfDay: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun build20Trades(): List<TradeEntity> {
        return listOf(
            // 1. Day -9: Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 140.0,
                exitPrice = 188.0,
                quantity = 75, // +₹3,600
                plannedSl = 120.0,
                actualSl = 120.0,
                plannedTarget = 190.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "CE",
                strikePrice = 24500.0,
                entryTimestamp = timeAt(9, 9, 32),
                exitTimestamp = timeAt(9, 10, 5),
                timestamp = timeAt(9, 10, 5),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 4,
                urgeLevel = 1,
                notes = "Clean 5m breakout retest above VWAP. Respected target.",
                strategy = "VWAP Breakout"
            ),

            // 2. Day -9: Clean Disciplined Loss (Acceptable Business Cost)
            TradeEntity(
                instrument = "BANKNIFTY",
                side = "BUY",
                entryPrice = 260.0,
                exitPrice = 230.0,
                quantity = 30, // -₹900
                plannedSl = 230.0,
                actualSl = 230.0,
                plannedTarget = 320.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Planned SL Hit (Acceptable Business Cost)",
                optionType = "PE",
                strikePrice = 51800.0,
                entryTimestamp = timeAt(9, 10, 45),
                exitTimestamp = timeAt(9, 11, 2),
                timestamp = timeAt(9, 11, 2),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 4,
                urgeLevel = 2,
                notes = "Setup invalidated cleanly. Hard SL hit with zero hesitation.",
                strategy = "Breakdown Retest"
            ),

            // 3. Day -8: FOMO + Chased Entry Loss (Self-Sabotage -> BEH_01)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 195.0,
                exitPrice = 145.0,
                quantity = 75, // -₹3,750
                plannedSl = 165.0,
                actualSl = 145.0,
                plannedTarget = 240.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Panic Manual Exit (Psychological Premature Cut)",
                optionType = "CE",
                strikePrice = 24600.0,
                entryTimestamp = timeAt(8, 9, 22),
                exitTimestamp = timeAt(8, 9, 41),
                timestamp = timeAt(8, 9, 41),
                stateOfMind = "Anxious / Rushed (High Stress)",
                isPlanFollowed = false,
                isFomo = true,
                isChased = true,
                confidenceLevel = 2,
                urgeLevel = 5,
                notes = "Chased huge green candle at open without waiting for pullback.",
                strategy = "Impulse Chase"
            ),

            // 4. Day -8: Revenge Re-Entry After FOMO Loss (Self-Sabotage -> BEH_17)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 160.0,
                exitPrice = 112.0,
                quantity = 75, // -₹3,600
                plannedSl = 140.0,
                actualSl = 112.0,
                plannedTarget = 200.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Panic Manual Exit (Psychological Premature Cut)",
                optionType = "PE",
                strikePrice = 24550.0,
                entryTimestamp = timeAt(8, 9, 55),
                exitTimestamp = timeAt(8, 10, 18),
                timestamp = timeAt(8, 10, 18),
                stateOfMind = "Frustrated / Angry (Pre-Tilt State)",
                isPlanFollowed = false,
                isRevenge = true,
                confidenceLevel = 2,
                urgeLevel = 5,
                notes = "Tried to recover morning FOMO loss immediately.",
                strategy = "Revenge Scalp"
            ),

            // 5. Day -7: Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "FINNIFTY",
                side = "BUY",
                entryPrice = 110.0,
                exitPrice = 152.0,
                quantity = 65, // +₹2,730
                plannedSl = 92.0,
                actualSl = 92.0,
                plannedTarget = 155.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "CE",
                strikePrice = 23200.0,
                entryTimestamp = timeAt(7, 10, 10),
                exitTimestamp = timeAt(7, 10, 52),
                timestamp = timeAt(7, 10, 52),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 5,
                urgeLevel = 1,
                notes = "Waited patiently for 15m candle close above resistance.",
                strategy = "Structure Breakout"
            ),

            // 6. Day -7: Midday Boredom Gambling Loss (Self-Sabotage -> BEH_04)
            TradeEntity(
                instrument = "BANKNIFTY",
                side = "BUY",
                entryPrice = 210.0,
                exitPrice = 165.0,
                quantity = 30, // -₹1,350
                plannedSl = 185.0,
                actualSl = 165.0,
                plannedTarget = 260.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Panic Manual Exit (Psychological Premature Cut)",
                optionType = "CE",
                strikePrice = 52000.0,
                entryTimestamp = timeAt(7, 12, 20),
                exitTimestamp = timeAt(7, 12, 48),
                timestamp = timeAt(7, 12, 48),
                stateOfMind = "Exhausted / Distracted (Cognitive Fatigue)",
                isPlanFollowed = false,
                isEarlyEntry = true,
                confidenceLevel = 2,
                urgeLevel = 4,
                notes = "Choppy midday sideways range. Entered out of boredom.",
                strategy = "Range Scalp"
            ),

            // 7. Day -6: Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "BANKNIFTY",
                side = "BUY",
                entryPrice = 240.0,
                exitPrice = 345.0,
                quantity = 30, // +₹3,150
                plannedSl = 205.0,
                actualSl = 205.0,
                plannedTarget = 350.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "PE",
                strikePrice = 51600.0,
                entryTimestamp = timeAt(6, 9, 40),
                exitTimestamp = timeAt(6, 10, 28),
                timestamp = timeAt(6, 10, 28),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 5,
                urgeLevel = 1,
                notes = "Textbook supply zone rejection with high volume.",
                strategy = "Supply Rejection"
            ),

            // 8. Day -6: Lucky Idiot Trap — Rule Broken but Profitable (BEH_23)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 132.0,
                exitPrice = 158.0,
                quantity = 75, // +₹1,950
                plannedSl = 115.0,
                actualSl = 115.0,
                plannedTarget = 165.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Trailing SL Hit (Capital Protected)",
                optionType = "CE",
                strikePrice = 24650.0,
                entryTimestamp = timeAt(6, 13, 55),
                exitTimestamp = timeAt(6, 14, 15),
                timestamp = timeAt(6, 14, 15),
                stateOfMind = "Overconfident (Post-Win Euphoria)",
                isPlanFollowed = false,
                isFomo = true,
                isEarlyEntry = true,
                confidenceLevel = 4,
                urgeLevel = 4,
                notes = "Jumped before candle close after morning win; got lucky on spike.",
                strategy = "Momentum Spike"
            ),

            // 9. Day -5: Stop-Loss Moved Wider -> Heavy Leak (Self-Sabotage -> BEH_07)
            TradeEntity(
                instrument = "SENSEX",
                side = "BUY",
                entryPrice = 310.0,
                exitPrice = 215.0,
                quantity = 40, // -₹3,800 (planned SL 275 -> ₹1,400, moved SL -> extra ₹2,400 leak)
                plannedSl = 275.0,
                actualSl = 215.0,
                plannedTarget = 390.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Panic Manual Exit (Psychological Premature Cut)",
                optionType = "CE",
                strikePrice = 80500.0,
                entryTimestamp = timeAt(5, 10, 5),
                exitTimestamp = timeAt(5, 11, 15),
                timestamp = timeAt(5, 11, 15),
                stateOfMind = "Anxious / Rushed (High Stress)",
                isPlanFollowed = false,
                isSlMoved = true,
                confidenceLevel = 3,
                urgeLevel = 4,
                notes = "Shifted SL down hoping it would bounce back to breakeven.",
                strategy = "Support Bounce"
            ),

            // 10. Day -5: Clean Disciplined Equity Win (Earned Edge)
            TradeEntity(
                instrument = "RELIANCE",
                side = "BUY",
                entryPrice = 2940.0,
                exitPrice = 2976.0,
                quantity = 50, // +₹1,800
                plannedSl = 2922.0,
                actualSl = 2922.0,
                plannedTarget = 2976.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "NONE",
                strikePrice = 0.0,
                entryTimestamp = timeAt(5, 13, 45),
                exitTimestamp = timeAt(5, 14, 50),
                timestamp = timeAt(5, 14, 50),
                stateOfMind = "Neutral (Routine Execution)",
                isPlanFollowed = true,
                confidenceLevel = 4,
                urgeLevel = 1,
                notes = "Clean 1:2 intraday equity trend continuation.",
                strategy = "EMA Pullback"
            ),

            // 11. Day -4: Clean Disciplined Loss (Acceptable Business Cost)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 155.0,
                exitPrice = 141.0,
                quantity = 75, // -₹1,050
                plannedSl = 141.0,
                actualSl = 141.0,
                plannedTarget = 190.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Planned SL Hit (Acceptable Business Cost)",
                optionType = "PE",
                strikePrice = 24400.0,
                entryTimestamp = timeAt(4, 9, 48),
                exitTimestamp = timeAt(4, 10, 6),
                timestamp = timeAt(4, 10, 6),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 4,
                urgeLevel = 2,
                notes = "False breakdown; accepted planned ₹1,050 business loss cleanly.",
                strategy = "Breakdown Retest"
            ),

            // 12. Day -4: Profit Giveback Leak (Self-Sabotage -> BEH_08)
            TradeEntity(
                instrument = "BANKNIFTY",
                side = "BUY",
                entryPrice = 280.0,
                exitPrice = 245.0,
                quantity = 30, // -₹1,050, plus ₹3,600 peak profit surrendered!
                plannedSl = 250.0,
                actualSl = 245.0,
                plannedTarget = 380.0,
                peakProfitSurrendered = 3600.0,
                exitReason = "Panic Manual Exit (Psychological Premature Cut)",
                optionType = "CE",
                strikePrice = 52100.0,
                entryTimestamp = timeAt(4, 11, 5),
                exitTimestamp = timeAt(4, 12, 10),
                timestamp = timeAt(4, 12, 10),
                stateOfMind = "Overconfident (Post-Win Euphoria)",
                isPlanFollowed = false,
                isLateEntry = true,
                confidenceLevel = 3,
                urgeLevel = 3,
                notes = "Was up +₹3,600 MTM but refused to trail SL and watched it turn red.",
                strategy = "Trend Hold"
            ),

            // 13. Day -3: Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 128.0,
                exitPrice = 176.0,
                quantity = 75, // +₹3,600
                plannedSl = 108.0,
                actualSl = 108.0,
                plannedTarget = 175.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "CE",
                strikePrice = 24700.0,
                entryTimestamp = timeAt(3, 9, 36),
                exitTimestamp = timeAt(3, 10, 22),
                timestamp = timeAt(3, 10, 22),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 5,
                urgeLevel = 1,
                notes = "A+ opening range breakout with strong institutional volume.",
                strategy = "ORB Breakout"
            ),

            // 14. Day -3: Averaging Down on Loser (Self-Sabotage -> BEH_12)
            TradeEntity(
                instrument = "BANKNIFTY",
                side = "BUY",
                entryPrice = 290.0,
                exitPrice = 225.0,
                quantity = 45, // -₹2,925
                plannedSl = 260.0,
                actualSl = 225.0,
                plannedTarget = 350.0,
                peakProfitSurrendered = 0.0,
                exitReason = "System 3:15 PM Auto-Squareoff",
                optionType = "PE",
                strikePrice = 51900.0,
                entryTimestamp = timeAt(3, 14, 10),
                exitTimestamp = timeAt(3, 15, 15),
                timestamp = timeAt(3, 15, 15),
                stateOfMind = "Frustrated / Angry (Pre-Tilt State)",
                isPlanFollowed = false,
                isAveragedDown = true,
                isSlMoved = true,
                confidenceLevel = 2,
                urgeLevel = 5,
                notes = "Added extra lot while down to lower average cost. Costly mistake.",
                strategy = "Counter-Trend Fade"
            ),

            // 15. Day -2: Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "SENSEX",
                side = "BUY",
                entryPrice = 220.0,
                exitPrice = 315.0,
                quantity = 30, // +₹2,850
                plannedSl = 190.0,
                actualSl = 190.0,
                plannedTarget = 315.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "CE",
                strikePrice = 80800.0,
                entryTimestamp = timeAt(2, 9, 44),
                exitTimestamp = timeAt(2, 10, 35),
                timestamp = timeAt(2, 10, 35),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 4,
                urgeLevel = 1,
                notes = "Booked full 1:3 target strictly on desktop terminal.",
                strategy = "VWAP Breakout"
            ),

            // 16. Day -2: Clean Disciplined Equity Loss (Acceptable Business Cost)
            TradeEntity(
                instrument = "HDFCBANK",
                side = "SELL",
                entryPrice = 1650.0,
                exitPrice = 1664.0,
                quantity = 50, // -₹700
                plannedSl = 1664.0,
                actualSl = 1664.0,
                plannedTarget = 1618.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Planned SL Hit (Acceptable Business Cost)",
                optionType = "NONE",
                strikePrice = 0.0,
                entryTimestamp = timeAt(2, 11, 15),
                exitTimestamp = timeAt(2, 11, 34),
                timestamp = timeAt(2, 11, 34),
                stateOfMind = "Neutral (Routine Execution)",
                isPlanFollowed = true,
                confidenceLevel = 3,
                urgeLevel = 2,
                notes = "Shorted resistance breakdown; stopped out cleanly for small loss.",
                strategy = "Resistance Short"
            ),

            // 17. Day -1: Lucky Idiot Trap — Extra Trade Overquota Profit (BEH_23)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 118.0,
                exitPrice = 136.0,
                quantity = 75, // +₹1,350
                plannedSl = 102.0,
                actualSl = 102.0,
                plannedTarget = 150.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Trailing SL Hit (Capital Protected)",
                optionType = "PE",
                strikePrice = 24500.0,
                entryTimestamp = timeAt(1, 14, 30),
                exitTimestamp = timeAt(1, 14, 52),
                timestamp = timeAt(1, 14, 52),
                stateOfMind = "Overconfident (Post-Win Euphoria)",
                isPlanFollowed = false,
                isExtraTrade = true,
                isChased = true,
                confidenceLevel = 3,
                urgeLevel = 4,
                notes = "Took 4th extra scalp after finishing quota; lucky small profit.",
                strategy = "Late Session Scalp"
            ),

            // 18. Day -1: Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "FINNIFTY",
                side = "BUY",
                entryPrice = 96.0,
                exitPrice = 140.0,
                quantity = 65, // +₹2,860
                plannedSl = 78.0,
                actualSl = 78.0,
                plannedTarget = 140.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "CE",
                strikePrice = 23400.0,
                entryTimestamp = timeAt(1, 10, 15),
                exitTimestamp = timeAt(1, 10, 58),
                timestamp = timeAt(1, 10, 58),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 5,
                urgeLevel = 1,
                notes = "Entered after candle close on pullback. Clean execution.",
                strategy = "EMA Pullback"
            ),

            // 19. Today (Trade 1 of 2 today): Clean Disciplined Win (Earned Edge)
            TradeEntity(
                instrument = "NIFTY",
                side = "BUY",
                entryPrice = 148.0,
                exitPrice = 186.0,
                quantity = 75, // +₹2,850
                plannedSl = 130.0,
                actualSl = 130.0,
                plannedTarget = 186.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Target Reached (Plan Success)",
                optionType = "CE",
                strikePrice = 24750.0,
                entryTimestamp = timeAt(0, 9, 35),
                exitTimestamp = timeAt(0, 10, 12),
                timestamp = timeAt(0, 10, 12),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 5,
                urgeLevel = 1,
                notes = "Morning trend continuation above day high. 100% plan respected.",
                strategy = "ORB Breakout"
            ),

            // 20. Today (Trade 2 of 2 today): Clean Disciplined Small Loss (Acceptable Business Cost)
            // Keeps Today Quota at 2/3 and Today Net P&L at +₹2,100 so no lockout triggers on open!
            TradeEntity(
                instrument = "BANKNIFTY",
                side = "BUY",
                entryPrice = 235.0,
                exitPrice = 210.0,
                quantity = 30, // -₹750
                plannedSl = 210.0,
                actualSl = 210.0,
                plannedTarget = 295.0,
                peakProfitSurrendered = 0.0,
                exitReason = "Planned SL Hit (Acceptable Business Cost)",
                optionType = "PE",
                strikePrice = 52000.0,
                entryTimestamp = timeAt(0, 10, 50),
                exitTimestamp = timeAt(0, 11, 10),
                timestamp = timeAt(0, 11, 10),
                stateOfMind = "Calm & Focused (Optimal State)",
                isPlanFollowed = true,
                confidenceLevel = 4,
                urgeLevel = 2,
                notes = "Clean stop-loss respected. 1 setup left in today's quota.",
                strategy = "Supply Rejection"
            )
        )
    }
}
