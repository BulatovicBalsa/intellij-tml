package com.github.bulatovicbalsa.intellijtml.update

import com.github.bulatovicbalsa.intellijtml.lsp.TmlLspServerSupportProvider
import com.github.bulatovicbalsa.intellijtml.settings.LspVersionManager
import com.github.bulatovicbalsa.intellijtml.settings.TmlLspState
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.platform.lsp.api.LspServerManager
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path

private val LOG = Logger.getInstance(TmlLspUpdateChecker::class.java)

private const val GITHUB_API_URL =
    "https://api.github.com/repos/BulatovicBalsa/tml-lsp/releases/latest"
private const val NOTIFICATION_GROUP = "TML LSP Updates"

// ───────────────────────── Data classes ─────────────────────────

private data class GitHubRelease(
    @SerializedName("tag_name")
    val tagName: String,
    val assets: List<GitHubAsset>
)

private data class GitHubAsset(
    val name: String,
    @SerializedName("browser_download_url")
    val browserDownloadUrl: String
)

// ───────────────────────── Update checker (startup) ─────────────────────────

class TmlLspUpdateChecker : ProjectActivity {

    override suspend fun execute(project: Project) {
        LspVersionManager.discoverBundledVersions()
        ApplicationManager.getApplication().executeOnPooledThread {
            TmlLspUpdateService.checkForUpdates(project, silent = true)
        }
    }
}

// ───────────────────────── Shared update logic ─────────────────────────

object TmlLspUpdateService {

    /**
     * Checks GitHub for the latest TML LSP release.
     *
     * @param silent if true, shows nothing when already up to date (used on startup).
     *               If false, always shows a notification, including "up to date" (used
     *               when the user manually clicks "Check for Updates" in Settings).
     */
    fun checkForUpdates(project: Project, silent: Boolean) {
        try {
            val release = fetchLatestRelease()
            if (release == null) {
                if (!silent) showErrorNotification(project, "Could not reach GitHub to check for updates.")
                return
            }

            val latestVersion = release.tagName.trimStart('v')
            val currentVersion = TmlLspState.getInstance().activeVersion

            LOG.info("TML LSP; active: $currentVersion, latest: $latestVersion")

            if (latestVersion == currentVersion) {
                if (!silent) showUpToDateNotification(project, currentVersion)
                return
            }

            if (TmlLspState.getInstance().isInstalled(latestVersion)) {
                showSwitchNotification(project, latestVersion)
                return
            }

            val assetName = if (isWindows()) "tml_lsp.exe" else "tml_lsp"
            val asset = release.assets.find { it.name == assetName }
            if (asset == null) {
                LOG.warn("No matching asset found for $assetName in release ${release.tagName}")
                if (!silent) showErrorNotification(project, "No matching asset found for this platform.")
                return
            }

            showUpdateNotification(project, latestVersion, asset.browserDownloadUrl)
        } catch (e: Exception) {
            LOG.warn("Failed to check for TML LSP updates: ${e.message}")
            if (!silent) showErrorNotification(project, "Failed to check for updates: ${e.message}")
        }
    }

    private fun fetchLatestRelease(): GitHubRelease? {
        val connection = URI(GITHUB_API_URL).toURL().openConnection() as HttpURLConnection
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.connectTimeout = 5000
        connection.readTimeout = 5000

        if (connection.responseCode != 200) return null

        val json = connection.inputStream.bufferedReader().readText()
        return Gson().fromJson(json, GitHubRelease::class.java)
    }

    private fun showUpToDateNotification(project: Project, version: String) {
        ApplicationManager.getApplication().invokeLater {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification(
                    "TML LSP is up to date",
                    "You're using the latest version${if (version.isNotBlank()) " ($version)" else ""}.",
                    NotificationType.INFORMATION
                )
                .notify(project)
        }
    }

    private fun showErrorNotification(project: Project, message: String) {
        ApplicationManager.getApplication().invokeLater {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification("TML LSP", message, NotificationType.ERROR)
                .notify(project)
        }
    }

