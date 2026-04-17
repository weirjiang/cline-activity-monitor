package com.cline.monitor.parser

import com.cline.monitor.parser.models.FileContext
import com.cline.monitor.parser.models.TaskMetadata
import com.google.gson.Gson
import org.slf4j.LoggerFactory
import java.io.File
import java.io.FileReader

/**
 * Cline 任务元数据解析器
 * 负责解析 ~/.cline/data/tasks/{task_id}/task_metadata.json
 */
class TaskMetadataParser {
    
    private val logger = LoggerFactory.getLogger(TaskMetadataParser::class.java)
    private val gson = Gson()
    
    /**
     * 解析任务元数据文件
     */
    fun parse(taskDir: File): TaskMetadata? {
        val metadataFile = File(taskDir, "task_metadata.json")
        
        if (!metadataFile.exists()) {
            logger.debug("Task metadata file not found: {}", metadataFile.absolutePath)
            return null
        }
        
        return try {
            FileReader(metadataFile).use { reader ->
                gson.fromJson(reader, TaskMetadata::class.java)
            }
        } catch (e: Exception) {
            logger.error("Failed to parse task metadata: {}", metadataFile.absolutePath, e)
            null
        }
    }
    
    /**
     * 获取所有被 Cline 编辑过的文件
     */
    fun getEditedFiles(metadata: TaskMetadata): List<FileContext> {
        return metadata.filesInContext.filter { it.isEditedByCline() }
    }
    
    /**
     * 扫描所有任务目录
     */
    fun scanAllTasks(clineDataDir: File): List<TaskMetadata> {
        val tasksDir = File(clineDataDir, "tasks")
        
        if (!tasksDir.exists() || !tasksDir.isDirectory) {
            logger.warn("Tasks directory not found: {}", tasksDir.absolutePath)
            return emptyList()
        }
        
        return tasksDir.listFiles()
            ?.filter { it.isDirectory }
            ?.mapNotNull { parse(it) }
            ?: emptyList()
    }
    
    /**
     * 解析单个任务目录
     */
    fun parseTask(taskId: String, clineDataDir: File): TaskMetadata? {
        val taskDir = File(File(clineDataDir, "tasks"), taskId)
        return parse(taskDir)
    }
}
