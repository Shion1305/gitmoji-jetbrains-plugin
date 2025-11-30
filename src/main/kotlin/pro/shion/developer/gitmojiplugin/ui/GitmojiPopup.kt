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
                logger.info("Got editor, inserting at beginning of message")
                val document = editor.document
                val caretModel = editor.caretModel
                val currentText = document.text

                com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                    // Check if message starts with an emoji
                    val emojiAtStart = findEmojiAtStart(currentText)

                    if (emojiAtStart != null) {
                        // Replace existing emoji
                        logger.info("Found existing emoji at start: $emojiAtStart, replacing")
                        val emojiLength = emojiAtStart.length
                        // Also remove trailing space if present
                        val lengthToRemove = if (currentText.length > emojiLength && currentText[emojiLength] == ' ') {
                            emojiLength + 1
                        } else {
                            emojiLength
                        }

                        document.replaceString(0, lengthToRemove, textToInsert)
                        caretModel.moveToOffset(textToInsert.length)
                    } else {
                        // Insert at beginning
                        logger.info("No existing emoji, inserting at beginning")
                        document.insertString(0, textToInsert)
                        caretModel.moveToOffset(textToInsert.length)
                    }
                }
                logger.info("Successfully inserted gitmoji at beginning")
            } else {
                logger.warn("Could not get editor, trying setText fallback")
                // Fallback: use setText method
                try {
                    val getTextMethod = commitMessageControl.javaClass.getMethod("getText")
                    val currentText = getTextMethod.invoke(commitMessageControl) as? String ?: ""

                    val emojiAtStart = findEmojiAtStart(currentText)
                    val newText = if (emojiAtStart != null) {
                        // Replace existing emoji
                        val afterEmoji = currentText.substring(emojiAtStart.length).trimStart()
                        textToInsert + afterEmoji
                    } else {
                        // Prepend to existing text
                        textToInsert + currentText
                    }

                    val setTextMethod = commitMessageControl.javaClass.getMethod("setText", String::class.java)
                    setTextMethod.invoke(commitMessageControl, newText)
                    logger.info("Used setText fallback successfully")
                } catch (e: Exception) {
                    logger.error("Failed to insert gitmoji using setText fallback", e)
                }
            }
        } else {
            logger.error("Commit message control is null, cannot insert gitmoji")
        }
    }

    /**
     * Finds emoji at the start of the text.
     * Returns the emoji string if found, null otherwise.
     */
    private fun findEmojiAtStart(text: String): String? {
        if (text.isEmpty()) return null

        // Check if first character is an emoji
        val firstCodePoint = text.codePointAt(0)
        if (isEmoji(firstCodePoint)) {
            val emojiLength = Character.charCount(firstCodePoint)
            return text.substring(0, emojiLength)
        }

        return null
    }

    /**
     * Checks if a code point is an emoji.
     * Covers most common emoji ranges.
     */
    private fun isEmoji(codePoint: Int): Boolean {
        return when {
            // Emoticons
            codePoint in 0x1F600..0x1F64F -> true
            // Miscellaneous Symbols and Pictographs
            codePoint in 0x1F300..0x1F5FF -> true
            // Transport and Map Symbols
            codePoint in 0x1F680..0x1F6FF -> true
            // Supplemental Symbols and Pictographs
            codePoint in 0x1F900..0x1F9FF -> true
            // Symbols and Pictographs Extended-A
            codePoint in 0x1FA70..0x1FAFF -> true
            // Other emoji ranges
            codePoint in 0x2600..0x26FF -> true   // Miscellaneous Symbols
            codePoint in 0x2700..0x27BF -> true   // Dingbats
            codePoint in 0xFE00..0xFE0F -> true   // Variation Selectors
            codePoint in 0x1F1E6..0x1F1FF -> true // Regional Indicator Symbols
            // Additional common emojis
            codePoint == 0x200D -> true           // Zero Width Joiner
            codePoint == 0x2764 -> true           // Heavy Black Heart
            codePoint == 0x2B50 -> true           // Star
            codePoint in 0x231A..0x231B -> true   // Watch, Hourglass
            else -> false
        }
    }
}
