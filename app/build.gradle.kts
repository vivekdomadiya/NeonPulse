plugins {
    id("com.android.application")
}

val appVersionName = "1.0.0"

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

    buildTypes {
        release {
            isMinifyEnabled = false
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
