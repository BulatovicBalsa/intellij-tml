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
 * The plugin ships at least one version bundled directly in this folder
 * (copied there at build time via prepareSandbox/buildPlugin). On startup,
 * the versions/ folder is scanned and any version not yet known to
 * TmlLspState is registered automatically.
 */
object LspVersionManager {

    private fun versionsRoot(): Path =
        Path.of(PathManager.getPluginsPath(), "intellij-tml", "lsp", "versions")

    fun versionDir(version: String): Path = versionsRoot().resolve(version)

    fun binaryPath(version: String): Path {
        val execName = if (isWindows()) "tml_lsp.exe" else "tml_lsp"
        return versionDir(version).resolve(execName)
    }

    /**
     * Scans versions/ on disk and registers any version folders not yet known
     * to TmlLspState. If no active version is set, picks the bundled one
     * (the oldest/first found, since updates are added later via the updater).
     */
    fun discoverBundledVersions() {
        val root = versionsRoot()
        if (!Files.isDirectory(root)) return

        val found = Files.list(root).use { stream ->
            stream.filter { Files.isDirectory(it) }
                .map { it.fileName.toString() }
                .filter { Files.exists(binaryPath(it)) }
                .sorted()
                .toList()
        }

        if (found.isEmpty()) return

        ApplicationManager.getApplication().invokeAndWait {
            val state = TmlLspState.getInstance()
            found.forEach { state.addVersion(it) }

            if (state.activeVersion.isBlank() || !state.isInstalled(state.activeVersion)) {
                // Pick the bundled version — the oldest one on disk, since
                // newer ones only appear after being downloaded via the updater.
                state.activeVersion = found.first()
                LOG.info("TML LSP: bundled version detected, active set to ${found.first()}")
            }
        }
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
