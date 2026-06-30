package com.github.bulatovicbalsa.intellijtml.lsp

import com.github.bulatovicbalsa.intellijtml.settings.LspVersionManager
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.icons.AllIcons
import com.intellij.openapi.application.PathManager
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
        return GeneralCommandLine(findServer()).apply {
            addParameter("--stdio")
        }
    }

    private fun findServer(): String {
        // Prefer user-managed version (downloaded via update checker)
        val managed = LspVersionManager.activeBinaryPath()
        if (managed != null) return managed.toString()

        // Fallback to bundled binary shipped with the plugin
        val execName = if (System.getProperty("os.name").startsWith("Windows")) "tml_lsp.exe" else "tml_lsp"
        return "${PathManager.getPluginsPath()}/intellij-tml/lsp/$execName"
    }
}
