package com.cline.monitor.git

import com.cline.monitor.analyzer.LineCounter
import com.cline.monitor.notification.ClineNotifier
import com.cline.monitor.storage.StatsStateComponent
import com.intellij.openapi.vcs.CheckinProjectPanel
import com.intellij.openapi.vcs.changes.CommitContext
import com.intellij.openapi.vcs.checkin.CheckinHandler
import com.intellij.openapi.vcs.checkin.CheckinHandlerFactory
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.revwalk.RevWalk
import org.slf4j.LoggerFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

class CommitCheckinHandlerFactory : CheckinHandlerFactory() {
    override fun createHandler(panel: CheckinProjectPanel, commitContext: CommitContext): CheckinHandler {
        return CommitCheckinHandler(panel)
    }
}

class CommitCheckinHandler(private val panel: CheckinProjectPanel) : CheckinHandler() {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun checkinSuccessful() {
        val project = panel.project
        val basePath = project.basePath ?: return

        try {
            val git = Git.open(File(basePath))
            val repo = git.repository
            val repoWorkTree = repo.workTree.absolutePath

            val revWalk = RevWalk(repo)
            val headId = repo.resolve("HEAD") ?: return
            val headCommit = revWalk.parseCommit(headId)
            val parentCommit = if (headCommit.parentCount > 0) {
                revWalk.parseCommit(headCommit.getParent(0))
            } else null

            val lineCounter = LineCounter()
            val stateComponent = StatsStateComponent.getInstance()
            var totalLines = 0
            var aiLines = 0

            for (virtualFile in panel.virtualFiles) {
                val absolutePath = virtualFile.path
                val relPath = absolutePath.removePrefix(repoWorkTree).trimStart('/', '\\')
                val result = lineCounter.calculateLinesAddedInCommit(repo, headCommit, parentCommit, relPath)
                totalLines += result.added

                if (stateComponent.wasClineEdited(absolutePath)) {
                    aiLines += result.added
                    stateComponent.consumeClineEdit(absolutePath)
                }
            }

            if (totalLines > 0) {
                val today = SimpleDateFormat("yyyy-MM-dd").format(Date())
                stateComponent.addCommitStats(today, totalLines, aiLines)
                ClineNotifier(project).showCommitRatioNotification(totalLines, aiLines)
            }

            revWalk.close()
            repo.close()

        } catch (e: Exception) {
            logger.error("Failed to calculate commit AI ratio", e)
        }
    }
}
