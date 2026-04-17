package com.cline.monitor.analyzer

import org.eclipse.jgit.diff.DiffFormatter
import org.eclipse.jgit.lib.Repository
import org.eclipse.jgit.revwalk.RevCommit
import org.eclipse.jgit.revwalk.RevWalk
import org.eclipse.jgit.treewalk.CanonicalTreeParser
import org.eclipse.jgit.treewalk.filter.PathFilter
import org.slf4j.LoggerFactory
import java.io.ByteArrayOutputStream

class LineCounter {

    private val logger = LoggerFactory.getLogger(LineCounter::class.java)

    /**
     * 计算指定文件在某次提交中相对于其父提交的新增/删除行数
     */
    fun calculateLinesAddedInCommit(
        repository: Repository,
        commit: RevCommit,
        parentCommit: RevCommit?,
        relativeFilePath: String
    ): LineChangeResult {
        val outputStream = ByteArrayOutputStream()
        val formatter = DiffFormatter(outputStream)
        formatter.setRepository(repository)
        formatter.setPathFilter(PathFilter.create(relativeFilePath))

        return try {
            val parentTree = parentCommit?.let { prepareTreeParser(repository, it) }
            val commitTree = prepareTreeParser(repository, commit)

            val diffs = formatter.scan(parentTree, commitTree)
            if (diffs.isEmpty()) return LineChangeResult(0, 0)

            formatter.format(diffs[0])
            parseUnifiedDiff(outputStream.toString())
        } catch (e: Exception) {
            logger.error("Failed to calculate commit diff for {}", relativeFilePath, e)
            LineChangeResult(0, 0)
        } finally {
            formatter.close()
        }
    }

    /**
     * 计算某个时间点之后所有提交的累计行变更（用于历史统计）
     */
    fun calculateLinesAddedAfter(
        repository: Repository,
        filePath: String,
        afterTimestamp: Long
    ): LineChangeResult {
        return try {
            val afterTime = afterTimestamp / 1000
            val revWalk = RevWalk(repository)
            val commits = revWalk.use { walk ->
                walk.markStart(walk.parseCommit(repository.resolve("HEAD")))
                walk.filter { it.commitTime.toLong() >= afterTime }
                walk.toList()
            }

            if (commits.isEmpty()) return LineChangeResult(0, 0)

            var totalAdded = 0
            var totalDeleted = 0
            for (i in commits.indices) {
                val parent = if (i + 1 < commits.size) commits[i + 1] else null
                val result = calculateLinesAddedInCommit(repository, commits[i], parent, filePath)
                totalAdded += result.added
                totalDeleted += result.deleted
            }
            LineChangeResult(totalAdded, totalDeleted)
        } catch (e: Exception) {
            logger.error("Failed to calculate lines after timestamp for {}", filePath, e)
            LineChangeResult(0, 0)
        }
    }

    /**
     * 根据文件当前内容估算非空行数（无法使用 Git 时的 fallback）
     */
    fun estimateLinesFromContent(content: String): Int {
        return content.lines().count { it.isNotBlank() }
    }

    private fun parseUnifiedDiff(diffText: String): LineChangeResult {
        var added = 0
        var deleted = 0
        diffText.lines().forEach { line ->
            when {
                line.startsWith("+") && !line.startsWith("+++") -> added++
                line.startsWith("-") && !line.startsWith("---") -> deleted++
            }
        }
        return LineChangeResult(added, deleted)
    }

    private fun prepareTreeParser(repository: Repository, commit: RevCommit): CanonicalTreeParser {
        RevWalk(repository).use { revWalk ->
            val parsed = revWalk.parseCommit(commit)
            val treeParser = CanonicalTreeParser()
            treeParser.reset(repository.newObjectReader(), parsed.tree.id)
            return treeParser
        }
    }
}

data class LineChangeResult(
    val added: Int,
    val deleted: Int
) {
    val netChange: Int get() = added - deleted
}
