package com.example.ui.info

data class InfoTopicData(
    val id: String,
    val enTitle: String,
    val hiTitle: String,
    val enCategory: String,
    val hiCategory: String,
    val enWhatItDoes: String,
    val hiWhatItDoes: String,
    val enHowToUse: List<String>,
    val hiHowToUse: List<String>,
    val enDataFields: List<Pair<String, String>>,
    val hiDataFields: List<Pair<String, String>>,
    val enProTips: String,
    val hiProTips: String
)

enum class InfoTopic(val id: String) {
    TAB_HOME("tab_home"),
    TAB_ADD_TRADE("tab_add_trade"),
    TAB_HISTORY("tab_history"),
    TAB_BEHAVIOUR("tab_behaviour"),
    TAB_MY_TRADER("tab_my_trader"),
    FUNC_RISK_CALCULATOR("func_risk_calc"),
    FUNC_TILT_GUARD("func_tilt_guard"),
    FUNC_QUOTA_LOCKOUT("func_quota_lockout"),
    FUNC_PROCESS_MATRIX("func_process_matrix"),
    FUNC_PRE_CHECKLIST("func_pre_checklist"),
    FUNC_BEHAVIOR_COST("func_behavior_cost"),
    FUNC_FACTORY_RESET("func_factory_reset"),
    FUNC_INSTRUMENT_ORDER("func_instrument_order"),
    FUNC_OPTION_STRIKE("func_option_strike"),
    FUNC_PRICE_SIZING("func_price_sizing"),
    FUNC_PROFIT_GIVEBACK("func_profit_giveback"),
    FUNC_EXIT_REASON("func_exit_reason"),
    FUNC_TIMESTAMPS("func_timestamps"),
    FUNC_STATE_OF_MIND("func_state_of_mind"),
    FUNC_CONVICTION_DOPAMINE("func_conviction_dopamine"),
    FUNC_PAIN_MIRROR("func_pain_mirror"),
    FUNC_TRADER_ARCHETYPE("func_trader_archetype"),
    FUNC_TRADING_RULES("func_trading_rules"),
    FUNC_DESKTOP_WARNING("func_desktop_warning")
}

object InfoContentRepository {

