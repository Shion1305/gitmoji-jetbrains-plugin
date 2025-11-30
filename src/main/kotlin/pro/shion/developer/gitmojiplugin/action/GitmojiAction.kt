package pro.shion.developer.gitmojiplugin.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.vcs.VcsDataKeys
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import pro.shion.developer.gitmojiplugin.ui.GitmojiPopup

class GitmojiAction : AnAction(), DumbAware {
    private val logger = Logger.getInstance(GitmojiAction::class.java)

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        logger.info("=== GITMOJI ACTION TRIGGERED ===")
        logger.info("Project: ${project.name}")

        // Get the commit message control from VCS
        val commitMessageControl = e.getData(VcsDataKeys.COMMIT_MESSAGE_CONTROL)
        logger.info("VcsDataKeys.COMMIT_MESSAGE_CONTROL: $commitMessageControl")
        logger.info("Type: ${commitMessageControl?.javaClass?.name}")

        // Log available methods
        commitMessageControl?.javaClass?.methods?.forEach {
            logger.info("Method: ${it.name}")
        }

        // Get the source component for popup positioning
        val component = e.inputEvent?.component

        val gitmojiService = project.service<GitmojiService>()

        GitmojiPopup(project, commitMessageControl, component, gitmojiService).show()
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null
    }
}
