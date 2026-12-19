package com.aistudio.smarttoolkit.tyvz.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.aistudio.smarttoolkit.tyvz.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

data class UpdateInfo(
    val versionName: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val versionCode: Int = 0
)

object UpdateManager {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/akhileshsavali18-beep/Smarttoolkit/releases/latest"

    private const val PREVIEW_API = "https://api.github.com/repos/akhileshsavali18-beep/Smarttoolkit/releases/tags/aps-tools-preview"
    private val client = OkHttpClient()

    suspend fun checkForUpdate(): UpdateInfo? = checkForUpdateResult().getOrNull()

    // A failed check cannot tell us whether the installed build is up to date.
    suspend fun checkForUpdateResult(): Result<UpdateInfo?> = try {
        Result.success(if (BuildConfig.DEBUG) fetchUpdate() else null)
    } catch (cancelled: kotlinx.coroutines.CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }

    private suspend fun fetchUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(if (BuildConfig.DEBUG) PREVIEW_API else LATEST_RELEASE_API)
            .header("Accept", "application/vnd.github+json")
            .build()

        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Update check failed (HTTP ${response.code})" }
            val body = checkNotNull(response.body?.string()) { "Empty release response" }
            val json = JSONObject(body)
            if (BuildConfig.DEBUG) {
                val assets = json.getJSONArray("assets")
                val asset = (0 until assets.length()).map { assets.getJSONObject(it) }
                    .filter { it.optString("name").matches(Regex("APS-Preview-[0-9]+[.]apk")) }
                    .maxByOrNull { it.optString("name").removePrefix("APS-Preview-").removeSuffix(".apk").toIntOrNull() ?: 0 }
                    ?: error("Preview APK missing")
                val code = asset.optString("name").removePrefix("APS-Preview-").removeSuffix(".apk").toInt()
                if (code <= BuildConfig.VERSION_CODE) return@withContext null
                val url = asset.optString("browser_download_url")
                check(url.startsWith("https://github.com/akhileshsavali18-beep/Smarttoolkit/releases/download/aps-tools-preview/"))
                return@withContext UpdateInfo("2.8-preview.${code - 10000}", url, asset.optLong("size"), code)
            }
            val tag = json.optString("tag_name").removePrefix("v")
            val asset = json.optJSONArray("assets")
                ?.let { assets ->
                    (0 until assets.length())
                        .map { assets.getJSONObject(it) }
                        .firstOrNull { it.optString("name").equals("APSTool.apk", true) }
                }

            val downloadUrl = asset?.optString("browser_download_url").orEmpty()
            val sizeBytes = asset?.optLong("size", 0L) ?: 0L
            check(tag.isNotBlank() && downloadUrl.isNotBlank()) { "Release APK missing" }
            if (!isNewerVersion(tag, BuildConfig.VERSION_NAME)) return@withContext null

            UpdateInfo(tag, downloadUrl, sizeBytes)
        }
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val a = latest.split(".").mapNotNull { it.toIntOrNull() }
        val b = current.split(".").mapNotNull { it.toIntOrNull() }
        val size = maxOf(a.size, b.size)
        for (i in 0 until size) {
            val av = a.getOrElse(i) { 0 }
            val bv = b.getOrElse(i) { 0 }
            if (av != bv) return av > bv
        }
        return false
    }

    fun cleanupInstalledUpdates(context: Context) {
        context.cacheDir.listFiles()?.filter {
            it.name.matches(Regex("APS-Preview-[0-9]+[.]apk")) &&
                (it.name.removePrefix("APS-Preview-").removeSuffix(".apk").toIntOrNull() ?: Int.MAX_VALUE) <= BuildConfig.VERSION_CODE
        }?.forEach { it.delete() }
    }

    suspend fun downloadAndInstall(
        context: Context,
        updateInfo: UpdateInfo,
        onProgress: (Int) -> Unit = {}
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!BuildConfig.DEBUG) return@withContext Result.failure<Unit>(IllegalStateException("Use Google Play for updates"))
        val apkFile = File(context.cacheDir, if (BuildConfig.DEBUG) "APS-Preview-${updateInfo.versionCode}.apk" else "APSTool-${updateInfo.versionName}.apk")
        try {
            cleanupInstalledUpdates(context)
            context.cacheDir.listFiles()?.filter { it.name.matches(Regex("APS-Preview-[0-9]+[.]apk")) && it != apkFile }?.forEach { it.delete() }
            if (android.os.Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
                withContext(Dispatchers.Main) {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                return@withContext Result.failure(Exception("Allow APK installation, then tap Update again"))
            }
            if (updateInfo.sizeBytes > 0 && context.cacheDir.usableSpace < updateInfo.sizeBytes * 2 + 20L * 1024 * 1024) {
                return@withContext Result.failure(Exception("Not enough storage for update"))
            }
            val request = Request.Builder().url(updateInfo.downloadUrl).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        Exception("Download failed: HTTP " + response.code)
                    )
                }

                val body = response.body
                    ?: return@withContext Result.failure(Exception("Empty APK download"))

                val totalBytes = body.contentLength().takeIf { it > 0L } ?: updateInfo.sizeBytes
                var downloadedBytes = 0L
                var lastProgress = -1

                body.byteStream().use { input ->
                    apkFile.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read

                            if (totalBytes > 0L) {
                                val progress = ((downloadedBytes * 100L) / totalBytes)
                                    .coerceIn(0L, 100L).toInt()
                                if (progress != lastProgress) {
                                    lastProgress = progress
                                    withContext(Dispatchers.Main) {
                                        onProgress(progress)
                                    }
                                }
                            }
                        }
                    }
                }

                require(totalBytes <= 0 || downloadedBytes == totalBytes) { "Incomplete APK download" }
                if (BuildConfig.DEBUG) {
                    @Suppress("DEPRECATION")
                    val archive = context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, android.content.pm.PackageManager.GET_SIGNATURES)
                    @Suppress("DEPRECATION")
                    val installed = context.packageManager.getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_SIGNATURES)
                    require(archive != null && archive.packageName == context.packageName &&
                        archive.versionCode == updateInfo.versionCode &&
                        archive.signatures?.toSet() == installed.signatures?.toSet() &&
                        !archive.signatures.isNullOrEmpty()) { "APK identity or signature mismatch" }
                }
                withContext(Dispatchers.Main) {
                    onProgress(100)
                    installApk(context, apkFile)
                }
                Result.success(Unit)
            }
        } catch (e: Throwable) {
            apkFile.delete()
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }

    private fun installApk(context: Context, apkFile: File) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + context.packageName)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }
}
