package com.github.bulatovicbalsa.intellijtml.lsp

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.fileEditor.FileEditorManager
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
        if (file.extension != "tml") return

        val isOpenInEditor = FileEditorManager.getInstance(project).isFileOpen(file)

        if (isOpenInEditor) {
            serverStarter.ensureServerStarted(TmlLspServerDescriptor(project))
        }
    }

    override fun createLspServerWidgetItem(
        lspServer: LspServer,
        currentFile: VirtualFile?
    ) = LspServerWidgetItem(
        lspServer,
        currentFile,
    )
}

class TmlLspServerDescriptor(project: Project)
    : ProjectWideLspServerDescriptor(project, "TML") {

    override fun isSupportedFile(file: VirtualFile) = file.extension == "tml"

    override fun createCommandLine(): GeneralCommandLine {
        val serverPath = findBundledServer()

        return GeneralCommandLine(serverPath).apply {
            addParameter("--stdio")
            withWorkDirectory(project.basePath)
        }
    }

    private fun findBundledServer(): String {
        // Search for the bundled LSP server executable in the plugin's resources
        val plugin = com.intellij.ide.plugins.PluginManagerCore
            .getPlugin(com.intellij.openapi.extensions.PluginId.getId("com.github.bulatovicbalsa.intellijtml"))
        val pluginPath = plugin?.pluginPath ?: error("Plugin not found")
        return pluginPath.resolve("lsp/tml_lsp.exe").toString()
    }
}