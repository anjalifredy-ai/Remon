package net.kdt.pojavlaunch.bedrock

import android.content.Context

/**
 * Bridge to the user's separately installed, official Minecraft for Android app.
 *
 * Bedrock is a native Android application, not a Java Edition instance. This bridge
 * intentionally does not extract, patch, download, or execute proprietary game files.
 */
object BedrockAppBridge {
    const val PACKAGE_NAME = "com.mojang.minecraftpe"

    fun installedVersion(context: Context): String? {
        return try {
            context.packageManager
                .getPackageInfo(PACKAGE_NAME, 0)
                .versionName
        } catch (_: Exception) {
            null
        }
    }

    fun launch(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME)
            ?: return false

        return try {
            launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
