@file:Suppress("UnstableApiUsage")

// ---------------------------------------------------------------------------------------------
// VYBE FIX: ZIP download dari GitHub tidak menyertakan isi git submodule (libopus & metroproto),
// sehingga build gagal ("libopus does not contain a CMakeLists.txt"). Blok ini mengunduh
// otomatis kalau foldernya kosong. Berjalan sekali, saat konfigurasi Gradle (butuh internet).
// ---------------------------------------------------------------------------------------------
fun fetchMissingSubmodule(name: String, targetDir: java.io.File, isReady: (java.io.File) -> Boolean, zipUrl: String) {
    if (isReady(targetDir)) return
    println("[VYBE] Submodule '$name' kosong, mengunduh dari $zipUrl ...")
    targetDir.mkdirs()
    val tmp = java.io.File.createTempFile("vybe-$name", ".zip")
    try {
        var lastError: Exception? = null
        var ok = false
        for (attempt in 1..3) {
            try {
                val conn = java.net.URI(zipUrl).toURL().openConnection() as java.net.HttpURLConnection
                conn.instanceFollowRedirects = true
                conn.connectTimeout = 30000
                conn.readTimeout = 120000
                conn.inputStream.use { input -> tmp.outputStream().use { out -> input.copyTo(out) } }
                ok = true
                break
            } catch (e: Exception) {
                lastError = e
                println("[VYBE] Unduh gagal (percobaan $attempt): ${e.message}")
                Thread.sleep(2000L * attempt)
            }
        }
        if (!ok) throw GradleException("Gagal mengunduh submodule '$name' dari $zipUrl", lastError)

        val rootCanonical = targetDir.canonicalPath + java.io.File.separator
        java.util.zip.ZipInputStream(tmp.inputStream().buffered()).use { zin ->
            var entry = zin.nextEntry
            while (entry != null) {
                // buang folder pembungkus teratas (mis. opus-1.5.2/)
                val rel = entry.name.substringAfter('/', "")
                if (rel.isNotEmpty()) {
                    val outFile = java.io.File(targetDir, rel)
                    if (!outFile.canonicalPath.startsWith(rootCanonical)) {
                        throw GradleException("Entri zip tidak aman: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile.mkdirs()
                        outFile.outputStream().use { out -> zin.copyTo(out) }
                    }
                }
                zin.closeEntry()
                entry = zin.nextEntry
            }
        }
    } finally {
        tmp.delete()
    }
    if (!isReady(targetDir)) {
        throw GradleException("Submodule '$name' tidak lengkap setelah diunduh")
    }
    println("[VYBE] Submodule '$name' siap.")
}

fetchMissingSubmodule(
    name = "libopus",
    targetDir = java.io.File(rootDir, "opusDecoder/src/main/jni/libopus"),
    isReady = { d -> java.io.File(d, "CMakeLists.txt").exists() },
    zipUrl = "https://github.com/xiph/opus/archive/refs/tags/v1.5.2.zip",
)

val useLocalInnerTubeX = providers.gradleProperty("useLocalInnerTubeX").isPresent
val useMavenLocalInnerTubeX = providers.gradleProperty("useMavenLocalInnerTubeX").isPresent
if (useLocalInnerTubeX && useMavenLocalInnerTubeX) {
    error("-PuseLocalInnerTubeX and -PuseMavenLocalInnerTubeX are mutually exclusive")
}

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { setUrl("https://maven.aliyun.com/repository/public") }
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("com.gradle.develocity") version "4.6.1"
}

develocity {
    buildScan {
        termsOfUseUrl = "https://gradle.com/terms-of-service"
        termsOfUseAgree = "yes"
        publishing.onlyIf { System.getenv("CI") != null }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        if (useMavenLocalInnerTubeX) mavenLocal()
        google()
        mavenCentral()
        maven {
            setUrl("https://jitpack.io")
            content {
                includeGroup("com.github.nyxiereal.glyphmind")
                includeGroup("com.github.MetrolistGroup.innertubex")
                includeGroup("com.github.MetrolistGroup.quackjs")
            }
        }
        maven { setUrl("https://maven.aliyun.com/repository/public") }
        maven("https://jogamp.org/deployment/maven")
        maven {
            name = "FDD Maven"
            url = uri("https://maven.firstdark.dev/releases")
        }
    }
}

rootProject.name = "Metrolist"
if (useLocalInnerTubeX) {
    includeBuild("../innertubex") {
        dependencySubstitution {
            substitute(module("com.github.MetrolistGroup.innertubex:innertubex")).using(project(":"))
        }
    }
}
include(":shared")
include(":listenTogetherProto")
include(":opusDecoder")
include(":androidApp")
include(":desktopApp")
