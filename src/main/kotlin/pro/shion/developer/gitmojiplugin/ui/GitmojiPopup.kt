package pro.shion.developer.gitmojiplugin.ui

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.PopupStep
import com.intellij.openapi.ui.popup.util.BaseListPopupStep
import com.intellij.ui.awt.RelativePoint
import pro.shion.developer.gitmojiplugin.model.Gitmoji
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import java.awt.Component
import java.awt.Point

class GitmojiPopup(
    private val project: Project,
    private val editor: Editor?,
    private val sourceComponent: Component?,
    private val gitmojiService: GitmojiService
) {
    fun show() {
        val gitmojis = gitmojiService.getAllGitmojis()

        val step = object : BaseListPopupStep<Gitmoji>("Select Gitmoji", gitmojis) {
            override fun getTextFor(value: Gitmoji): String {
                return "${value.emoji} ${value.code} - ${value.description}"
            }

            override fun onChosen(selectedValue: Gitmoji?, finalChoice: Boolean): PopupStep<*>? {
                if (selectedValue != null && finalChoice) {
                    insertGitmoji(selectedValue)
                }
                return FINAL_CHOICE
            }

            override fun isSpeedSearchEnabled(): Boolean = true
        }

        val popup = JBPopupFactory.getInstance()
            .createListPopup(step)
            .apply {
                setMinimumSize(java.awt.Dimension(500, 300))
                setMaximumSize(java.awt.Dimension(600, 400))
            }

        when {
            editor != null -> {
                // Show popup above the editor component (commit message field)
                val point = RelativePoint(editor.component, Point(0, 0))
                popup.show(point)
            }
            sourceComponent != null -> {
                // Show popup relative to the button that was clicked
                popup.showUnderneathOf(sourceComponent)
            }
            else -> {
                // Fallback to center of window
                popup.showCenteredInCurrentWindow(project)
            }
        }
    }

    private fun insertGitmoji(gitmoji: Gitmoji) {
        editor?.let {
            val document = it.document
            val caretModel = it.caretModel
            val offset = caretModel.offset

            val textToInsert = "${gitmoji.emoji} "

            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                document.insertString(offset, textToInsert)
                caretModel.moveToOffset(offset + textToInsert.length)
            }
        }
    }
}
