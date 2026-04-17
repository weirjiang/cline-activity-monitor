package com.cline.monitor.parser.models

import com.google.gson.annotations.SerializedName

/**
 * Cline 任务元数据
 * 对应 ~/.cline/data/tasks/{task_id}/task_metadata.json
 */
data class TaskMetadata(
    @SerializedName("files_in_context")
    val filesInContext: List<FileContext> = emptyList(),
    
    @SerializedName("model_usage")
    val modelUsage: List<ModelUsage> = emptyList()
)

/**
 * 文件上下文信息
 */
data class FileContext(
    @SerializedName("path")
    val path: String,
    
    @SerializedName("record_state")
    val recordState: String,
    
    @SerializedName("record_source")
    val recordSource: String,
    
    @SerializedName("cline_read_date")
    val clineReadDate: Long?,
    
    @SerializedName("cline_edit_date")
    val clineEditDate: Long?,
    
    @SerializedName("user_edit_date")
    val userEditDate: Long?
) {
    /**
     * 检查文件是否被 Cline 编辑过
     */
    fun isEditedByCline(): Boolean = clineEditDate != null && clineEditDate > 0
}

/**
 * 模型使用信息
 */
data class ModelUsage(
    @SerializedName("ts")
    val timestamp: Long,
    
    @SerializedName("model_id")
    val modelId: String,
    
    @SerializedName("model_provider_id")
    val modelProviderId: String,
    
    @SerializedName("mode")
    val mode: String
)

/**
 * 代码写入事件
 */
data class CodeWriteEvent(
    val filePath: String,
    val timestamp: Long,
    val addedLines: Int,
    val deletedLines: Int,
    val taskId: String
)

/**
 * 每日统计
 */
data class DailyStats(
    val date: String,
    var totalAddedLines: Int = 0,
    var totalDeletedLines: Int = 0,
    var filesModified: Int = 0,
    var tasksCompleted: Int = 0,
    var totalCommitLines: Int = 0,
    var aiCommitLines: Int = 0
) {
    val aiRatio: Double get() = if (totalCommitLines > 0) aiCommitLines.toDouble() / totalCommitLines else 0.0
    val aiRatioPercent: String get() = "%.1f%%".format(aiRatio * 100)
}

/**
 * 文件修改统计
 */
data class FileStats(
    val filePath: String,
    var addedLines: Int = 0,
    var deletedLines: Int = 0,
    var modifiedCount: Int = 0
)
