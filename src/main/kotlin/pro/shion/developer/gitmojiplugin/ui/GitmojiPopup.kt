package pro.shion.developer.gitmojiplugin.ui

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.awt.RelativePoint
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBLabel
import pro.shion.developer.gitmojiplugin.model.Gitmoji
import pro.shion.developer.gitmojiplugin.service.GitmojiService
import java.awt.Component
import java.awt.Dimension
import java.awt.Point
import javax.swing.DefaultListCellRenderer
import javax.swing.JList
import javax.swing.ListSelectionModel

class GitmojiPopup(
    private val project: Project,
    private val editor: Editor?,
    private val sourceComponent: Component?,
    private val gitmojiService: GitmojiService
) {
    fun show() {
        val gitmojis = gitmojiService.getAllGitmojis()

        // Create a JBList with custom renderer
        val list = JBList(gitmojis).apply {
            selectionMode = ListSelectionModel.SINGLE_SELECTION
            cellRenderer = GitmojiListCellRenderer()
        }

        val popup = JBPopupFactory.getInstance()
            .createListPopupBuilder(list)
            .setTitle("Select Gitmoji")
            .setMinSize(Dimension(500, 300))
            .setItemChosenCallback {
                val selectedGitmoji = list.selectedValue as? Gitmoji
                selectedGitmoji?.let { insertGitmoji(it) }
            }
            .createPopup()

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

private class GitmojiListCellRenderer : DefaultListCellRenderer() {
    override fun getListCellRendererComponent(
        list: JList<*>?,
        value: Any?,
        index: Int,
        isSelected: Boolean,
        cellHasFocus: Boolean
    ): Component {
        val component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)

        if (value is Gitmoji) {
            text = "${value.emoji}  ${value.code} - ${value.description}"
        }

        return component
    }
}