    private fun showUpdateNotification(project: Project, version: String, downloadUrl: String) {
        ApplicationManager.getApplication().invokeLater {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification(
                    "TML LSP update available",
                    "Version $version is available.",
                    NotificationType.INFORMATION
                )
                .addAction(object : AnAction("Download and Install") {
                    override fun actionPerformed(e: AnActionEvent) {
                        downloadAndInstall(project, version, downloadUrl, switchToActive = true)
                    }
                })
                .addAction(object : AnAction("Download Only") {
                    override fun actionPerformed(e: AnActionEvent) {
                        downloadAndInstall(project, version, downloadUrl, switchToActive = false)
                    }
                })
                .notify(project)
        }
    }

    private fun showSwitchNotification(project: Project, version: String) {
        ApplicationManager.getApplication().invokeLater {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification(
                    "TML LSP update ready",
                    "Version $version is installed but not active.",
                    NotificationType.INFORMATION
                )
                .addAction(object : AnAction("Switch to $version") {
                    override fun actionPerformed(e: AnActionEvent) {
                        LspVersionManager.setActiveVersion(version)
                        LspServerManager.getInstance(project)
                            .stopAndRestartIfNeeded(TmlLspServerSupportProvider::class.java)
                    }
                })
                .notify(project)
        }
    }

    private fun downloadAndInstall(
        project: Project,
        version: String,
        downloadUrl: String,
        switchToActive: Boolean
    ) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(
            project, "Downloading TML LSP $version", false
        ) {
            override fun run(indicator: ProgressIndicator) {
                try {
                    indicator.text = "Downloading TML LSP $version..."
                    indicator.isIndeterminate = true

                    val tempFile = Files.createTempFile("tml_lsp_update", null)
                    downloadFile(downloadUrl, tempFile, indicator)

                    indicator.text = "Installing TML LSP $version..."
                    LspVersionManager.installVersion(version, tempFile)
                    Files.deleteIfExists(tempFile)

                    if (switchToActive) {
                        LspVersionManager.setActiveVersion(version)
                        indicator.text = "Restarting TML LSP server..."
                        ApplicationManager.getApplication().invokeLater {
                            LspServerManager.getInstance(project)
                                .stopAndRestartIfNeeded(TmlLspServerSupportProvider::class.java)
                        }
                    }

                    ApplicationManager.getApplication().invokeLater {
                        val msg = if (switchToActive)
                            "Updated to version $version and restarted."
                        else
                            "Version $version installed. Switch in Settings → Tools → TML Language Server."

                        NotificationGroupManager.getInstance()
                            .getNotificationGroup(NOTIFICATION_GROUP)
                            .createNotification("TML LSP", msg, NotificationType.INFORMATION)
                            .notify(project)
                    }
                } catch (e: Exception) {
                    LOG.error("Failed to install TML LSP $version", e)
                    ApplicationManager.getApplication().invokeLater {
                        NotificationGroupManager.getInstance()
                            .getNotificationGroup(NOTIFICATION_GROUP)
                            .createNotification(
                                "TML LSP update failed",
                                "Could not install version $version: ${e.message}",
                                NotificationType.ERROR
                            )
                            .notify(project)
                    }
                }
            }
        })
    }

    private fun downloadFile(url: String, dest: Path, indicator: ProgressIndicator) {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 60000

        val total = connection.contentLengthLong
        indicator.isIndeterminate = total <= 0

        connection.inputStream.use { input ->
            FileOutputStream(dest.toFile()).use { output ->
                val buffer = ByteArray(8192)
                var downloaded = 0L
                var bytes: Int
                while (input.read(buffer).also { bytes = it } != -1) {
                    output.write(buffer, 0, bytes)
                    downloaded += bytes
                    if (total > 0) {
                        indicator.fraction = downloaded.toDouble() / total
                        indicator.text2 = "${downloaded / 1024} / ${total / 1024} KB"
                    }
                }
            }
        }
    }

    private fun isWindows() = System.getProperty("os.name").startsWith("Windows")
}
