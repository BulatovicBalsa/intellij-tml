package com.github.bulatovicbalsa.intellijtml.lsp

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.extensions.PluginId
import com.intellij.openapi.project.Project
import com.redhat.devtools.lsp4ij.LanguageServerFactory
import com.redhat.devtools.lsp4ij.client.LanguageClientImpl
import com.redhat.devtools.lsp4ij.server.StreamConnectionProvider
import com.redhat.devtools.lsp4ij.server.ProcessStreamConnectionProvider

class TmlLanguageServerFactory : LanguageServerFactory {

    override fun createConnectionProvider(project: Project): StreamConnectionProvider {
        val execName = if (System.getProperty("os.name").startsWith("Windows")) "tml_lsp.exe" else "tml_lsp"
        val plugin = PluginManagerCore.getPlugin(PluginId.getId("com.github.bulatovicbalsa.intellijtml"))
        val pluginPath = plugin?.pluginPath ?: error("Plugin not found")
        val serverPath = pluginPath.resolve("lsp/$execName").toString()

        return object : ProcessStreamConnectionProvider(
            listOf(serverPath, "--stdio"),
            project.basePath ?: System.getProperty("user.home")
        ) {}
    }

    override fun createLanguageClient(project: Project): LanguageClientImpl {
        return LanguageClientImpl(project)
    }
}