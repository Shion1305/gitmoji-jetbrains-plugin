package pro.shion.developer.gitmojiplugin.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.components.service
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.vcs.ui.CommitMessage
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import pro.shion.developer.gitmojiplugin.ui.GitmojiPopup
import java.awt.Component

class GitmojiAction : AnAction(), DumbAware {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // Try to get editor from VCS commit context
        val editor = e.getData(CommonDataKeys.EDITOR)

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