    fun getTopicData(topic: InfoTopic): InfoTopicData {
        return when (topic) {
            InfoTopic.TAB_HOME -> InfoTopicData(
                id = topic.id,
                enTitle = "Home Dashboard & Session Control Center",
                hiTitle = "होम डैशबोर्ड एवं सेशन कंट्रोल सेंटर",
                enCategory = "SYSTEM OVERVIEW",
                hiCategory = "सिस्टम अवलोकन",
                enWhatItDoes = "The Home Dashboard summarizes your overall Net P&L, Today's P&L, configured Risk Appetite (max risk per trade & daily loss limit), total trades logged, adjustable Daily Trade Quota, and live psychological status before you take any new trade.",
                hiWhatItDoes = "होम डैशबोर्ड एक नज़र में आपका कुल लाभ/हानि (Total P&L), आज का P&L, आपका रिस्क एपिटाइट (प्रति ट्रेड व दैनिक रिस्क सीमा), कुल दर्ज ट्रेड्स, दैनिक कोटा और मानसिक स्थिति दिखाता है।",
                enHowToUse = listOf(
                    "Review your Risk Appetite and Total P&L before entering the market.",
                    "Adjust today's Daily Trade Quota directly using the (-) and (+) controls inside the Quota card.",
                    "Check the Pre-Session Discipline card for active leak alerts and prescriptions.",
                    "Tap 'Log Executed Trade' to audit a newly closed trade."
                ),
                hiHowToUse = listOf(
                    "मार्केट में ट्रेड लेने से पहले अपना रिस्क एपिटाइट और कुल P&L जांचें।",
                    "कोटा कार्ड के अंदर (-) और (+) बटन से दैनिक ट्रेड सीमा को तुरंत घटाएं या बढ़ाएं।",
                    "प्री-सेशन कार्ड पर टैप करके अपनी पिछली गलतियों का सुधार देखें।",
                    "नया ट्रेड दर्ज करने के लिए 'Log Executed Trade' पर टैप करें।"
                ),
                enDataFields = listOf(
                    "Total P&L & Today P&L" to "All-time realized profit/loss and today's session P&L in ₹.",
                    "Risk Appetite" to "Your max risk per trade (%) and hard daily loss limit synced from My Trader.",
                    "Daily Quota Ring" to "Trades executed today vs your daily limit, editable inline with - / +.",
                    "Total Trades Logged" to "Count of all closed trades stored on your device."
                ),
                hiDataFields = listOf(
                    "कुल एवं आज का P&L" to "अब तक का कुल शुद्ध लाभ/हानि और आज का P&L रुपयों में।",
                    "रिस्क एपिटाइट" to "प्रति ट्रेड रिस्क और दैनिक अधिकतम नुकसान सीमा (My Trader से सिंक)।",
                    "दैनिक कोटा रिंग" to "आज के ट्रेड्स बनाम दैनिक सीमा; आप इसे यहीं से बढ़ा या घटा सकते हैं।",
                    "कुल लॉग किए गए ट्रेड्स" to "डिवाइस में दर्ज सभी ट्रेड्स की संख्या।"
                ),
                enProTips = "Discipline Rule: Never trade on a mobile phone during live markets. Use a desktop/computer for charting and use Tradesway on mobile strictly for journaling and auditing.",
                hiProTips = "अनुशासन नियम: लाइव मार्केट में कभी भी मोबाइल से ट्रेड न करें। चार्ट देखने व ऑर्डर लगाने के लिए हमेशा कंप्यूटर/लैपटॉप का उपयोग करें।"
            )

            InfoTopic.TAB_ADD_TRADE -> InfoTopicData(
                id = topic.id,
                enTitle = "Add Trade & Execution Audit Form",
                hiTitle = "ट्रेड एंट्री एवं साइकोलॉजी ऑडिट फॉर्म",
                enCategory = "EXECUTION PROTOCOL",
                hiCategory = "ट्रेड निष्पादन प्रोटोकॉल",
                enWhatItDoes = "Captures every mathematical and psychological detail of your trade — instrument, prices, stop-loss, profit giveback, timestamps, rule compliance, emotion, conviction, and urge. Every single field automatically feeds the Behaviour Intelligence Report.",
                hiWhatItDoes = "यह आपके ट्रेड का हर गणितीय और मानसिक विवरण (इंस्ट्रूमेंट, कीमतें, स्टॉप-लॉस, प्रॉफिट गिवबैक, समय, नियम पालन, मानसिक स्थिति और कॉन्फिडेंस) रिकॉर्ड करता है। यहाँ का सारा डेटा सीधे Behaviour Report में लिंक होता है।",
                enHowToUse = listOf(
                    "Pick your Instrument (NIFTY, BANKNIFTY, SENSEX, EQUITY) and BUY or SELL side.",
                    "Fill Entry Price, Exit Price, Quantity, Planned SL, Actual SL, and Target.",
                    "Record any Profit Giveback, Exit Reason, and Entry/Exit Timestamps.",
                    "Honestly mark whether you followed your plan and tag any mistakes.",
                    "Select State of Mind, adjust Confidence & Urge sliders, and tap Save."
                ),
                hiHowToUse = listOf(
                    "इंस्ट्रूमेंट (NIFTY, BANKNIFTY, EQUITY आदि) और BUY या SELL चुनें।",
                    "एंट्री प्राइस, एग्जिट प्राइस, क्वांटिटी, स्टॉप-लॉस और टारगेट भरें।",
                    "प्रॉफिट गिवबैक, एग्जिट का कारण और एंट्री/एग्जिट का समय दर्ज करें।",
                    "ईमानदारी से चुनें कि प्लान फॉलो हुआ या कोई नियम टूटा।",
                    "मानसिक स्थिति और स्लाइडर सेट करके 'Save Execution & Psychology' दबाएं।"
                ),
                enDataFields = listOf(
                    "Instrument & Prices" to "Computes live Net P&L and Risk:Reward automatically.",
                    "Behavioral Audit Flags" to "Directly triggers exact diagnostics inside the Behaviour Report.",
                    "Timestamps & Notes" to "Used to detect revenge spirals, midday boredom, and 3 PM desperation."
                ),
                hiDataFields = listOf(
                    "इंस्ट्रूमेंट और कीमतें" to "अपने आप लाइव नेट P&L और R:R अनुपात निकालता है।",
                    "बिहेवियरल ऑडिट फ्लैग्स" to "सीधे Behaviour टैब की फुल रिपोर्ट में गलतियों को ट्रिगर करते हैं।",
                    "टाइमस्टैम्प और नोट्स" to "रिवेंज स्पाइरल, दोपहर की बोरियत और 3 बजे की हड़बड़ी पकड़ते हैं।"
                ),
                enProTips = "100% Linked: Every trade you save here immediately updates Home stats, History ledger, Behaviour white-paper report graphs, and your My Trader profile.",
                hiProTips = "100% लिंक्ड: यहाँ सेव किया गया हर ट्रेड तुरंत Home, History, Behaviour की फुल रिपोर्ट ग्राफ और My Trader को अपडेट करता है।"
            )

            InfoTopic.TAB_HISTORY -> InfoTopicData(
                id = topic.id,
                enTitle = "Trade Execution Archive & Forensic Audit",
                hiTitle = "ट्रेड हिस्ट्री एवं निष्पादन ऑडिट",
                enCategory = "AUDIT TRAIL",
                hiCategory = "ऑडिट एवं रिकॉर्ड",
                enWhatItDoes = "Permanent ledger of all logged trades with quick filters (All, Mistakes, Disciplined, Winners, Losers). Tap any card to inspect full psychological notes and risk metrics.",
                hiWhatItDoes = "आपके सभी दर्ज ट्रेड्स का स्थायी रिकॉर्ड। आप फ़िल्टर से अनुशासित, गलती वाले, मुनाफे या नुकसान वाले ट्रेड्स अलग देख सकते हैं। किसी भी कार्ड पर टैप करके पूरा विवरण देखें।",
                enHowToUse = listOf(
                    "Use filter chips at the top to isolate rule-breaking trades.",
                    "Tap any trade card to inspect full forensic execution details.",
                    "Swipe or tap delete on an accidental entry."
                ),
                hiHowToUse = listOf(
                    "ऊपर के फ़िल्टर बटन से नियम तोड़ने वाले या अनुशासित ट्रेड्स अलग करें।",
                    "पूरा विवरण देखने के लिए किसी भी ट्रेड कार्ड पर टैप करें।",
                    "गलत एंट्री को हटाने के लिए डिलीट आइकन का उपयोग करें।"
                ),
                enDataFields = listOf(
                    "Filtered Realized P&L" to "Net P&L of currently filtered trades.",
                    "Forensic Sheet" to "Full entry/exit price, timestamps, urge score, and mistakes."
                ),
                hiDataFields = listOf(
                    "फ़िल्टर्ड P&L" to "चुने हुए फ़िल्टर के ट्रेड्स का कुल लाभ या हानि।",
                    "फॉरेंसिक शीट" to "एंट्री/एग्जिट प्राइस, समय, अर्ज स्कोर और गलतियों का ब्यौरा।"
                ),
                enProTips = "Review only your 'Mistakes' filter every Sunday to spot recurring patterns.",
                hiProTips = "हर रविवार केवल 'Mistakes' फ़िल्टर देखें ताकि बार-बार होने वाली गलतियां पकड़ में आएं।"
            )

            InfoTopic.TAB_BEHAVIOUR -> InfoTopicData(
                id = topic.id,
                enTitle = "Professional Behavioral Intelligence Report",
                hiTitle = "प्रोफेशनल बिहेवियरल इंटेलिजेंस रिपोर्ट",
                enCategory = "CLINICAL REPORT",
                hiCategory = "क्लिनिकल रिपोर्ट",
                enWhatItDoes = "Generates a clean, institutional white-paper psychological report from your Add Trade data. Basic P&L and adherence metrics update with every trade, while full behavioral graphs and triggered behavior breakdowns (What To Do & What Not To Do) unlock automatically once you log at least 20 trades.",
                hiWhatItDoes = "यह Add Trade में भरे गए आपके डेटा से एक साफ-सुथरी प्रोफेशनल रिपोर्ट तैयार करता है। बेसिक P&L हर ट्रेड के साथ अपडेट होता है, जबकि पूरे ग्राफ और ट्रिगर हुए व्यवहार का विस्तृत विश्लेषण (क्या करें और क्या न करें) 20 ट्रेड्स लॉग होने के बाद अपने आप खुल जाता है।",
                enHowToUse = listOf(
                    "Log at least 20 executed trades to unlock the full charts and triggered behavior diagnostics.",
                    "Tap 'Export Excel (Report + Trades)' at the top to export both the Behavioral Audit Report and all logged trades in one structured Excel (.xlsx) workbook.",
                    "Inspect the Equity Curve vs Disciplined Mirror graph to compare actual P&L with leak-free P&L.",
                    "For each triggered behavior, review the Breakdown, What To Do, and What Not To Do sections."
                ),
                hiHowToUse = listOf(
                    "पूरे चार्ट और बिहेवियर रिपोर्ट को अनलॉक करने के लिए कम से कम 20 ट्रेड्स लॉग करें।",
                    "सबसे ऊपर 'Export Excel (Report + Trades)' बटन दबाकर बिहेवियर रिपोर्ट और सभी ट्रेड्स को एक साथ Excel (.xlsx) फाइल में एक्सपोर्ट करें।",
                    "इक्विटी कर्व ग्राफ देखें: आपका असली P&L बनाम बिना गलती का संभावित P&L।",
                    "हर ट्रिगर हुए बिहेवियर के नीचे दिया गया 'What To Do' (क्या करें) और 'What Not To Do' (क्या न करें) पढ़ें।"
                ),
                enDataFields = listOf(
                    "20-Trade Unlock Gate" to "Ensures a statistically meaningful 20-trade sample before displaying behavioral diagnostics.",
                    "Disciplined Mirror P&L" to "What your profit/loss would be if you eliminated behavioral leaks.",
                    "Process vs Outcome Matrix" to "Breaks trades into Earned Edge, Business Cost, Lucky Trap, and Self-Sabotage."
                ),
                hiDataFields = listOf(
                    "20-ट्रेड अनलॉक नियम" to "सटीक मनोवैज्ञानिक विश्लेषण के लिए कम से कम 20 ट्रेड्स का सैंपल आवश्यक है।",
                    "डिसिप्लिन्ड मिरर P&L" to "यदि आप नियम न तोड़ते तो आपका कुल P&L कितना होता।",
                    "प्रोसेस बनाम आउटकम" to "ट्रेड्स को सही जीत, लकी ट्रैप, स्वीकार्य हानि और लीक में बांटता है।"
                ),
                enProTips = "Disclaimer: This report is strictly for personal self-auditing and educational discipline tracking. We are not responsible for any trading profits or losses.",
                hiProTips = "अस्वीकरण (Disclaimer): यह रिपोर्ट केवल स्व-मूल्यांकन और शैक्षणिक अनुशासन सुधार के लिए है। किसी भी लाभ या हानि के लिए हम जिम्मेदार नहीं हैं।"
            )

            InfoTopic.TAB_MY_TRADER -> InfoTopicData(
                id = topic.id,
                enTitle = "My Trader Profile, Risk Setup & Rules",
                hiTitle = "माई ट्रेडर प्रोफाइल, रिस्क सेटअप एवं नियम",
                enCategory = "PROFILE & SETUP",
                hiCategory = "प्रोफाइल और सेटअप",
                enWhatItDoes = "A clean, step-by-step control panel for your trading capital, per-trade risk limit, daily loss limit, position size calculator, active trader archetype, and your personal non-negotiable trading rules.",
                hiWhatItDoes = "यह आपकी ट्रेडिंग पूंजी, प्रति ट्रेड रिस्क सीमा, दैनिक नुकसान सीमा, पोजीशन साइज कैलकुलेटर, आपका सक्रिय ट्रेडर आर्कटाइप और आपके खुद के ट्रेडिंग नियमों को आसानी से सेट करने का पैनल है।",
                enHowToUse = listOf(
                    "Step 1: Enter your Trading Capital and pick your Risk % per trade (recommended 1%).",
                    "Step 2: Set your Hard Daily Loss Limit and Daily Max Trades.",
                    "Step 3: Tap 'Save Risk Settings' so Home and Add Trade stay synced.",
                    "Step 4: Use the Position Size Calculator before taking a trade.",
                    "Step 5: Add or check off your personal Non-Negotiable Trading Rules with the (+) button."
                ),
                hiHowToUse = listOf(
                    "स्टेप 1: अपनी कुल ट्रेडिंग पूंजी (Capital) और प्रति ट्रेड रिस्क % (सुझाव: 1%) सेट करें।",
                    "स्टेप 2: दैनिक अधिकतम नुकसान सीमा और प्रतिदिन अधिकतम ट्रेड्स तय करें।",
                    "स्टेप 3: 'Save Risk Settings' दबाएं ताकि Home और Add Trade अपडेट हो जाएं।",
                    "स्टेप 4: ट्रेड लेने से पहले पोजीशन साइज कैलकुलेटर से सही क्वांटिटी निकालें।",
                    "स्टेप 5: (+) बटन से अपने खुद के ट्रेडिंग नियम जोड़ें और टिक करें।"
                ),
                enDataFields = listOf(
                    "Capital & Risk Setup" to "Defines your safe risk budget synced to the Home dashboard.",
                    "Position Size Calculator" to "Calculates exact safe share/lot quantity from stop-loss points.",
                    "Custom Rules" to "Your personal checklist saved on device; add new rules anytime."
                ),
                hiDataFields = listOf(
                    "कैपिटल और रिस्क सेटअप" to "आपकी सुरक्षित रिस्क सीमा तय करता है जो Home स्क्रीन पर दिखती है।",
                    "पोजीशन साइज कैलकुलेटर" to "स्टॉप-लॉस पॉइंट्स के हिसाब से सुरक्षित क्वांटिटी बताता है।",
                    "कस्टम नियम" to "आपके व्यक्तिगत नियम जिन्हें आप (+) बटन से कभी भी जोड़ या हटा सकते हैं।"
                ),
                enProTips = "Keep risk per trade at 1%–2% so even 5 consecutive losses cannot harm your trading career.",
                hiProTips = "प्रति ट्रेड रिस्क 1% से 2% के बीच रखें ताकि लगातार नुकसान होने पर भी आपकी पूंजी सुरक्षित रहे।"
            )

            InfoTopic.FUNC_INSTRUMENT_ORDER -> InfoTopicData(
                id = topic.id,
                enTitle = "Instrument & Order Direction",
                hiTitle = "इंस्ट्रूमेंट एवं ऑर्डर की दिशा (BUY / SELL)",
                enCategory = "TRADE SETUP",
                hiCategory = "ट्रेड सेटअप",
                enWhatItDoes = "Selects what market index or stock you traded (NIFTY, BANKNIFTY, FINNIFTY, SENSEX, or custom EQUITY stock) and whether you went BUY (Long) or SELL (Short).",
                hiWhatItDoes = "यह तय करता है कि आपने किस इंडेक्स या शेयर (NIFTY, BANKNIFTY, FINNIFTY, SENSEX या EQUITY) में ट्रेड लिया और आपकी दिशा BUY (तेजी) थी या SELL (मंदी)।",
                enHowToUse = listOf(
                    "Tap an Index pill (auto-fills standard lot size) or tap EQUITY to type any stock symbol like RELIANCE.",
                    "Select BUY (Long) if you bought first expecting price to rise.",
                    "Select SELL (Short) if you sold first expecting price to fall."
                ),
                hiHowToUse = listOf(
                    "इंडेक्स चुनें (लॉट साइज अपने आप भर जाएगा) या EQUITY चुनकर किसी भी शेयर का नाम लिखें।",
                    "अगर आपने कीमत बढ़ने की उम्मीद में पहले खरीदा तो BUY (LONG) चुनें।",
                    "अगर आपने कीमत गिरने की उम्मीद में पहले बेचा तो SELL (SHORT) चुनें।"
                ),
                enDataFields = listOf(
                    "BUY (LONG)" to "Profit when Exit Price > Entry Price.",
                    "SELL (SHORT)" to "Profit when Entry Price > Exit Price."
                ),
                hiDataFields = listOf(
                    "BUY (LONG)" to "एग्जिट प्राइस, एंट्री प्राइस से ज्यादा होने पर मुनाफा।",
                    "SELL (SHORT)" to "एंट्री प्राइस, एग्जिट प्राइस से ज्यादा होने पर मुनाफा।"
                ),
                enProTips = "Always double-check BUY vs SELL so your Net P&L calculates accurately.",
                hiProTips = "सही P&L गणना के लिए BUY और SELL का चयन ध्यान से करें।"
            )

            InfoTopic.FUNC_OPTION_STRIKE -> InfoTopicData(
                id = topic.id,
                enTitle = "Option Type (CE / PE / NONE) & Strike Price",
                hiTitle = "ऑप्शन टाइप (CE / PE / NONE) और स्ट्राइक प्राइस",
                enCategory = "DERIVATIVES",
                hiCategory = "ऑप्शंस एवं स्ट्राइक",
                enWhatItDoes = "Records whether your trade was a Call Option (CE), Put Option (PE), or Cash/Futures (NONE), along with the exact Strike Price. Also helps detect Deep OTM lottery option habits in your Behaviour Report.",
                hiWhatItDoes = "यह रिकॉर्ड करता है कि आपका ट्रेड कॉल ऑप्शन (CE), पुट ऑप्शन (PE) या कैश/फ्यूचर (NONE) था, और उसका स्ट्राइक प्राइस क्या था। इससे Behaviour Report में सस्ते OTM ऑप्शन की लत का पता चलता है।",
                enHowToUse = listOf(
                    "Select CE for Call options, PE for Put options, or NONE for stocks/futures.",
                    "Enter or adjust the Strike Price using the (-) and (+) buttons."
                ),
                hiHowToUse = listOf(
                    "कॉल ऑप्शन के लिए CE, पुट के लिए PE, और सामान्य शेयर/फ्यूचर के लिए NONE चुनें।",
                    "(-) और (+) बटन या कीबोर्ड से सही स्ट्राइक प्राइस भरें।"
                ),
                enDataFields = listOf(
                    "CE / PE" to "Call Option (bullish) or Put Option (bearish).",
                    "Strike Price" to "Contract strike level (e.g., 24500)."
                ),
                hiDataFields = listOf(
                    "CE / PE" to "कॉल ऑप्शन (CE) या पुट ऑप्शन (PE)।",
                    "स्ट्राइक प्राइस" to "ऑप्शन कॉन्ट्रैक्ट का स्ट्राइक लेवल (जैसे 24500)।"
                ),
                enProTips = "Avoid ultra-cheap options under ₹50 — theta decay destroys expected value rapidly.",
                hiProTips = "₹50 से कम प्रीमियम वाले सस्ते OTM ऑप्शंस से बचें क्योंकि थीटा डीके उन्हें तेजी से जीरो कर देता है।"
            )

            InfoTopic.FUNC_PRICE_SIZING -> InfoTopicData(
                id = topic.id,
                enTitle = "Price & Sizing Triad (Entry, Exit, Quantity)",
                hiTitle = "प्राइस और क्वांटिटी (एंट्री, एग्जिट, मात्रा)",
                enCategory = "P&L ENGINE",
                hiCategory = "P&L गणना",
                enWhatItDoes = "Takes your actual Entry Price, Exit Price, and total Quantity (shares or total units across lots) to automatically calculate your live Net P&L in ₹.",
                hiWhatItDoes = "आपका एंट्री प्राइस, एग्जिट प्राइस और कुल क्वांटिटी लेकर तुरंत शुद्ध लाभ या हानि (Net P&L ₹) की गणना करता है।",
                enHowToUse = listOf(
                    "Enter exact average Entry Price (₹).",
                    "Enter exact average Exit Price (₹).",
                    "Enter total Quantity (e.g., 25 for 1 lot Nifty, or total shares in Equity).",
                    "Check the green/red NET P&L pill at the top right to confirm."
                ),
                hiHowToUse = listOf(
                    "सटीक एंट्री प्राइस (₹) भरें।",
                    "सटीक एग्जिट प्राइस (₹) भरें।",
                    "कुल क्वांटिटी भरें (जैसे निफ्टी 1 लॉट के लिए 25 या इक्विटी में कुल शेयर)।",
                    "ऊपर दाईं ओर दिखने वाले NET P&L बैज से गणना जांचें।"
                ),
                enDataFields = listOf(
                    "Entry & Exit (₹)" to "Executed trade prices per unit.",
                    "Quantity" to "Total units traded (lots × lot size)."
                ),
                hiDataFields = listOf(
                    "एंट्री और एग्जिट (₹)" to "प्रति शेयर या प्रति यूनिट निष्पादन मूल्य।",
                    "क्वांटिटी" to "कुल ट्रेडेड यूनिट्स (लॉट संख्या × लॉट साइज)।"
                ),
                enProTips = "Consistent position sizing prevents Martingale doubling traps after a loss.",
                hiProTips = "नुकसान के बाद कभी भी क्वांटिटी दोगुनी (Martingale) न करें।"
            )

            InfoTopic.FUNC_RISK_CALCULATOR -> InfoTopicData(
                id = topic.id,
                enTitle = "Risk Boundary Parameters & R:R Ratio",
                hiTitle = "रिस्क बाउंड्री पैरामीटर्स एवं R:R अनुपात",
                enCategory = "MATHEMATICAL SAFETY",
                hiCategory = "गणितीय सुरक्षा",
                enWhatItDoes = "Records your Planned Stop-Loss, Actual Stop-Loss (in case you moved it), and Target Price. Automatically calculates your Risk-to-Reward (R:R) ratio and detects Stop-Loss widening leaks.",
                hiWhatItDoes = "यह आपका नियोजित स्टॉप-लॉस (Planned SL), वास्तविक स्टॉप-लॉस (Actual SL) और टारगेट प्राइस रिकॉर्ड करता है। इससे R:R अनुपात निकलता है और स्टॉप-लॉस खिसकाने की गलती पकड़ी जाती है।",
                enHowToUse = listOf(
                    "Enter Planned SL: the stop-loss decided BEFORE entering the trade.",
                    "Enter Actual SL: the real stop-loss level where you exited or moved it to.",
                    "Enter Target Price: your intended profit booking price.",
                    "Watch the live R:R pill update (aim for at least 1:2 R:R)."
                ),
                hiHowToUse = listOf(
                    "Planned SL: ट्रेड लेने से पहले तय किया गया स्टॉप-लॉस भरें।",
                    "Actual SL: असल में आपने स्टॉप-लॉस कहाँ रखा या खिसकाया, वह भरें।",
                    "Target Price: अपना तय मुनाफा टारगेट भरें।",
                    "ऊपर R:R बैज देखें (कम से कम 1:2 R:R होना बेहतर है)।"
                ),
                enDataFields = listOf(
                    "Planned SL (₹)" to "Pre-trade risk boundary before clicking buy/sell.",
                    "Actual SL (₹)" to "Final stop-loss respected (differing from Planned SL flags SL widening).",
                    "Target Price (₹)" to "Pre-planned reward target."
                ),
                hiDataFields = listOf(
                    "Planned SL (₹)" to "ट्रेड से पहले तय किया गया स्टॉप-लॉस।",
                    "Actual SL (₹)" to "वास्तविक स्टॉप-लॉस (बदलने पर लीक के रूप में चिह्नित होता है)।",
                    "Target Price (₹)" to "नियोजित मुनाफा लक्ष्य।"
                ),
                enProTips = "Never widen your stop-loss during a live drawdown. Accept the planned loss cleanly.",
                hiProTips = "ट्रेड नुकसान में जाने पर स्टॉप-लॉस कभी पीछे न खींचें। तय रिस्क को शांति से स्वीकार करें।"
            )

            InfoTopic.FUNC_PROFIT_GIVEBACK -> InfoTopicData(
                id = topic.id,
                enTitle = "Profit Giveback Tracker (Peak Profit Surrendered)",
                hiTitle = "प्रॉफिट गिवबैक ट्रैकर (छोड़ा गया अधिकतम मुनाफा)",
                enCategory = "EXIT DISCIPLINE",
                hiCategory = "एग्जिट अनुशासन",
                enWhatItDoes = "Tracks how much open unrealized profit you gave back to the market before exiting. Example: your trade showed +₹4,000 live profit, you got greedy and didn't book or trail, and closed at +₹1,000 — your Profit Giveback is ₹3,000.",
                hiWhatItDoes = "यह मापता है कि ट्रेड के दौरान दिख रहा कितना मुनाफा आपने लालच या देर से एग्जिट करने के कारण वापस बाजार को दे दिया। उदाहरण: ट्रेड में +₹4,000 का प्रॉफिट दिखा, लेकिन आपने बुक नहीं किया और ₹1,000 पर निकले — तो प्रॉफिट गिवबैक ₹3,000 हुआ।",
                enHowToUse = listOf(
                    "If you exited near your peak or at planned target, leave this as 0.00.",
                    "If the trade went deep into profit and reversed before you exited, enter the difference (Peak Profit minus Final Exit Profit) in ₹.",
                    "This feeds directly into 'The Profit Bleeder' diagnostic in your Behaviour Report."
                ),
                hiHowToUse = listOf(
                    "यदि आप सही टारगेट या पीक के पास निकले हैं, तो इसे 0.00 रहने दें।",
                    "यदि बड़ा मुनाफा दिखने के बाद ट्रेड पलट गया, तो जितना मुनाफा हाथ से गया वह राशि (₹) यहाँ भरें।",
                    "यह डेटा Behaviour Report में 'Profit Bleeder' लीक की सटीक गणना करता है।"
                ),
                enDataFields = listOf(
                    "Peak Profit Surrendered (₹)" to "Rupees of open profit lost due to holding without trailing SL or booking."
                ),
                hiDataFields = listOf(
                    "Peak Profit Surrendered (₹)" to "मुनाफा बुक न करने या SL ट्रेल न करने से गंवाया गया खुला मुनाफा (₹)।"
                ),
                enProTips = "Book 50% quantity at 1:2 R:R and trail your stop-loss to cost so green trades never turn red.",
                hiProTips = "1:2 R:R पर 50% क्वांटिटी बुक करें और बाकी का स्टॉप-लॉस कॉस्ट पर ले आएं ताकि हरा ट्रेड कभी लाल न हो।"
            )

            InfoTopic.FUNC_EXIT_REASON -> InfoTopicData(
                id = topic.id,
                enTitle = "Exit Reason Selector",
                hiTitle = "एग्जिट कारण (ट्रेड बंद करने की वजह)",
                enCategory = "EXIT AUDIT",
                hiCategory = "एग्जिट ऑडिट",
                enWhatItDoes = "Records the true reason you closed the trade — Target Reached, Planned SL Hit, Fear / Premature Exit, Panic Exit, Trailing SL, or Time Exit. Directly powers Exit Trap diagnostics in Behaviour Report.",
                hiWhatItDoes = "यह दर्ज करता है कि आपने ट्रेड क्यों बंद किया — टारगेट पूरा हुआ, स्टॉप-लॉस कटा, डर से जल्दी निकले, पैनिक में निकले या ट्रेलिंग SL कटा। यह Behaviour Report के एग्जिट ट्रैप को पकड़ता है।",
                enHowToUse = listOf(
                    "Tap the Exit Reason card to open the bottom sheet.",
                    "Pick the most honest reason why you exited the position."
                ),
                hiHowToUse = listOf(
                    "कार्ड पर टैप करके विकल्पों की सूची खोलें।",
                    "सबसे ईमानदार कारण चुनें कि आपने ट्रेड क्यों बंद किया।"
                ),
                enDataFields = listOf(
                    "Fear / Panic Exits" to "Automatically flagged in Behaviour Report as Premature Profit Snatch or Panic Disconnect."
                ),
                hiDataFields = listOf(
                    "डर / पैनिक एग्जिट" to "रिपोर्ट में अपने आप 'Premature Profit Snatch' या 'Panic Disconnect' के रूप में दर्ज होता है।"
                ),
                enProTips = "Tracking why you exit reveals whether fear is cutting your winners short.",
                hiProTips = "एग्जिट का कारण लिखने से पता चलता है कि कहीं डर की वजह से आप अच्छे मुनाफे वाले ट्रेड जल्दी तो नहीं काट रहे।"
            )

            InfoTopic.FUNC_TIMESTAMPS -> InfoTopicData(
                id = topic.id,
                enTitle = "Execution Timestamps (Entry & Exit Time)",
                hiTitle = "एंट्री और एग्जिट का समय (Execution Timestamps)",
                enCategory = "TIME ANALYTICS",
                hiCategory = "समय विश्लेषण",
                enWhatItDoes = "Records the exact date and time you entered and exited the trade. The Behaviour Engine uses these timestamps to detect Revenge Spirals (re-entering within 3 mins of a loss), Midday Boredom (11:30 AM–1:30 PM), and 3:00 PM Desperation trades.",
                hiWhatItDoes = "यह ट्रेड लेने और बंद करने का सटीक दिन व समय दर्ज करता है। बिहेवियर इंजन इसी समय से पकड़ता है कि क्या आपने नुकसान के 3 मिनट के अंदर रिवेंज ट्रेड लिया, या दोपहर की बोरियत / 3 बजे की हड़बड़ी में ट्रेड किया।",
                enHowToUse = listOf(
                    "Tap Entry Time to select the date and exact time you entered the order.",
                    "Tap Exit Time to select when you closed the position.",
                    "Tap OK on the high-contrast picker to confirm."
                ),
                hiHowToUse = listOf(
                    "Entry Time पर टैप करके ट्रेड लेने की तारीख और समय चुनें।",
                    "Exit Time पर टैप करके ट्रेड बंद करने का समय चुनें।",
                    "कन्फर्म करने के लिए OK बटन दबाएं।"
                ),
                enDataFields = listOf(
                    "Entry Time" to "Exact order entry date & clock time.",
                    "Exit Time" to "Exact order closure date & clock time."
                ),
                hiDataFields = listOf(
                    "एंट्री टाइम" to "ऑर्डर लगाने की तारीख और समय।",
                    "एग्जिट टाइम" to "पोजीशन बंद करने की तारीख और समय।"
                ),
                enProTips = "If your worst losses cluster between 11:30 AM – 1:30 PM or after 2:45 PM, block those hours completely.",
                hiProTips = "यदि आपके ज्यादातर नुकसान 11:30–1:30 या 2:45 के बाद होते हैं, तो उस समय ट्रेड करना पूरी तरह बंद कर दें।"
            )

            InfoTopic.FUNC_PRE_CHECKLIST -> InfoTopicData(
                id = topic.id,
                enTitle = "1-Tap Behavioral Audit & 8 Mistake Badges",
                hiTitle = "1-टैप बिहेवियरल ऑडिट एवं 8 गलती बैज",
                enCategory = "PROCESS COMPLIANCE",
                hiCategory = "नियम पालन जांच",
                enWhatItDoes = "Evaluates whether you followed your written trading plan 100% or broke rules (FOMO, Revenge, Chased Entry, Early Entry, Late Entry, SL Moved Away, Extra Trade, Averaged Down). Directly computes your Discipline Index and Behavioral Cost.",
                hiWhatItDoes = "यह जांचता है कि आपने अपने ट्रेडिंग प्लान का 100% पालन किया या कोई गलती की (FOMO, रिवेंज, चेज्ड एंट्री, अर्ली/लेट एंट्री, SL खिसकाना, एक्स्ट्रा ट्रेड, एवरेजिंग डाउन)। यही आपके डिसिप्लिन स्कोर और बिहेवियर कॉस्ट को तय करता है।",
                enHowToUse = listOf(
                    "If you followed every single rule, keep 'YES (100% PLAN)' selected.",
                    "If ANY rule was broken, tap 'NO (RULE LEAK)' or tap the specific Mistake Badges below.",
                    "Tapping any mistake badge automatically switches the plan status to Rule Leak."
                ),
                hiHowToUse = listOf(
                    "यदि आपने सभी नियमों का पालन किया, तो 'YES (100% PLAN)' चुनें।",
                    "यदि कोई भी गलती हुई हो, तो नीचे दिए गए 8 गलती बैज में से संबंधित बैज पर टैप करें।",
                    "कोई भी गलती चुनने पर यह डेटा सीधे Behaviour Report में जुड़ जाएगा।"
                ),
                enDataFields = listOf(
                    "Master Plan Switch" to "YES = Pure disciplined execution; NO = Rule break logged.",
                    "8 Mistake Badges" to "Pinpoints exact psychological flaws for targeted prescriptions."
                ),
                hiDataFields = listOf(
                    "मास्टर प्लान स्विच" to "YES = पूरी तरह अनुशासित ट्रेड; NO = नियम का उल्लंघन।",
                    "8 गलती बैज" to "सटीक मानसिक कमजोरी पहचानकर रिपोर्ट में समाधान बताता है।"
                ),
                enProTips = "Tagging Revenge or SL Moved activates the Emergency Tilt Guard to stop emotional blowups.",
                hiProTips = "Revenge या SL Moved चुनने पर तुरंत इमरजेंसी टिल्ट गार्ड चालू होकर आपके बाकी पैसे बचाता है।"
            )

            InfoTopic.FUNC_STATE_OF_MIND -> InfoTopicData(
                id = topic.id,
                enTitle = "State of Mind (Emotional Context)",
                hiTitle = "मानसिक स्थिति (State of Mind)",
                enCategory = "PSYCHOLOGY TAG",
                hiCategory = "मनोविज्ञान टैग",
                enWhatItDoes = "Records the emotional state you were in during the trade (Calm & Focused, Anxious/Rushed, Overconfident, Frustrated/Angry, Exhausted/Distracted, or Neutral). The Behaviour Report correlates your Win Rate & P&L with each mindset.",
                hiWhatItDoes = "यह दर्ज करता है कि ट्रेड लेते समय आपका मन कैसा था (शांत व केंद्रित, घबराया हुआ, अति-आत्मविश्वासी, गुस्से में, थका हुआ या सामान्य)। Behaviour Report बताती है कि किस मानसिक स्थिति में आप जीतते हैं और किसमें हारते हैं।",
                enHowToUse = listOf(
                    "Tap the State of Mind card.",
                    "Choose the emotion that most honestly reflects your mindset during execution."
                ),
                hiHowToUse = listOf(
                    "State of Mind कार्ड पर टैप करें।",
                    "अपनी वास्तविक मानसिक स्थिति ईमानदारी से चुनें।"
                ),
                enDataFields = listOf(
                    "Calm & Focused" to "Optimal trading mindset.",
                    "Frustrated / Anxious / Exhausted" to "High-risk tilt states tracked in your Behaviour Report."
                ),
                hiDataFields = listOf(
                    "Calm & Focused" to "ट्रेडिंग के लिए सर्वोत्तम शांत अवस्था।",
                    "Frustrated / Anxious / Exhausted" to "हाई-रिस्क अवस्थाएं जिनका नुकसान रिपोर्ट में दिखता है।"
                ),
                enProTips = "Never click Buy or Sell when Frustrated, Angry, or Exhausted.",
                hiProTips = "गुस्से, तनाव या थकान की स्थिति में कभी भी ट्रेड न लें।"
            )

            InfoTopic.FUNC_CONVICTION_DOPAMINE -> InfoTopicData(
                id = topic.id,
                enTitle = "Conviction & Urge to Trade (Dopamine) Meters",
                hiTitle = "कॉन्फिडेंस एवं ट्रेड करने की बेचैनी (डोपामीन मीटर)",
                enCategory = "IMPULSE TELEMETRY",
                hiCategory = "इम्पल्स ट्रैकिंग",
                enWhatItDoes = "Two 1-to-5 tactile sliders measuring (1) Confidence Level in your setup's technical edge, and (2) Urge to Trade — how much impulsive dopamine/itch drove you to click the button.",
                hiWhatItDoes = "ये दो स्लाइडर (1 से 5) मापते हैं: (1) आपके सेटअप पर आपका कॉन्फिडेंस कितना था, और (2) ट्रेड लेने की बेचैनी/जल्दबाज़ी (Dopamine Urge) कितनी थी।",
                enHowToUse = listOf(
                    "Slide Confidence Level from 1 (Zero Conviction) to 5 (Supreme A+ Conviction).",
                    "Slide Urge to Trade from 1 (Patiently Waited) to 5 (Compulsive Itch).",
                    "High Urge (4–5) with Low Confidence (1–2) is a classic gambling signature."
                ),
                hiHowToUse = listOf(
                    "Confidence Level को 1 (कम विश्वास) से 5 (मजबूत A+ सेटअप) के बीच सेट करें।",
                    "Urge to Trade को 1 (धैर्यपूर्वक इंतज़ार) से 5 (बेकाबू बेचैनी) के बीच सेट करें।",
                    "कम कॉन्फिडेंस और ज्यादा बेचैनी का मतलब है कि आप जुआ खेल रहे हैं।"
                ),
                enDataFields = listOf(
                    "Confidence Level (1–5)" to "Measures technical conviction before entry.",
                    "Urge to Trade (1–5)" to "Measures dopamine impulse; >= 4 flags impulsivity & boredom gambling."
                ),
                hiDataFields = listOf(
                    "कॉन्फिडेंस लेवल (1–5)" to "सेटअप की गुणवत्ता और विश्वास का स्तर।",
                    "अर्ज टू ट्रेड (1–5)" to "ट्रेड लेने की जल्दबाज़ी; 4 या 5 होने पर इम्पल्सिव ट्रेडिंग चिह्नित होती है।"
                ),
                enProTips = "Best institutional trades have High Confidence (4–5) and Low Urge (1–2).",
                hiProTips = "सबसे बेहतरीन ट्रेड्स में कॉन्फिडेंस ज्यादा (4–5) और बेचैनी कम (1–2) होती है।"
            )

            InfoTopic.FUNC_PAIN_MIRROR -> InfoTopicData(
                id = topic.id,
                enTitle = "The Pain Mirror (Real-Time Behavior Cost ₹)",
                hiTitle = "द पेन मिरर (रियल-टाइम बिहेवियर कॉस्ट ₹)",
                enCategory = "CAPITAL ATTRITION",
                hiCategory = "पूंजी नुकसान दर्पण",
                enWhatItDoes = "Shows in real time BEFORE you even save the trade how many Rupees were lost purely because of breaking your rules rather than normal market probability.",
                hiWhatItDoes = "ट्रेड सेव करने से पहले ही आपको आईना दिखाता है कि नियम तोड़ने की वजह से इस ट्रेड में आपके कितने रुपये बर्बाद हुए।",
                enHowToUse = listOf(
                    "Watch this card turn green (₹0.00) when your trade is 100% disciplined — even if it was a small planned loss.",
                    "Watch it turn red with the exact Rupee penalty whenever a mistake badge is active on a losing trade."
                ),
                hiHowToUse = listOf(
                    "जब आप नियमों का पालन करते हैं तो यह हरा (₹0.00) रहता है — चाहे छोटा स्टॉप-लॉस ही क्यों न कटा हो।",
                    "गलती के साथ नुकसान होने पर यह लाल होकर सटीक बर्बाद राशि (₹) दिखाता है।"
                ),
                enDataFields = listOf(
                    "Behavior Cost (₹)" to "₹0.00 for disciplined trades; full or excess loss for undisciplined trades."
                ),
                hiDataFields = listOf(
                    "बिहेवियर कॉस्ट (₹)" to "अनुशासित ट्रेड पर ₹0.00; नियम टूटने पर हुआ अतिरिक्त या पूरा नुकसान।"
                ),
                enProTips = "Your #1 job is keeping The Pain Mirror at ₹0.00 across every trade.",
                hiProTips = "आपका सबसे बड़ा लक्ष्य हर ट्रेड में पेन मिरर को ₹0.00 रखना है।"
            )

            InfoTopic.FUNC_TILT_GUARD -> InfoTopicData(
                id = topic.id,
                enTitle = "Emergency Tilt Guard & 15-Minute Lockout",
                hiTitle = "इमरजेंसी टिल्ट गार्ड एवं 15-मिनट लॉकआउट",
                enCategory = "CRITICAL SAFETY CIRCUIT",
                hiCategory = "आपातकालीन सुरक्षा",
                enWhatItDoes = "A hard circuit breaker that activates when you breach your daily loss limit, exceed your daily trade quota, or log a Revenge / SL-Moved trade — locking trade entries for a 15-minute biological reset.",
                hiWhatItDoes = "जब आप दैनिक नुकसान सीमा पार करते हैं, ट्रेड कोटा खत्म करते हैं या रिवेंज/SL खिसकाने का ट्रेड दर्ज करते हैं, तो यह 15 मिनट के लिए टर्मिनल को लॉक करके आपका बाकी पैसा बचाता है।",
                enHowToUse = listOf(
                    "Step away from the screen for 15 minutes when triggered.",
                    "Take 10 deep breaths, drink water, and let cortisol drop.",
                    "Only override in true emergencies by typing the exact confirmation sentence."
                ),
                hiHowToUse = listOf(
                    "चालू होने पर 15 मिनट के लिए स्क्रीन से दूर हट जाएं।",
                    "10 गहरी सांसें लें, पानी पिएं और दिमाग को शांत करें।",
                    "अति आवश्यक होने पर ही पूरा वाक्य टाइप करके लॉक हटाएं।"
                ),
                enDataFields = listOf(
                    "Triggers" to "Daily loss limit breach, quota exhaustion, Revenge entry, or SL moved."
                ),
                hiDataFields = listOf(
                    "ट्रिगर्स" to "दैनिक लॉस लिमिट, कोटा समाप्ति, रिवेंज ट्रेड या स्टॉप-लॉस खिसकाना।"
                ),
                enProTips = "Never fight the market after a drawdown — 15 minutes away saves weeks of capital.",
                hiProTips = "नुकसान के तुरंत बाद बाजार से न लड़ें — 15 मिनट का ब्रेक हफ्तों की मेहनत बचाता है।"
            )

            InfoTopic.FUNC_QUOTA_LOCKOUT -> InfoTopicData(
                id = topic.id,
                enTitle = "Daily Session Quota & Inline Stepper",
                hiTitle = "दैनिक ट्रेड कोटा एवं त्वरित नियंत्रण",
                enCategory = "OVERTRADING GUARD",
                hiCategory = "ओवर-ट्रेडिंग सुरक्षा",
                enWhatItDoes = "Caps the maximum number of trades allowed per day to stop over-trading and brokerage churn. You can adjust your quota anytime using the (-) and (+) buttons directly on the Home screen or in My Trader.",
                hiWhatItDoes = "एक दिन में अधिकतम ट्रेड्स की सीमा तय करता है ताकि बार-बार ट्रेड लेने (Over-trading) की आदत रुके। आप Home स्क्रीन पर ही (-) और (+) बटन से कोटा बढ़ा या घटा सकते हैं।",
                enHowToUse = listOf(
                    "Tap (-) or (+) inside the Daily Quota card to adjust your allowed daily trades (1 to 10).",
                    "Recommended setting: 2 to 3 high-conviction trades per day.",
                    "Once reached, the terminal alerts you to stop trading for the day."
                ),
                hiHowToUse = listOf(
                    "होम स्क्रीन के कोटा कार्ड में (-) या (+) दबाकर अपनी दैनिक सीमा (1 से 10) बदलें।",
                    "सुझाव: प्रतिदिन 2 से 3 सर्वश्रेष्ठ ट्रेड्स की सीमा रखें।",
                    "सीमा पूरी होते ही ऐप आपको उस दिन ट्रेडिंग बंद करने की चेतावनी देगा।"
                ),
                enDataFields = listOf(
                    "Today Count / Quota" to "Trades executed today out of your daily cap."
                ),
                hiDataFields = listOf(
                    "आज के ट्रेड / कोटा" to "तय सीमा में से आज लिए गए ट्रेड्स की संख्या।"
                ),
                enProTips = "Fewer, higher-quality setups outperform 10 random scalps every single month.",
                hiProTips = "दिन में 10 बेतुके ट्रेड्स के बजाय 2 बेहतरीन सेटअप हमेशा ज्यादा मुनाफा देते हैं।"
            )

            InfoTopic.FUNC_PROCESS_MATRIX -> InfoTopicData(
                id = topic.id,
                enTitle = "Process vs Outcome 4-Quadrant Matrix",
                hiTitle = "प्रोसेस बनाम परिणाम (4-क्वाड्रेंट मैट्रिक्स)",
                enCategory = "EVALUATION MATRIX",
                hiCategory = "मूल्यांकन मैट्रिक्स",
                enWhatItDoes = "Separates trading discipline from luck by grouping all logged trades into 4 quadrants: Process Wins (Good Win), Lucky Idiot Trap (Bad Win), Acceptable Losses (Good Loss), and Behavioral Leaks (Bad Loss).",
                hiWhatItDoes = "आपके ट्रेड्स को 4 भागों में बांटता है: सही जीत (Process Wins), तुक्के की जीत (Lucky Trap), नियम वाला छोटा नुकसान (Acceptable Loss), और गलती का नुकसान (Behavioral Leaks)।",
                enHowToUse = listOf(
                    "Tap any of the 4 quadrant cards in the Behaviour Report to drill down into the exact trades inside that quadrant.",
                    "Maximize the left column (Process Wins + Acceptable Losses) and shrink the right column to zero."
                ),
                hiHowToUse = listOf(
                    "किसी भी क्वाड्रेंट कार्ड पर टैप करके उसके अंदर के सभी ट्रेड्स की सूची देखें।",
                    "बाईं तरफ के दोनों बॉक्स (सही प्रोसेस) को बढ़ाएं और दाईं तरफ की गलतियों को शून्य करें।"
                ),
                enDataFields = listOf(
                    "Good Win / Good Loss" to "Trades where your plan was 100% followed.",
                    "Bad Win / Bad Loss" to "Trades where rules were broken."
                ),
                hiDataFields = listOf(
                    "सही जीत / स्वीकार्य हानि" to "जहाँ प्लान का 100% पालन हुआ।",
                    "तुक्के की जीत / बिहेवियरल लीक" to "जहाँ नियमों का उल्लंघन हुआ।"
                ),
                enProTips = "A Bad Win is more dangerous than a Good Loss because it rewards bad habits.",
                hiProTips = "नियम तोड़कर मिली जीत सबसे खतरनाक होती है क्योंकि वह गलत आदत को बढ़ावा देती है।"
            )

            InfoTopic.FUNC_BEHAVIOR_COST -> InfoTopicData(
                id = topic.id,
                enTitle = "Behavior Leak Cost vs Disciplined Mirror P&L",
                hiTitle = "बिहेवियर लीक कॉस्ट बनाम डिसिप्लिन्ड मिरर P&L",
                enCategory = "FINANCIAL IMPACT",
                hiCategory = "वित्तीय प्रभाव",
                enWhatItDoes = "Compares your actual Net P&L against your Disciplined Mirror P&L — proving in exact Rupees how much richer your account would be without emotional rule breaks.",
                hiWhatItDoes = "आपके असली P&L की तुलना बिना गलतियों वाले 'Disciplined Mirror P&L' से करता है और दिखाता है कि नियम न तोड़ने पर आपके पास कितने अतिरिक्त रुपये होते।",
                enHowToUse = listOf(
                    "Compare the Blue/Green Disciplined Mirror line with your Actual Equity line on the graph.",
                    "The vertical gap between the two lines is your hidden Behavioral Tax."
                ),
                hiHowToUse = listOf(
                    "ग्राफ पर अपनी असली P&L लाइन और डिसिप्लिन्ड मिरर लाइन के बीच का अंतर देखें।",
                    "दोनों लाइनों के बीच का गैप ही आपकी गलतियों का असली खर्च है।"
                ),
                enDataFields = listOf(
                    "Actual P&L" to "Your real net result.",
                    "Disciplined Mirror" to "Actual P&L + Behavioral Leak Cost."
                ),
                hiDataFields = listOf(
                    "वास्तविक P&L" to "आपका असली शुद्ध परिणाम।",
                    "डिसिप्लिन्ड मिरर" to "वास्तविक P&L + गलतियों से गंवाई गई राशि।"
                ),
                enProTips = "Closing the gap between Actual and Mirror P&L is the fastest path to consistent profitability.",
                hiProTips = "असली और मिरर लाइन का अंतर कम करना ही सफल ट्रेडर बनने का सबसे तेज रास्ता है।"
            )

            InfoTopic.FUNC_TRADER_ARCHETYPE -> InfoTopicData(
                id = topic.id,
                enTitle = "Active Trader Archetype Profile",
                hiTitle = "आपका सक्रिय ट्रेडर आर्कटाइप",
                enCategory = "TRADER IDENTITY",
                hiCategory = "ट्रेडर पहचान",
                enWhatItDoes = "Automatically analyzes your logged trade history to identify your dominant behavioral personality (The Rule Follower, The Early Entrant, The Chaser, The Profit Giver, or The Revenge Trader).",
                hiWhatItDoes = "आपके दर्ज किए गए ट्रेड्स का विश्लेषण करके बताता है कि अभी आपका प्रमुख ट्रेडिंग स्वभाव क्या है — जैसे The Rule Follower, The Chaser, The Revenge Trader आदि।",
                enHowToUse = listOf(
                    "Log trades honestly in Add Trade — your Archetype updates dynamically in real time.",
                    "Aim to maintain 'The Rule Follower' archetype across all sessions."
                ),
                hiHowToUse = listOf(
                    "Add Trade में ईमानदारी से ट्रेड दर्ज करें — आपका आर्कटाइप अपने आप अपडेट होगा।",
                    "लगातार 'The Rule Follower' बने रहने का लक्ष्य रखें।"
                ),
                enDataFields = listOf(
                    "Active Archetype" to "Calculated from your highest-frequency behavioral tag across all trades."
                ),
                hiDataFields = listOf(
                    "सक्रिय आर्कटाइप" to "आपके सभी ट्रेड्स में सबसे ज्यादा दोहराए गए व्यवहार से तय होता है।"
                ),
                enProTips = "Identity shapes habits: trade like a systematic Rule Follower, not a gambler.",
                hiProTips = "सही पहचान सही आदतें बनाती है: हमेशा एक अनुशासित 'Rule Follower' की तरह ट्रेड करें।"
            )

            InfoTopic.FUNC_TRADING_RULES -> InfoTopicData(
                id = topic.id,
                enTitle = "Personal Non-Negotiable Trading Rules",
                hiTitle = "व्यक्तिगत अटल ट्रेडिंग नियम (Custom Rules)",
                enCategory = "DISCIPLINE CHARTER",
                hiCategory = "अनुशासन नियम",
                enWhatItDoes = "Your personal pre-market rulebook. Check off rules as you honor them each day, tap the (+) button to add your own custom trading rules, or remove rules you no longer need.",
                hiWhatItDoes = "यह आपकी व्यक्तिगत ट्रेडिंग नियमावली है। रोज़ नियम पालन पर टिक करें, (+) बटन से अपने खुद के नए नियम जोड़ें, और अनावश्यक नियमों को हटाएं।",
                enHowToUse = listOf(
                    "Tap the (+) button at the top right of the Rules card to add any custom rule.",
                    "Tap a rule checkbox to mark it honored for today's session.",
                    "Tap the delete icon on any rule to remove it. All rules are saved automatically."
                ),
                hiHowToUse = listOf(
                    "नया नियम जोड़ने के लिए कार्ड के ऊपर (+) बटन पर टैप करें।",
                    "नियम का पालन होने पर चेकबॉक्स पर टिक करें।",
                    "किसी भी नियम को हटाने के लिए डिलीट आइकन दबाएं। सभी नियम अपने आप सेव हो जाते हैं।"
                ),
                enDataFields = listOf(
                    "Saved Rules" to "Persisted permanently on your phone so your rulebook stays intact."
                ),
                hiDataFields = listOf(
                    "सेव किए गए नियम" to "आपके फोन में स्थायी रूप से सुरक्षित रहते हैं।"
                ),
                enProTips = "Write 1 custom rule for your biggest past mistake (e.g., 'No trades after 2:30 PM').",
                hiProTips = "अपनी सबसे बड़ी पुरानी गलती को रोकने के लिए कम से कम 1 कस्टम नियम जरूर जोड़ें।"
            )

            InfoTopic.FUNC_FACTORY_RESET -> InfoTopicData(
                id = topic.id,
                enTitle = "Reset Journal Data (Clean Slate)",
                hiTitle = "जर्नल डेटा रीसेट (नई शुरुआत)",
                enCategory = "DATA MANAGEMENT",
                hiCategory = "डेटा प्रबंधन",
                enWhatItDoes = "All your trades and settings stay saved privately on your phone even after closing the app. Use 'Reset Journal to Zero' whenever you want to clear all past trades and begin fresh.",
                hiWhatItDoes = "आपके सभी ट्रेड्स और सेटिंग्स आपके फोन में सुरक्षित रहते हैं। जब आप सभी पुराने ट्रेड्स मिटाकर बिल्कुल नई शुरुआत करना चाहें, तो 'Reset Journal to Zero' बटन का उपयोग करें।",
                enHowToUse = listOf(
                    "Tap 'Reset Journal to Zero' and confirm in the popup dialog.",
                    "All logged trades are wiped, Discipline Index returns to 100%, and locks reset."
                ),
                hiHowToUse = listOf(
                    "'Reset Journal to Zero' पर टैप करें और कन्फर्म डायलॉग में पुष्टि करें।",
                    "सभी ट्रेड्स मिट जाएंगे और स्कोर वापस 100% हो जाएगा।"
                ),
                enDataFields = listOf(
                    "Saved Trades" to "Count of trades currently stored privately on your device."
                ),
                hiDataFields = listOf(
                    "सेव किए गए ट्रेड्स" to "डिवाइस पर सुरक्षित कुल ट्रेड्स की संख्या।"
                ),
                enProTips = "Your risk settings and custom rules remain safe when clearing trade history.",
                hiProTips = "ट्रेड हिस्ट्री साफ करने पर आपकी रिस्क सेटिंग्स और कस्टम नियम सुरक्षित रहते हैं।"
            )

            InfoTopic.FUNC_DESKTOP_WARNING -> InfoTopicData(
                id = topic.id,
                enTitle = "Trade on Desktop/Computer — Not Mobile",
                hiTitle = "मोबाइल पर नहीं, केवल कंप्यूटर/डेस्कटॉप पर ट्रेड करें",
                enCategory = "EXECUTION SAFETY",
                hiCategory = "सुरक्षित ट्रेडिंग वातावरण",
                enWhatItDoes = "Reminds you every session why professional traders execute orders only on a full computer/desktop monitor with multi-timeframe charts, and avoid impulsive one-thumb mobile trading.",
                hiWhatItDoes = "यह हर सेशन में याद दिलाता है कि प्रोफेशनल ट्रेडर्स चार्ट देखने और ऑर्डर लगाने के लिए हमेशा कंप्यूटर/डेस्कटॉप का इस्तेमाल करते हैं, क्योंकि मोबाइल पर जल्दबाज़ी और FOMO में गलत ट्रेड होने का खतरा बहुत ज्यादा होता है।",
                enHowToUse = listOf(
                    "Analyze charts and place broker orders strictly on a laptop or desktop screen.",
                    "Use Tradesway on your mobile phone as a dedicated discipline journal & audit companion.",
                    "Tap the close (X) icon on the banner once acknowledged for this session."
                ),
                hiHowToUse = listOf(
                    "चार्ट विश्लेषण और ब्रोकर ऑर्डर हमेशा लैपटॉप या डेस्कटॉप पर ही करें।",
                    "मोबाइल पर Tradesway का उपयोग केवल जर्नल लिखने और रिपोर्ट देखने के लिए करें।",
                    "पढ़ने के बाद आप इस बैनर को इस सेशन के लिए बंद कर सकते हैं।"
                ),
                enDataFields = listOf(
                    "Risk Notice" to "Tradesway is an educational journaling & self-audit tool and holds zero liability for market gains or losses."
                ),
                hiDataFields = listOf(
                    "अस्वीकरण" to "Tradesway केवल स्व-ऑडिट और अनुशासन ट्रैकिंग ऐप है; किसी भी वित्तीय लाभ या हानि की जिम्मेदारी यूज़र की स्वयं की है।"
                ),
                enProTips = "Deleting your broker app from your phone (or keeping it desktop-only) eliminates 60% of impulse FOMO trades overnight.",
                hiProTips = "केवल कंप्यूटर पर ट्रेड करने की आदत डालने से 60% तक इम्पल्सिव और FOMO ट्रेड्स अपने आप बंद हो जाते हैं।"
            )
        }
    }
}
