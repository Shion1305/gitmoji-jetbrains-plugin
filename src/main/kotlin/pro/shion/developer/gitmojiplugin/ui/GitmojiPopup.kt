package pro.shion.developer.gitmojiplugin.ui

import com.intellij.openapi.diagnostic.Logger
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
    private val commitMessageControl: Any?,
    private val sourceComponent: Component?,
    private val gitmojiService: GitmojiService
) {
    fun show() {
        val gitmojis = gitmojiService.getAllGitmojis()
        val logger = Logger.getInstance(GitmojiPopup::class.java)

        val step = object : BaseListPopupStep<Gitmoji>("Select Gitmoji", gitmojis) {
            override fun getTextFor(value: Gitmoji): String {
                return "${value.emoji}  ${value.code} - ${value.description}"
            }

            override fun onChosen(selectedValue: Gitmoji?, finalChoice: Boolean): PopupStep<*>? {
                return doFinalStep {
                    selectedValue?.let { insertGitmoji(it) }
                }
            }

            override fun isSpeedSearchEnabled(): Boolean = true
        }

        val popup = JBPopupFactory.getInstance().createListPopup(step)

        when {
            commitMessageControl != null -> {
                // Try to get editor from commit message control using reflection
                val editor = getEditorFromControl(commitMessageControl)
                if (editor != null) {
                    logger.info("Using editor from CommitMessageControl: $editor")
                    val point = RelativePoint(editor.component, Point(0, 0))
                    popup.show(point)
                } else {
                    logger.warn("Could not get editor from CommitMessageControl")
                    popup.showCenteredInCurrentWindow(project)
                }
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

    private fun getEditorFromControl(control: Any): Editor? {
        return try {
            // Try to get editorField property
            val editorFieldMethod = control.javaClass.getMethod("getEditorField")
            val editorField = editorFieldMethod.invoke(control)

            // Get editor from editorField
            val getEditorMethod = editorField?.javaClass?.getMethod("getEditor")
            getEditorMethod?.invoke(editorField) as? Editor
        } catch (e: Exception) {
            Logger.getInstance(GitmojiPopup::class.java).warn("Failed to get editor from control", e)
            null
        }
    }

    private fun insertGitmoji(gitmoji: Gitmoji) {
        val logger = Logger.getInstance(GitmojiPopup::class.java)
        val textToInsert = "${gitmoji.emoji} "

        if (commitMessageControl != null) {
            logger.info("Commit message control found, inserting gitmoji: $textToInsert")

            val editor = getEditorFromControl(commitMessageControl)
            if (editor != null) {
                logger.info("Got editor, inserting at cursor position")
                val document = editor.document
                val caretModel = editor.caretModel
                val offset = caretModel.offset

                com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                    document.insertString(offset, textToInsert)
                    caretModel.moveToOffset(offset + textToInsert.length)
                }
                logger.info("Successfully inserted gitmoji at offset $offset")
            } else {
                logger.warn("Could not get editor, trying setText fallback")
                // Fallback: use setText method to prepend
                try {
                    val getTextMethod = commitMessageControl.javaClass.getMethod("getText")
                    val currentText = getTextMethod.invoke(commitMessageControl) as? String ?: ""

                    val setTextMethod = commitMessageControl.javaClass.getMethod("setText", String::class.java)
                    setTextMethod.invoke(commitMessageControl, textToInsert + currentText)
                    logger.info("Used setText fallback successfully")
                } catch (e: Exception) {
                    logger.error("Failed to insert gitmoji using setText fallback", e)
                }
            }
        } else {
            logger.error("Commit message control is null, cannot insert gitmoji")
        }
    }
}
