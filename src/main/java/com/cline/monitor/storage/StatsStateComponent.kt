package com.cline.monitor.storage

import com.cline.monitor.parser.models.DailyStats
import com.google.gson.GsonBuilder
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import org.slf4j.LoggerFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

@Service(Service.Level.APP)
class StatsStateComponent {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val stateFile = File(System.getProperty("user.home"), ".cline/monitor/stats.json")
    private var state: PersistentState = loadState()

    data class PersistentState(
        val clineEditedFiles: MutableMap<String, Long> = mutableMapOf(),
        val processedEventKeys: MutableSet<String> = mutableSetOf(),
        val dailyStats: MutableMap<String, StoredDailyStats> = mutableMapOf()
    )

    data class StoredDailyStats(
        var totalAddedLines: Int = 0,
        var totalDeletedLines: Int = 0,
        var filesModified: Int = 0,
        var tasksCompleted: Int = 0,
        var totalCommitLines: Int = 0,
        var aiCommitLines: Int = 0
    )

    private fun loadState(): PersistentState {
        return try {
            if (stateFile.exists()) {
                gson.fromJson(stateFile.readText(), PersistentState::class.java) ?: PersistentState()
            } else {
                PersistentState()
            }
        } catch (e: Exception) {
            logger.error("Failed to load stats state", e)
            PersistentState()
        }
    }

    fun saveState() {
        try {
            stateFile.parentFile.mkdirs()
            stateFile.writeText(gson.toJson(state))
        } catch (e: Exception) {
            logger.error("Failed to save stats state", e)
        }
    }

    /**
     * 记录 Cline 编辑事件，返回 true 表示是新事件（未重复）
     */
    fun recordClineEdit(filePath: String, editTimestamp: Long): Boolean {
        val key = "$filePath:$editTimestamp"
        if (state.processedEventKeys.contains(key)) return false

        state.processedEventKeys.add(key)
        state.clineEditedFiles[filePath] = editTimestamp

        val today = todayDate()
        state.dailyStats.getOrPut(today) { StoredDailyStats() }.filesModified++
        saveState()
        return true
    }

    fun wasClineEdited(absoluteFilePath: String): Boolean {
        return state.clineEditedFiles.containsKey(absoluteFilePath)
    }

    fun consumeClineEdit(absoluteFilePath: String) {
        state.clineEditedFiles.remove(absoluteFilePath)
        saveState()
    }

    fun addCommitStats(date: String, totalLines: Int, aiLines: Int) {
        val stats = state.dailyStats.getOrPut(date) { StoredDailyStats() }
        stats.totalCommitLines += totalLines
        stats.aiCommitLines += aiLines
        saveState()
    }

    fun getTodayStats(): DailyStats {
        val today = todayDate()
        return toDailyStats(today, state.dailyStats.getOrDefault(today, StoredDailyStats()))
    }

    fun getAllStats(): List<DailyStats> {
        return state.dailyStats.entries
            .sortedBy { it.key }
            .map { (date, stored) -> toDailyStats(date, stored) }
    }

    fun clearStats() {
        state = PersistentState()
        saveState()
    }

    private fun toDailyStats(date: String, stored: StoredDailyStats) = DailyStats(
        date = date,
        totalAddedLines = stored.totalAddedLines,
        totalDeletedLines = stored.totalDeletedLines,
        filesModified = stored.filesModified,
        tasksCompleted = stored.tasksCompleted,
        totalCommitLines = stored.totalCommitLines,
        aiCommitLines = stored.aiCommitLines
    )

    private fun todayDate(): String = SimpleDateFormat("yyyy-MM-dd").format(Date())

    companion object {
        fun getInstance(): StatsStateComponent =
            ApplicationManager.getApplication().getService(StatsStateComponent::class.java)
    }
}
