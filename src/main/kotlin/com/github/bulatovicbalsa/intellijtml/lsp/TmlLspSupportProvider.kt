package com.github.bulatovicbalsa.intellijtml.lsp

import com.github.bulatovicbalsa.intellijtml.settings.LspVersionManager
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.icons.AllIcons
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspServer
import com.intellij.platform.lsp.api.LspServerSupportProvider
import com.intellij.platform.lsp.api.LspServerSupportProvider.LspServerStarter
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor
import com.intellij.platform.lsp.api.lsWidget.LspServerWidgetItem

class TmlLspServerSupportProvider : LspServerSupportProvider {
    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        serverStarter: LspServerStarter
    ) {
        if (file.extension == "tml") {
            serverStarter.ensureServerStarted(TmlLspServerDescriptor(project))
        }
    }

    override fun createLspServerWidgetItem(lspServer: LspServer, currentFile: VirtualFile?) =
        LspServerWidgetItem(lspServer, currentFile, AllIcons.Actions.Lightning)
}

class TmlLspServerDescriptor(project: Project) : ProjectWideLspServerDescriptor(project, "TML") {

    override fun isSupportedFile(file: VirtualFile) = file.extension == "tml"

    override fun createCommandLine(): GeneralCommandLine {
        // discoverBundledVersions() runs on startup (TmlLspUpdateChecker), so by the
        // time a file is opened, activeVersion should already point at a valid binary.
        LspVersionManager.discoverBundledVersions()
        val binary = LspVersionManager.activeBinaryPath()
            ?: error("TML LSP binary not found. Reinstall the plugin or check Settings → Tools → TML Language Server.")

        return GeneralCommandLine(binary.toString()).apply {
            addParameter("--stdio")
        }
    }
}
