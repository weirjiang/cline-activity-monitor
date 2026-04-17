package com.cline.monitor.notification

import com.cline.monitor.parser.models.DailyStats
import com.cline.monitor.parser.models.FileContext
import com.cline.monitor.storage.StatsStateComponent
import com.intellij.notification.Notification
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications
import com.intellij.openapi.project.Project
import org.slf4j.LoggerFactory

class ClineNotifier(private val project: Project) {

    private val logger = LoggerFactory.getLogger(ClineNotifier::class.java)
    private val notificationGroupId = "Cline Activity Monitor"

    fun showWriteNotification(fileContext: FileContext, addedLines: Int, deletedLines: Int) {
        val todayStats = StatsStateComponent.getInstance().getTodayStats()
        val title = buildWriteTitle(addedLines)
        val content = buildWriteContent(fileContext.path, addedLines, deletedLines, todayStats)
        notify(title, content, NotificationType.INFORMATION)
        logger.info("Cline write notification: {} lines in {}", addedLines, fileContext.path)
    }

    fun showCommitRatioNotification(totalLines: Int, aiLines: Int) {
        val ratio = if (totalLines > 0) aiLines.toDouble() / totalLines else 0.0
        val percent = "%.1f%%".format(ratio * 100)
        val title = "Git 提交完成 - AI 占比 $percent"
        val content = buildString {
            append("本次提交: $totalLines 行\n")
            append("AI 生成: $aiLines 行 ($percent)")
        }
        notify(title, content, NotificationType.INFORMATION)
    }

    fun showStatsNotification(stats: DailyStats) {
        notify("Cline 今日统计", buildStatsContent(stats), NotificationType.INFORMATION)
    }

    fun showWarningNotification(message: String) {
        notify("Cline 监控", message, NotificationType.WARNING)
    }

    fun clearLocalCache() {
        // State is now in StatsStateComponent; nothing local to clear
    }

    private fun buildWriteTitle(addedLines: Int): String = when {
        addedLines == 0 -> "Cline 修改了文件"
        addedLines <= 10 -> "Cline 写入了 $addedLines 行代码"
        addedLines <= 50 -> "Cline 写入了 $addedLines 行代码"
        addedLines <= 100 -> "Cline 写入了 $addedLines 行代码"
        else -> "Cline 写入了 $addedLines 行代码"
    }

    private fun buildWriteContent(
        filePath: String,
        addedLines: Int,
        deletedLines: Int,
        stats: DailyStats
    ): String {
        val fileName = filePath.substringAfterLast('/').substringAfterLast('\\')
        return buildString {
            append("文件: $fileName\n")
            if (addedLines > 0) append("新增: +$addedLines 行\n")
            if (deletedLines > 0) append("删除: -$deletedLines 行\n")
            append("\n今日: 修改 ${stats.filesModified} 个文件")
            if (stats.totalCommitLines > 0) {
                append(" | AI 占比 ${stats.aiRatioPercent}")
            }
        }
    }

    private fun buildStatsContent(stats: DailyStats): String {
        return buildString {
            append("日期: ${stats.date}\n\n")
            append("Cline 活动\n")
            append("  修改文件: ${stats.filesModified} 个\n")
            append("  完成任务: ${stats.tasksCompleted} 个\n")
            if (stats.totalCommitLines > 0) {
                append("\nGit 提交统计\n")
                append("  提交总行数: ${stats.totalCommitLines}\n")
                append("  AI 生成行数: ${stats.aiCommitLines}\n")
                append("  AI 代码占比: ${stats.aiRatioPercent}")
            } else {
                append("\n暂无提交数据（提交代码后将显示 AI 占比）")
            }
        }
    }

    private fun notify(title: String, content: String, type: NotificationType) {
        try {
            val group = NotificationGroupManager.getInstance().getNotificationGroup(notificationGroupId)
            val notification = group.createNotification(title, content, type)
            Notifications.Bus.notify(notification, project)
        } catch (e: Exception) {
            // Fallback for environments where NotificationGroupManager isn't available
            val notification = Notification(notificationGroupId, title, content, type)
            Notifications.Bus.notify(notification, project)
        }
    }
}
