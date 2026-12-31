pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy.eachPlugin {
        when (requested.id.id) {
            "com.android.application", "com.android.kotlin.multiplatform.library" ->
                useModule("com.android.tools.build:gradle:9.1.1")
            "org.jetbrains.kotlin.multiplatform" ->
                useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.20")
            "org.jetbrains.kotlin.plugin.serialization" ->
                useModule("org.jetbrains.kotlin:kotlin-serialization:2.4.20")
            "org.jetbrains.kotlin.plugin.compose" ->
                useModule("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.4.20")
            "org.jetbrains.compose" ->
                useModule("org.jetbrains.compose:compose-gradle-plugin:1.11.1")
        }
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "HauskaufAssistent"
include(":app", ":androidApp")
