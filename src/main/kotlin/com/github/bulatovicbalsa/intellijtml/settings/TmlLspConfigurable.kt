package com.github.bulatovicbalsa.intellijtml.settings

import com.github.bulatovicbalsa.intellijtml.lsp.TmlLspServerSupportProvider
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.ProjectManager
import com.intellij.platform.lsp.api.LspServerManager
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.*

/**
 * Settings panel shown under Settings → Tools → TML Language Server.
 *
 * Displays installed versions, lets the user switch the active version,
 * and remove old versions.
 */
class TmlLspConfigurable : Configurable {

    private lateinit var panel: JPanel
    private lateinit var versionList: JBList<String>
    private lateinit var listModel: DefaultListModel<String>
    private lateinit var activeLabel: JLabel
    private lateinit var setActiveButton: JButton
    private lateinit var removeButton: JButton

    private var pendingActive: String = ""

    override fun getDisplayName() = "TML Language Server"

    override fun createComponent(): JPanel {
        panel = JPanel(BorderLayout(8, 8))

        // ── Header ──
        val state = TmlLspState.getInstance()
        pendingActive = state.activeVersion

        activeLabel = JLabel("Active version: ${pendingActive.ifBlank { "none" }}")
        panel.add(activeLabel, BorderLayout.NORTH)

        // ── Version list ──
        listModel = DefaultListModel<String>().apply {
            state.installedVersions.sorted().reversed().forEach { addElement(it) }
        }
        versionList = JBList(listModel).apply {
            selectionMode = ListSelectionModel.SINGLE_SELECTION
            cellRenderer = VersionCellRenderer(pendingActive)
        }
        panel.add(JBScrollPane(versionList), BorderLayout.CENTER)

        // ── Buttons ──
        setActiveButton = JButton("Set Active").apply {
            addActionListener {
                val selected = versionList.selectedValue ?: return@addActionListener
                pendingActive = selected
                activeLabel.text = "Active version: $pendingActive"
                (versionList.cellRenderer as? VersionCellRenderer)?.active = pendingActive
                versionList.repaint()
            }
        }

        removeButton = JButton("Remove").apply {
            addActionListener {
                val selected = versionList.selectedValue ?: return@addActionListener
                if (selected == pendingActive) {
                    JOptionPane.showMessageDialog(
                        panel,
                        "Cannot remove the active version.",
                        "TML LSP",
                        JOptionPane.WARNING_MESSAGE
                    )
                    return@addActionListener
                }
                listModel.removeElement(selected)
                LspVersionManager.removeVersion(selected)
            }
        }

        val buttons = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(setActiveButton)
            add(removeButton)
        }
        panel.add(buttons, BorderLayout.SOUTH)

        return panel
    }

    override fun isModified(): Boolean =
        pendingActive != TmlLspState.getInstance().activeVersion

    override fun apply() {
        if (pendingActive == TmlLspState.getInstance().activeVersion) return
        LspVersionManager.setActiveVersion(pendingActive)

        // Restart LSP server so it picks up the new binary
        ProjectManager.getInstance().openProjects.forEach { project ->
            LspServerManager.getInstance(project)
                .stopAndRestartIfNeeded(TmlLspServerSupportProvider::class.java)
        }
    }

    override fun reset() {
        val state = TmlLspState.getInstance()
        pendingActive = state.activeVersion
        activeLabel.text = "Active version: ${pendingActive.ifBlank { "none" }}"

        listModel.clear()
        state.installedVersions.sorted().reversed().forEach { listModel.addElement(it) }

        (versionList.cellRenderer as? VersionCellRenderer)?.active = pendingActive
        versionList.repaint()
    }

    // ── Cell renderer — marks active version with "(active)" ──
    private class VersionCellRenderer(var active: String) : DefaultListCellRenderer() {
        override fun getListCellRendererComponent(
            list: JList<*>, value: Any?, index: Int,
            isSelected: Boolean, cellHasFocus: Boolean
        ): java.awt.Component {
            val label = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
            val version = value as? String ?: return label
            text = if (version == active) "$version  (active)" else version
            return label
        }
    }
}
