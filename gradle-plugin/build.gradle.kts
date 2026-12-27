plugins {
    `java-gradle-plugin`
    `maven-publish`
    signing
}

group = "io.papermc"
version = Regex("VERSION: str = \"(.+)\"").find(file("../papercut/version.blood").readText())!!.groupValues[1]

java { withSourcesJar() }

tasks.withType<JavaCompile>().configureEach { options.release = 17 }

gradlePlugin {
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
    val kind = if (version.toString().endsWith("-SNAPSHOT")) "snapshots" else "releases"
    repositories {
        maven(providers.gradleProperty("repository").orElse("https://artifactory.papermc.io/artifactory/$kind/")) {
            name = "paper"
            if (url.scheme != "file") credentials(PasswordCredentials::class)
        }
    }
}

// Only the workflow has the key, and only for releases. With an empty key or a wrong password, publishing fails.
if (providers.gradleProperty("signingKey").isPresent) {
    signing {
        useInMemoryPgpKeys(providers.gradleProperty("signingKey").get(), providers.gradleProperty("signingPassword").orNull)
        sign(publishing.publications)
    }
}
