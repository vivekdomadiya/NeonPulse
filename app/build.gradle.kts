plugins {
    id("com.android.application")
}

val appVersionName = "1.0.0"

// Load local signing env file when env vars are not already provided (e.g. local Termux builds).
val localSigningEnv = mutableMapOf<String, String>()
if (System.getenv("KEYSTORE_FILE").isNullOrBlank()) {
    val envFile = file("${System.getProperty("user.home")}/.android-keys/neonpulse/neonpulse.env")
    if (envFile.exists()) {
        envFile.forEachLine { rawLine ->
            val line = rawLine.trim()
            if (line.isNotEmpty() && !line.startsWith("#") && '=' in line) {
                val (key, value) = line.split("=", limit = 2)
                localSigningEnv[key.trim()] = value.trim().removeSurrounding("\"").removeSurrounding("'")
            }
        }
    }
}

fun signingValue(name: String): String? =
    System.getenv(name)?.takeIf { it.isNotBlank() } ?: localSigningEnv[name]?.takeIf { it.isNotBlank() }

val releaseKeystoreFile = signingValue("KEYSTORE_FILE")?.let { file(it) }
val releaseKeystorePassword = signingValue("KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("KEY_ALIAS")
val releaseKeyPassword = signingValue("KEY_PASSWORD")
val hasReleaseSigning = releaseKeystoreFile != null &&
    releaseKeystoreFile.exists() &&
    releaseKeystorePassword != null &&
    releaseKeyAlias != null &&
    releaseKeyPassword != null

android {
    namespace = "com.vivekdomadiya.neonpulse"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.vivekdomadiya.neonpulse"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
        debug {
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

base {
    archivesName.set("${rootProject.name}-$appVersionName")
}

tasks.configureEach {
    if (name == "assembleDebug") {
        doLast {
            val outDir = layout.buildDirectory.dir("outputs/apk/debug").get().asFile
            val built = outDir.resolve("${rootProject.name}-$appVersionName-debug.apk")
            val target = outDir.resolve("${rootProject.name}-$appVersionName.apk")
            if (built.exists()) {
                built.copyTo(target, overwrite = true)
            }
        }
    }
    if (name == "assembleRelease") {
        doLast {
            val outDir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
            val built = outDir.listFiles()?.firstOrNull {
                it.name.startsWith("${rootProject.name}-$appVersionName-release") && it.extension == "apk"
            }
            if (built != null && built.exists()) {
                built.copyTo(outDir.resolve("${rootProject.name}-$appVersionName.apk"), overwrite = true)
            }
        }
    }
}
