pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Auto-provisions a full JDK toolchain (with javac) when the machine only has a JRE -
    // without it, :app:compileDebugJavaWithJavac fails with "does not provide the required
    // capabilities: [JAVA_COMPILER]" on JRE-only setups like this build host.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "KucLabClock"
include(":app")
