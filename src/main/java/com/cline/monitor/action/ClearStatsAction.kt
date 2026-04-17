package com.cline.monitor.action

import com.cline.monitor.ClineActivityMonitorPlugin
import com.cline.monitor.notification.ClineNotifier
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.ProjectManager

class ClearStatsAction : AnAction("Clear Statistics", "清空统计数据", null) {

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: ProjectManager.getInstance().defaultProject
        ClineActivityMonitorPlugin.getInstance()?.clearStats()
        ClineNotifier(project).showWarningNotification("统计数据已清空")
    }
}
