package net.kdt.pojavlaunch.bedrock

import org.json.JSONObject

/**
 * Metadata model for a user-authorized Minecraft Bedrock Android package.
 *
 * This deliberately does not bundle or discover Minecraft APK download URLs.
 * A manifest must come from a source the user is authorized to use.
 */
data class BedrockVersionEntry(
    val version: String,
    val displayName: String,
    val packageUrl: String,
    val sha256: String,
    val packageName: String,
    val minSdk: Int
) {
    val hasSecureDownload: Boolean
        get() = packageUrl.startsWith("https://", ignoreCase = true) &&
            sha256.matches(Regex("^[a-fA-F0-9]{64}$"))

    val isAndroidPackage: Boolean
        get() = packageName.isNotBlank() && minSdk >= 21
}

/**
 * Parses the Nexus Bedrock manifest format:
 *
 * {
 *   "schemaVersion": 1,
 *   "versions": [{
 *     "version": "1.x.x",
 *     "displayName": "Bedrock 1.x.x",
 *     "packageUrl": "https://...",
 *     "sha256": "<64 hex characters>",
 *     "packageName": "com.mojang.minecraftpe",
 *     "minSdk": 23
 *   }]
 * }
 *
 * The parser validates metadata only. Android still controls package
 * installation, signing checks, licensing and runtime launch.
 */
object BedrockVersionManifest {
    fun parse(json: String): List<BedrockVersionEntry> {
        val root = JSONObject(json)
        require(root.optInt("schemaVersion", -1) == 1) {
            "Unsupported Bedrock manifest schema"
        }

        val versions = root.optJSONArray("versions")
            ?: throw IllegalArgumentException("Manifest is missing versions[]")

        return buildList {
            for (index in 0 until versions.length()) {
                val item = versions.optJSONObject(index) ?: continue
                val entry = BedrockVersionEntry(
                    version = item.optString("version").trim(),
                    displayName = item.optString("displayName").trim(),
                    packageUrl = item.optString("packageUrl").trim(),
                    sha256 = item.optString("sha256").trim(),
                    packageName = item.optString("packageName").trim(),
                    minSdk = item.optInt("minSdk", 21)
                )

                if (entry.version.isNotBlank() &&
                    entry.displayName.isNotBlank() &&
                    entry.isAndroidPackage
                ) {
                    add(entry)
                }
            }
        }.distinctBy { it.version }
            .sortedByDescending { it.version }
    }
}
