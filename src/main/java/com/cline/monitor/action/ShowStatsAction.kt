package com.cline.monitor.action

import com.cline.monitor.notification.ClineNotifier
import com.cline.monitor.storage.StatsStateComponent
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.ProjectManager

class ShowStatsAction : AnAction("Show Cline Statistics", "显示 Cline 代码统计", null) {

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: ProjectManager.getInstance().defaultProject
        val stats = StatsStateComponent.getInstance().getTodayStats()
        ClineNotifier(project).showStatsNotification(stats)
    }
}
