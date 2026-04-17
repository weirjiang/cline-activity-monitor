package com.cline.monitor

import com.cline.monitor.notification.ClineNotifier
import com.cline.monitor.parser.TaskMetadataParser
import com.cline.monitor.parser.models.FileContext
import com.cline.monitor.storage.StatsStateComponent
import com.intellij.openapi.components.BaseComponent
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.project.ProjectManagerListener
import org.slf4j.LoggerFactory
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Suppress("DEPRECATION")
class ClineActivityMonitorPlugin : BaseComponent {

    private val logger = LoggerFactory.getLogger(javaClass)

    private val clineDataDir: File by lazy {
        File(System.getProperty("user.home"), ".cline/data")
    }

    private val parser = TaskMetadataParser()
    private val notifiers = mutableMapOf<String, ClineNotifier>()
    private val executor = Executors.newSingleThreadScheduledExecutor()
    private var lastCheckTime = System.currentTimeMillis()

    override fun initComponent() {
        logger.info("Cline Activity Monitor initialized")
        startPeriodicCheck()

        ProjectManager.getInstance().addProjectManagerListener(object : ProjectManagerListener {
            override fun projectOpened(project: Project) = onProjectOpened(project)
            override fun projectClosed(project: Project) = onProjectClosed(project)
        })

        ProjectManager.getInstance().openProjects.forEach { onProjectOpened(it) }
    }

    override fun disposeComponent() {
        logger.info("Cline Activity Monitor disposed")
        executor.shutdown()
        notifiers.clear()
    }

    private fun startPeriodicCheck() {
        executor.scheduleAtFixedRate({ checkClineActivity() }, 30, 30, TimeUnit.SECONDS)
    }

    private fun checkClineActivity() {
        try {
            val stateComponent = StatsStateComponent.getInstance()
            val allTasks = parser.scanAllTasks(clineDataDir)

            for (metadata in allTasks) {
                for (fileContext in parser.getEditedFiles(metadata)) {
                    val editTime = fileContext.clineEditDate ?: continue

                    // recordClineEdit handles dedup via processedEventKeys
                    val isNew = stateComponent.recordClineEdit(fileContext.path, editTime)
                    if (isNew && editTime > lastCheckTime) {
                        notifyWrite(fileContext, estimateFileLines(fileContext.path))
                    }
                }
            }

            lastCheckTime = System.currentTimeMillis()
        } catch (e: Exception) {
            logger.error("Failed to check activity", e)
        }
    }

    private fun estimateFileLines(filePath: String): Int {
        return try {
            File(filePath).readLines().count { it.isNotBlank() }
        } catch (e: Exception) {
            0
        }
    }

    private fun notifyWrite(fileContext: FileContext, lines: Int) {
        ProjectManager.getInstance().openProjects.forEach { project ->
            getNotifier(project).showWriteNotification(fileContext, lines, 0)
        }
    }

    private fun getNotifier(project: Project): ClineNotifier {
        return notifiers.getOrPut(project.locationHash) { ClineNotifier(project) }
    }

    private fun onProjectOpened(project: Project) {
        logger.info("Project opened: {}", project.name)
        getNotifier(project).showWarningNotification("Cline Activity Monitor 已启用")
    }

    private fun onProjectClosed(project: Project) {
        logger.info("Project closed: {}", project.name)
        notifiers.remove(project.locationHash)
    }

    fun clearStats() {
        StatsStateComponent.getInstance().clearStats()
        notifiers.values.forEach { it.clearLocalCache() }
    }

    companion object {
        @Suppress("DEPRECATION")
        fun getInstance(): ClineActivityMonitorPlugin? {
            return try {
                com.intellij.openapi.application.ApplicationManager.getApplication()
                    .getComponent(ClineActivityMonitorPlugin::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }
}
