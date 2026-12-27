import org.gradle.nativeplatform.MachineArchitecture
import org.gradle.nativeplatform.OperatingSystemFamily

// Publishes papercut binaries that are already built, one variant per platform, so Gradle builds can
// depend on `io.papermc:papercut` and get the right one. `papercutw` downloads the same files, and
// `papercut wrapper` reads the hashes that Gradle publishes next to them.
plugins {
    base
    `maven-publish`
    signing
}

group = "io.papermc"
version = Regex("VERSION: str = \"(.+)\"").find(file("../papercut/version.blood").readText())!!.groupValues[1]

class Platform(val name: String, val os: String, val arch: String)

val platforms = listOf(
    Platform("linux-x86_64", OperatingSystemFamily.LINUX, MachineArchitecture.X86_64),
    Platform("linux-arm64", OperatingSystemFamily.LINUX, MachineArchitecture.ARM64),
    Platform("macos-arm64", OperatingSystemFamily.MACOS, MachineArchitecture.ARM64),
    Platform("windows-x86_64", OperatingSystemFamily.WINDOWS, MachineArchitecture.X86_64),
)

/** Holds `papercut-<platform>` for every platform. */
val binaries = layout.projectDirectory.dir(providers.gradleProperty("binaries").orElse("../bin/release"))

val component = publishing.softwareComponentFactory.adhoc("papercut")
components.add(component)

for (platform in platforms) {
    val variant = configurations.consumable("papercut-${platform.name}") {
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named("papercut-executable"))
            attribute(OperatingSystemFamily.OPERATING_SYSTEM_ATTRIBUTE, objects.named(platform.os))
            attribute(MachineArchitecture.ARCHITECTURE_ATTRIBUTE, objects.named(platform.arch))
        }
        outgoing.artifact(binaries.map { it.file("papercut-${platform.name}") }) {
            classifier = platform.name
            extension = "bin"
            type = "bin"
        }
    }
    component.addVariantsFromConfiguration(variant.get()) {}
}

publishing {
    publications.register<MavenPublication>("papercut") {
        from(component)
        pom {
            name = "papercut"
            description = "The toolkit behind Paper, its forks and their plugins: Minecraft's sources, patches, Paperclips and dev bundles"
            url = "https://github.com/PaperMC/papercut"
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
