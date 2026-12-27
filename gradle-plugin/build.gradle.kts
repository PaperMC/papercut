plugins {
    id("com.gradle.plugin-publish") version "2.2.1"
    signing
}

group = "io.papermc"
version = Regex("VERSION: str = \"(.+)\"").find(file("../papercut/version.blood").readText())!!.groupValues[1]

tasks.withType<JavaCompile>().configureEach { options.release = 17 }

gradlePlugin {
    website = "https://github.com/PaperMC/papercut"
    vcsUrl = "https://github.com/PaperMC/papercut"
    plugins.configureEach { tags = listOf("paper", "minecraft") }
    plugins.register("settings") {
        id = "io.papermc.papercut.settings"
        implementationClass = "io.papermc.papercut.gradle.PapercutSettingsPlugin"
        displayName = "papercut settings"
        description = "Uses the same mache as papercut when it's in a folder"
    }
    plugins.register("project") {
        id = "io.papermc.papercut.project"
        implementationClass = "io.papermc.papercut.gradle.PapercutProjectPlugin"
        displayName = "papercut project"
        description = "Tells papercut which JDK a project uses"
    }
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            licenses {
                license {
                    name = "MIT"
                    url = "https://opensource.org/license/mit"
                }
            }
        }
    }
    // Releases go to the Gradle Plugin Portal, which doesn't take snapshots
    if (version.toString().endsWith("-SNAPSHOT")) {
        repositories {
            maven(providers.gradleProperty("repository").orElse("https://artifactory.papermc.io/artifactory/snapshots/")) {
                name = "paper"
                if (url.scheme != "file") credentials(PasswordCredentials::class)
            }
        }
    }
}

// Only the workflow has the key, and only for releases. With an empty key or a wrong password, publishing fails.
// The portal's plugin signs everything if it can.
signing {
    isRequired = providers.gradleProperty("signingKey").isPresent
    if (isRequired) {
        useInMemoryPgpKeys(providers.gradleProperty("signingKey").get(), providers.gradleProperty("signingPassword").orNull)
    }
}
