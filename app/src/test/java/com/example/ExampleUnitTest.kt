package com.example

import com.example.data.BehaviorCodexEngine
import com.example.data.TempDemoTrades
import com.example.ui.info.InfoContentRepository
import com.example.ui.info.InfoTopic
import com.example.util.ExcelExportManager
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun demoTradesAndBilingualInfoTopics_areValidAndFormatCleanly() {
    val trades = TempDemoTrades.build20Trades()
    assertEquals(20, trades.size)

    val wins = trades.count { it.netPnL > 0 }
    val overallWinRate: Int = ((wins.toDouble() / trades.size) * 100).toInt()
    val formattedSubtitle = "Win Rate: $overallWinRate%"
    assertTrue(formattedSubtitle.startsWith("Win Rate: "))

    // Verify all 24 InfoTopics have complete English & Hindi content
    InfoTopic.entries.forEach { topic ->
      val content = InfoContentRepository.getTopicData(topic)
      assertTrue("English title missing for $topic", content.enTitle.isNotBlank())
      assertTrue("Hindi title missing for $topic", content.hiTitle.isNotBlank())
      assertTrue("English how-to-use empty for $topic", content.enHowToUse.isNotEmpty())
      assertTrue("Hindi how-to-use empty for $topic", content.hiHowToUse.isNotEmpty())
    }
  }

  @Test
  fun behaviorEngine_twentyTradeGate_andNoExposedRuleCodes() {
    val all20Trades = TempDemoTrades.build20Trades()
    val only5Trades = all20Trades.take(5)

    // Under 20 trades: report text must show the 20-trade unlock message
    val reportUnder20 = BehaviorCodexEngine.generateFullAuditReportText(only5Trades)
    assertTrue(reportUnder20.contains("Your behavior report will show once you log 20 trades"))
    assertFalse(reportUnder20.contains("BEH_01"))

    // 20 trades: report text unlocks triggered behaviors with What To Do & What Not To Do and zero BEH_ codes
    val reportAt20 = BehaviorCodexEngine.generateFullAuditReportText(all20Trades)
    assertTrue(reportAt20.contains("What To Do:"))
    assertTrue(reportAt20.contains("What Not To Do:"))
    assertTrue(reportAt20.contains("We are not responsible for any trading profits or losses"))
    assertFalse(reportAt20.contains("BEH_"))

    // Verify every behavior item has non-blank whatToDo and whatNotToDo
    val evaluated = BehaviorCodexEngine.evaluateAllBehaviors(all20Trades)
    assertEquals(32, evaluated.size)
    evaluated.forEach { item ->
      assertTrue(item.whatToDo.isNotBlank())
      assertTrue(item.whatNotToDo.isNotBlank())
    }
  }

  @Test
  fun excelExportManager_generatesValidXlsxWorkbooks() {
    val trades = TempDemoTrades.build20Trades()
    val singleBytes = ExcelExportManager.buildSingleTradeWorkbookBytes(trades.first())
    val historyBytes = ExcelExportManager.buildHistoryWorkbookBytes(trades, "All Trades")
    val behaviourBytes = ExcelExportManager.buildBehaviourReportAndTradesWorkbookBytes(
      trades = trades,
      disciplineIndex = 75,
      startingCapital = 100000.0,
      riskPct = 2.0,
      dailyQuota = 3,
      dailyLossLimit = 5000.0
    )

    assertTrue(singleBytes.isNotEmpty())
    assertTrue(historyBytes.isNotEmpty())
    assertTrue(behaviourBytes.isNotEmpty())

    // Inspect the 3-sheet Behaviour Report + Behavioral Graphs & Charts + All Logged Trades .xlsx ZIP entries
    val entryNames = mutableListOf<String>()
    var sheet1Xml = ""
    var sheet2Xml = ""
    var sheet3Xml = ""
    var chart1Xml = ""
    var chart2Xml = ""
    ZipInputStream(ByteArrayInputStream(behaviourBytes)).use { zis ->
      var entry = zis.nextEntry
      while (entry != null) {
        entryNames.add(entry.name)
        val content = zis.readBytes().toString(Charsets.UTF_8)
        if (entry.name == "xl/worksheets/sheet1.xml") sheet1Xml = content
        if (entry.name == "xl/worksheets/sheet2.xml") sheet2Xml = content
        if (entry.name == "xl/worksheets/sheet3.xml") sheet3Xml = content
        if (entry.name == "xl/charts/chart1.xml") chart1Xml = content
        if (entry.name == "xl/charts/chart2.xml") chart2Xml = content
        entry = zis.nextEntry
      }
    }

    assertTrue(entryNames.contains("[Content_Types].xml"))
    assertTrue(entryNames.contains("xl/workbook.xml"))
    assertTrue(entryNames.contains("xl/styles.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet1.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet2.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet3.xml"))
    assertTrue(entryNames.contains("xl/drawings/drawing1.xml"))
    assertTrue(entryNames.contains("xl/charts/chart1.xml"))
    assertTrue(entryNames.contains("xl/charts/chart2.xml"))
    assertTrue(entryNames.contains("xl/charts/chart3.xml"))
    assertTrue(sheet1Xml.contains("TRADESWAY CLINICAL BEHAVIORAL AUDIT REPORT"))
    assertTrue(sheet1Xml.contains("WHAT TO DO (CORRECTIVE PROTOCOL)"))
    assertTrue(sheet1Xml.contains("WHAT NOT TO DO (PROHIBITED ACTION)"))
    assertTrue(sheet2Xml.contains("SEPARATE INDIVIDUAL BEHAVIOR GRAPHS"))
    assertTrue(sheet2Xml.contains("<drawing r:id=\"rId1\"/>"))
    assertTrue(chart1Xml.contains("<c:barChart>"))
    assertTrue(chart2Xml.contains("<c:lineChart>"))
    assertTrue(sheet3Xml.contains("Instrument"))
    assertTrue(sheet3Xml.contains("Peak Profit Surrendered"))
  }
}
