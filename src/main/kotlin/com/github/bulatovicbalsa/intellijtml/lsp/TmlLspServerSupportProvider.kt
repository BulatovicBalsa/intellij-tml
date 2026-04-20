package com.github.bulatovicbalsa.intellijtml.lsp

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.icons.AllIcons
import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.extensions.PluginId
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
        return GeneralCommandLine(findBundledServer()).apply {
            addParameter("--stdio")
            withWorkDirectory(project.basePath)
        }
    }

    private fun findBundledServer(): String {
        val plugin = PluginManagerCore.getPlugin(PluginId.getId("com.github.bulatovicbalsa.intellijtml"))
        val pluginPath = plugin?.pluginPath ?: error("Plugin not found")
        // Support both Windows and Unix executables
        val execName = if (System.getProperty("os.name").startsWith("Windows")) "tml_lsp.exe" else "tml_lsp"
        return pluginPath.resolve("lsp/$execName").toString()
    }
}