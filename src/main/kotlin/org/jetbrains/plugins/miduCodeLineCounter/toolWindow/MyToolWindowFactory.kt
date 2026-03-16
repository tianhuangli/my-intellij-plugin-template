package org.jetbrains.plugins.miduCodeLineCounter.toolWindow

import com.intellij.openapi.application.readAction
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.content.ContentFactory
import com.intellij.ui.table.JBTable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.plugins.miduCodeLineCounter.MyBundle
import org.jetbrains.plugins.miduCodeLineCounter.services.MyProjectService
import java.awt.BorderLayout
import javax.swing.JButton
import javax.swing.SwingUtilities
import javax.swing.table.DefaultTableModel

class MyToolWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val myToolWindow = MyToolWindow(project, toolWindow)
        val content = ContentFactory.getInstance().createContent(myToolWindow.getContent(), null, false)
        toolWindow.contentManager.addContent(content)
    }

    override fun shouldBeAvailable(project: Project) = true

    class MyToolWindow(
        private val project: Project,
        toolWindow: ToolWindow,
    ) {
        private val service = project.service<MyProjectService>()
        private val coroutineScope = CoroutineScope(Dispatchers.Default)

        private val columnNames = arrayOf(
            MyBundle.message("column.extension"),
            MyBundle.message("column.files"),
            MyBundle.message("column.totalLines"),
            MyBundle.message("column.codeLines"),
            MyBundle.message("column.blankLines"),
        )

        private val tableModel = object : DefaultTableModel(columnNames, 0) {
            override fun isCellEditable(row: Int, column: Int) = false
        }

        private val summaryLabel = JBLabel(MyBundle.message("summary.ready"))

        fun getContent(): JBPanel<JBPanel<*>> {
            val table = JBTable(tableModel)
            val scrollPane = JBScrollPane(table)

            val refreshButton = JButton(MyBundle.message("button.refresh")).apply {
                addActionListener { refreshStats() }
            }

            return JBPanel<JBPanel<*>>(BorderLayout()).apply {
                add(scrollPane, BorderLayout.CENTER)
                add(JBPanel<JBPanel<*>>().apply {
                    add(refreshButton)
                    add(summaryLabel)
                }, BorderLayout.SOUTH)
            }
        }

        private fun refreshStats() {
            summaryLabel.text = MyBundle.message("summary.counting")
            tableModel.rowCount = 0

            coroutineScope.launch {
                val statsList = readAction { service.countLines() }

                SwingUtilities.invokeLater {
                    for (stats in statsList) {
                        tableModel.addRow(
                            arrayOf<Any>(
                                ".${stats.extension}",
                                stats.fileCount,
                                stats.lineCount,
                                stats.codeLineCount,
                                stats.blankLineCount,
                            )
                        )
                    }

                    val totalFiles = statsList.sumOf { it.fileCount }
                    val totalLines = statsList.sumOf { it.lineCount }
                    val totalCodeLines = statsList.sumOf { it.codeLineCount }
                    summaryLabel.text = MyBundle.message(
                        "summary.result",
                        totalFiles,
                        totalLines,
                        totalCodeLines,
                    )
                }
            }
        }
    }
}
