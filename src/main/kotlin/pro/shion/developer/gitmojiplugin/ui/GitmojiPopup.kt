package pro.shion.developer.gitmojiplugin.ui

import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.PopupStep
import com.intellij.openapi.ui.popup.util.BaseListPopupStep
import com.intellij.ui.awt.RelativePoint
import pro.shion.developer.gitmojiplugin.model.Gitmoji
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import java.awt.Component
import java.awt.Point
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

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
                return "${value.emoji}  ${value.code} - ${value.description}"
            }

            override fun onChosen(selectedValue: Gitmoji?, finalChoice: Boolean): PopupStep<*>? {
                if (selectedValue != null && finalChoice) {
                    insertGitmoji(selectedValue)
                }
                return FINAL_CHOICE
            }

            override fun isSpeedSearchEnabled(): Boolean = true
        }

        val popup = JBPopupFactory.getInstance().createListPopup(step)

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
        val logger = Logger.getInstance(GitmojiPopup::class.java)
        val textToInsert = "${gitmoji.emoji} "

        if (editor != null) {
            logger.info("Editor found, inserting gitmoji: $textToInsert")
            val document = editor.document
            val caretModel = editor.caretModel
            val offset = caretModel.offset

            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                document.insertString(offset, textToInsert)
                caretModel.moveToOffset(offset + textToInsert.length)
            }
        } else {
            logger.warn("Editor is null, copying gitmoji to clipboard: $textToInsert")
            // Fallback: copy to clipboard
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard
            clipboard.setContents(StringSelection(textToInsert), null)

            Messages.showInfoMessage(
                project,
                "Gitmoji ${gitmoji.emoji} copied to clipboard. Please paste it manually.",
                "Gitmoji Copied"
            )
        }
    }
}
