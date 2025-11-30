package pro.shion.developer.gitmojiplugin.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.PlatformDataKeys
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.vcs.VcsDataKeys
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import pro.shion.developer.gitmojiplugin.ui.GitmojiPopup
import java.awt.Component

class GitmojiAction : AnAction(), DumbAware {
    private val logger = Logger.getInstance(GitmojiAction::class.java)

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // Try to get editor from VCS commit context
        var editor: Editor? = e.getData(CommonDataKeys.EDITOR)
        logger.info("CommonDataKeys.EDITOR: $editor")

        // If editor is null, try to get it from the commit message control
        if (editor == null) {
            val commitControl = e.getData(VcsDataKeys.COMMIT_MESSAGE_CONTROL)
            logger.info("VcsDataKeys.COMMIT_MESSAGE_CONTROL: $commitControl")
            editor = commitControl as? Editor
        }

        // Try PlatformDataKeys as well
        if (editor == null) {
            editor = e.getData(PlatformDataKeys.EDITOR)
            logger.info("PlatformDataKeys.EDITOR: $editor")
        }

        logger.info("Final editor: $editor")

        // Get the source component for popup positioning
        val component = e.inputEvent?.component

        val gitmojiService = project.service<GitmojiService>()

        GitmojiPopup(project, editor, component, gitmojiService).show()
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null
    }
}
