package com.github.bulatovicbalsa.intellijtml.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.diagnostic.Logger
import java.nio.file.Files
import java.nio.file.Path

private val LOG = Logger.getInstance(LspVersionManager::class.java)

/**
 * Manages installed LSP server versions.
 *
 * Versions are stored under:
 *   <IDE plugins dir>/intellij-tml/lsp/versions/<version>/tml_lsp[.exe]
 *
 * The active version binary is the one pointed to by TmlLspState.activeVersion.
 */
object LspVersionManager {

    private fun versionsRoot(): Path =
        Path.of(PathManager.getPluginsPath(), "intellij-tml", "lsp", "versions")

    fun versionDir(version: String): Path = versionsRoot().resolve(version)

    fun binaryPath(version: String): Path {
        val execName = if (isWindows()) "tml_lsp.exe" else "tml_lsp"
        return versionDir(version).resolve(execName)
    }

    fun activeBinaryPath(): Path? {
        val active = TmlLspState.getInstance().activeVersion
        if (active.isBlank()) return null
        val path = binaryPath(active)
        return if (Files.exists(path)) path else null
    }

    fun installVersion(version: String, sourcePath: Path) {
        val dir = versionDir(version)
        Files.createDirectories(dir)
        val dest = binaryPath(version)
        Files.copy(sourcePath, dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
        if (!isWindows()) dest.toFile().setExecutable(true)

        ApplicationManager.getApplication().invokeAndWait {
            val state = TmlLspState.getInstance()
            state.addVersion(version)
            LOG.info("TML LSP: installed version $version")
        }
    }

    fun removeVersion(version: String) {
        val dir = versionDir(version)
        if (Files.exists(dir)) {
            dir.toFile().deleteRecursively()
        }
        ApplicationManager.getApplication().invokeAndWait {
            TmlLspState.getInstance().removeVersion(version)
            LOG.info("TML LSP: removed version $version")
        }
    }

    fun setActiveVersion(version: String) {
        ApplicationManager.getApplication().invokeAndWait {
            TmlLspState.getInstance().activeVersion = version
            LOG.info("TML LSP: active version set to $version")
        }
    }

    private fun isWindows() = System.getProperty("os.name").startsWith("Windows")
}
