// AGP 9.x ships with built-in Kotlin (KGP 2.2.10 for AGP 9.5.x), so the standalone
// org.jetbrains.kotlin.android plugin is intentionally no longer applied here. The only
// Kotlin plugin this project still needs explicitly is the Compose compiler plugin, whose
// version must match the built-in KGP version.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
