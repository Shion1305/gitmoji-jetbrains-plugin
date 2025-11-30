package pro.shion.developer.gitmojiplugin.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.components.service
import com.intellij.openapi.project.DumbAware
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import pro.shion.developer.gitmojiplugin.ui.GitmojiPopup

class GitmojiAction : AnAction(), DumbAware {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR)
        val gitmojiService = project.service<GitmojiService>()

        GitmojiPopup(project, editor, gitmojiService).show()
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null
    }
}
