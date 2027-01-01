import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.compose")
}

kotlin {
    android {
        namespace = "de.hauskauf.shared"
        compileSdk = 36
        minSdk = 26
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    jvm("desktop") {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.material3:material3:1.9.0")
            implementation("org.jetbrains.compose.foundation:foundation:1.11.1")
            implementation("org.jetbrains.compose.ui:ui:1.11.1")
            implementation("org.jetbrains.compose.runtime:runtime:1.11.1")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
        }
        androidMain { kotlin.srcDir("src/jvmSharedMain/kotlin") }
        getByName("desktopMain") {
            kotlin.srcDir("src/jvmSharedMain/kotlin")
            dependencies { implementation(compose.desktop.currentOs) }
        }
        getByName("wasmJsMain") {
            dependencies {
                implementation(npm("lz-string", "1.5.0"))
                implementation(npm("fflate", "0.8.2"))
            }
        }
        getByName("desktopTest") {
            dependencies { implementation(kotlin("test-junit")) }
        }
    }
}

compose.desktop {
    application {
        mainClass = "de.hauskauf.MainKt"
        nativeDistributions {
            packageName = "Hauskauf-Assistent"
            packageVersion = "1.0.0"
            macOS {
                bundleID = "de.hauskauf.assistent"
                infoPlist {
                    extraKeysRawXml = "<key>NSCameraUsageDescription</key><string>Ein Foto für die Hausakte aufnehmen.</string>"
                }
            }
        }
    }
}

// A single source of truth for the questionnaires on both platforms.
val catalogDocs = rootProject.files("docs/Pruefkatalog.md", "docs/Makler-Checkliste.md")
val catalogDir = layout.buildDirectory.dir("generated/hauskauf")
val generateCatalog = tasks.register("generateCatalog") {
    inputs.files(catalogDocs)
    outputs.dir(catalogDir)
    doLast {
        val entries = mutableListOf<String>()
        val ids = mutableSetOf<String>()
        val question = Regex("""^- \[ \] ((?:M[VWN]|I|R)\d+) (.+)""")
        fun quoted(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""
        catalogDocs.forEach { doc ->
            var group = ""
            doc.forEachLine { line ->
                if (line.startsWith("### ")) group = line.drop(4)
                question.matchEntire(line)?.let {
                    val (id, text) = it.destructured
                    check(ids.add(id)) { "Doppelte Frage $id" }
                    val label = text.replace("**", "").substringBefore("?") + "?"
                    entries.add("    Prompt(${quoted(id)}, ${quoted(group)}, ${quoted(label)}),")
                }
            }
        }
        check(entries.size == 216)
        val file = catalogDir.get().file("de/hauskauf/Catalog.kt").asFile
        file.parentFile.mkdirs()
        file.writeText("package de.hauskauf\n\nval catalog = listOf(\n" + entries.joinToString("\n") + "\n)\n")
    }
}
kotlin.sourceSets.commonMain { kotlin.srcDir(generateCatalog) }

tasks.matching { it.name.startsWith("wasmJs") && it.name.endsWith("Webpack") }.configureEach {
    inputs.file("webpack/skiko-loader.cjs")
}

if (System.getProperty("os.name").startsWith("Mac")) {
    val cameraDir = layout.buildDirectory.dir("generated/macCamera")
    val compileCamera = tasks.register<Exec>("compileMacCamera") {
        val source = file("src/desktopMain/Camera.m")
        val plist = file("src/desktopMain/Camera.plist")
        val binary = cameraDir.get().file("HauskaufCamera").asFile
        inputs.files(source, plist)
        outputs.file(binary)
        doFirst { binary.parentFile.mkdirs() }
        commandLine("/usr/bin/clang", "-fobjc-arc", source, "-framework", "AppKit",
            "-framework", "Quartz", "-framework", "AVFoundation",
            "-Wl,-sectcreate,__TEXT,__info_plist,$plist", "-o", binary)
    }
    tasks.named<Copy>("desktopProcessResources") {
        from(compileCamera)
    }
}
