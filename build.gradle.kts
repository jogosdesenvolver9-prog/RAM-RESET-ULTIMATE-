plugins {
    id("com.android.application") version "9.4.1" apply false
    // AGP 9 uses built-in Kotlin; the Compose compiler plugin pins a compatible KGP.
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
}
