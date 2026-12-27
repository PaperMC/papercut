# Gradle

papercut makes the sources, and Gradle compiles them. Gradle never changes a source folder. In CI:

```sh
./papercutw apply
./gradlew build
```

CI can cache [the store](configuration.md#the-store) between runs.

## Plugins

paperweight, or sculptor in mache, connects the project to papercut. You only need to add something if mache is a folder in `papercut.json`. Then this in `settings.gradle.kts` makes Gradle use the same one:

```kotlin
plugins {
    id("io.papermc.papercut.settings") version "..."
}
```

A fork's build files can be patches too. Its own `settings.gradle.kts` should say to run `papercut apply` if they're missing.

## Dependencies

- After changing the Minecraft or mache version in `papercut.json`, run `papercut apply`. Gradle reads them from `papercut.lock`.
- Minecraft's libraries come from mache. mache doesn't add repositories, so the project has to declare them.
- Libraries in `patchedLibraries` still have to be declared in Gradle too. The build fails if the server would get another version than the one that's patched.

## Java

papercut uses the JDK of the project's Gradle toolchain to decompile, and not `JAVA_HOME`. Applying and rebuilding patches doesn't need Java.

After changing the toolchain, run Gradle or sync the IDE once, or papercut keeps using the old one. Another version or vendor means decompiling again. In a fork, the upstream's steps also run on the fork's JDK.

## Userdev

For plugins, the userdev Gradle plugin runs papercut to turn a dev bundle into the server jar and its sources. With `paperweight.experimental.genSources=false`, the default in CI, it skips the sources and only runs the bundle's Paperclip, which is much less work.

Gradle resolves the bundle, mache and the tools, so its repositories, mirrors and offline mode apply. It also downloads Minecraft, so papercut itself downloads nothing here. With `paperweight.sharedCaches=false`, the store is inside the project. Bundles in older formats still work, without papercut.

## Dev bundles

Set `publishDevBundle`, and paperweight makes the dev bundle as the component `devBundle`, for your build file to publish. A bundle doesn't name any repositories, and userdev only adds Paper's. If yours needs others, publish your own convention plugin, or tell people what to add.

### The format

This is for build tools other than Gradle. The current version is 9, and it's the only one papercut reads and writes. The zip has:

```text
data-version.txt   9
bundle.json
paperclip.jar
patches/           Against mache's source. They have to fit exactly
```

`bundle.json` has every library with its exact version, also those pulled in by others:

```json
{
  "minecraft": "26.4.1",
  "mache": "io.papermc:mache:26.4.1+build.1",
  "libraries": {
    "compile": [
      "group:name:version",
      "..."
    ],
    "runtime": [
      "..."
    ]
  }
}
```

Gradle uses the module metadata instead. Its variants are the values of `io.papermc.paperweight.dev-bundle-output`: `zip`, `mache` for the dependency on mache, and `serverDependencies` for the libraries. `zip` also has the attributes `io.papermc.paperweight.dev-bundle-version` and `io.papermc.minecraft-version`.
