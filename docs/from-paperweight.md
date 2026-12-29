# Coming from paperweight

papercut takes over the work, and paperweight and sculptor connect it to Gradle:

| | papercut | Gradle plugin |
|---|---|---|
| Setup, patches, patch roulette | All of it | |
| Server jars | Makes the Paperclip | paperweight makes the bundler jar |
| Dev bundles | Makes the zip | paperweight lists the libraries and publishes it |
| Userdev | Makes the server jar and sources | paperweight resolves the bundle, runs papercut and adds the result to the build. It also handles older bundles |
| mache | Setup and patches | sculptor compiles and publishes it |

The commands do what the tasks did, except for the differences on this page.

## Commands

`rebuild` takes the same targets as `apply`.

| papercut | In Paper | In a fork |
|---|---|---|
| `apply` | `applyPatches` | `applyAllPatches` |
| `apply minecraft` | `applyPatches` | `applyMinecraftPatches` |
| `apply files` | `applyFilePatches` | `applyMinecraftFilePatches` |
| `apply sources` | `applySourcePatches` | `applyMinecraftSourcePatches` |
| `apply resources` | `applyResourcePatches` | `applyMinecraftResourcePatches` |
| `apply features` | `applyFeaturePatches` | `applyMinecraftFeaturePatches` |
| `apply paper-api` | | `applyPaperApiPatches` |
| `apply paper-api:files` | | `applyPaperApiFilePatches` |
| `apply paper-api:features` | | `applyPaperApiFeaturePatches` |
| `apply single-files` | | `applyPaperSingleFilePatches` |
| `apply minecraft paper-server single-files` | | `applyAllServerPatches` |
| `apply sources --fuzzy` | `applySourcePatchesFuzzy` | `applyMinecraftSourcePatchesFuzzy` |
| `apply-or-move sources` | `applyOrMoveSourcePatches` | `applyOrMoveMinecraftSourcePatches` |
| `apply-or-move paper-api` | | `applyOrMovePaperApiFilePatches` |
| `roulette list`, `apply`, ... | `paperPatchRouletteList`, `Apply`, ... | |

mache has the same commands as Paper, except for roulette. `apply` and `rebuild` are sculptor's `applyPatches` and `rebuildPatches`. sculptor's `open`, `copy` and `migrate` are gone, because Git does all three.

## Settings

- The patching settings in `build.gradle.kts` are now in `papercut.json`, for a fork both its patcher config and its server config.
- The mache version is only in `papercut.json`, so there's no `mache(...)` in the build file, and `paperweight.minecraftVersion` can't be set.
- `updatingMinecraft` and its `oldPaperCommit` are now `updatingFrom`.
- `minecraftManifestUrl` is now `minecraft.manifestUrl`, and only mache can set it.
- `macheRepo` is gone, because repositories are in `downloads.repositories`. So is `vanillaJarIncludes`.

## Applying and rebuilding

**What you can run into**
- `// Paper-AT:` comments aren't supported.
- An upstream has to be a full commit hash or a folder. paperweight's `ref` also takes a branch or tag.
- A missing access transformer file is an error if the config names it, and so is an access transformer whose target doesn't exist.
- `single-files` covers all of `upstreamFiles`. paperweight has one task for the server's files and one for the rest.
- `rebuild` stops during an unfinished `git rebase`. paperweight then only keeps the patches replayed so far.
- One patch set can have its own options. `gitFilePatches` only covers the project's own patches, not its upstream's.

**What works differently inside**
- `apply` skips what hasn't changed, and only applies feature patches again from the first changed one. The result is the same.
- `rebuild` reads the commits, without stashing your changes and checking out `file`.
- `format.*` and `diff.*` in your Git settings don't change the rebuilt patches.
- The source folders only use their own Git hooks, which `fixup` needs, not your global ones.
- On Windows, `core.longpaths` is on in the source folders.
- A fork's upstream comes from the store, already patched, without anyone's personal Git settings.
- Without a name and email in Git, papercut is the committer of feature patches.
- There's no `upstream` remote. `upstream/main` exists as a ref.
- Setup commits keep Mojang's exact line endings, even with `core.autocrlf` set.
- The resources don't have Mojang's jar signature, `META-INF/MOJANGCS.SF` and `.RSA`, which can't be valid for a patched server.
- A few [rare cases of matching](../diffpatch/README.md) differ.

## Updating Minecraft

- `updatingFrom` also works in forks, even when only the upstream is newer. The project's old version uses the upstream it had at that commit, and `upstreamDirs` folders get their old files too.
- The new version keeps its separate `Vanilla`, `Mache` and `ATs` commits, on top of the old `Vanilla`. paperweight squashes them into one on top of the old `ATs`.
- `apply-or-move` also takes patches in the normal format, if they haven't changed since `updatingFrom`.

**Patch roulette**
- The server is set in `papercut.json`, with no default. Every patch set has [its own list](patching.md#patch-roulette) on it.
- The commands are always there, not only with `updatingMinecraft=true`. `push` and `clear` ask first, instead of needing a debug switch.
- If the server stops answering halfway through `cancel` or `finish`, the rest can be done later.
- Paths from the server that lead outside the rejected folder are refused.
- `--undo` for `finish` is gone. It never did anything.

## Java and downloads

- A new JDK version or vendor means decompiling again, as in userdev. paperweight only looks at the major version.
- papercut doesn't have a remote cache yet. For now, each PC has to decompile Minecraft itself, once per version.
- In a fork, the upstream's steps also run on the fork's JDK. paperweight uses the upstream's own toolchain for those.
- Gradle picks the JDK while configuring, so it also downloads a missing one earlier.
- A release in `mavenLocal` that isn't the one in `papercut.lock` is an error. Gradle uses it without a warning.
- Gradle's proxy and login settings don't apply to papercut's downloads. Repositories have to be `https://` or `mavenLocal`, so there's no `file://`.
- A fork has to use the same papercut version as its upstream. paperweight doesn't check.

## In the build

- mache no longer adds repositories for its libraries, so the project has to declare them.
- Compiling fails if a library in `patchedLibraries` isn't on the runtime classpath at that version, or if the sources are missing.
- Source generators get Minecraft's own jar instead of codebook's output, which has the same classes and members. The configuration is `minecraftJar`, not `mappedJarOutgoing`.
- `createPaperclipJar.outputZip` is now `output`, and `bundlerJarName` is always `paper` unless a fork sets it.
- `setupPaperScript` is gone, and so is `diff`, which was for paperweight's own development.
- paperweight doesn't read `updatingMinecraft` in `gradle.properties` anymore, but Paper's own tests and generators still do.

## mache

- Its toolchain is set in its own build file, like Paper's. sculptor took it from Mojang's version file. `runServer` is in the build file too, and there's no `runClient`.
- Changes need `fixup` before `rebuild`, like in Paper. With sculptor, `rebuildPatches` was enough.
- Hunks that don't fit go to a `rejected` folder next to the patches. sculptor puts them between the source files.
- It can have `runtimeOnly` dependencies.
- It only adds JetBrains' annotations. `jsr305` and `checker-qual` weren't needed to compile it, and plugins could compile against them through userdev without the server having them. Paper declares `jsr305` itself, and its API still gives plugins `checker-qual`.
- There's no `generateReports` switch or `{reportsDir}`. Codebook 2 always leaves its reports empty.

## Dev bundles and userdev

Dev bundles made with papercut have version 9 of the format. Older ones keep working in userdev.

- `pluginRemapArgs` isn't in the bundle. Version 9 uses paperweight's own.
- The bundle's patches have full `@@ -1,2 +1,3 @@` headers instead of `_`, which is only there to keep diffs small in Git.
- The patches have to fit exactly, because the bundle names the mache they were made against.
- `cleanAllPaperweightUserdevCaches` doesn't clear papercut's store, because Paper and forks use it too. The cleanup settings don't apply to it either.

These apply to every bundle, also older ones:

- **Repositories never come from a bundle.** Userdev adds Paper's, and people add any others.
- **`injectPaperRepository = false` means userdev adds no repositories at all.** The build then has to declare Paper's or a mirror, for example in `settings.gradle.kts`. Before, that only stopped Paper's from being used for the bundle, while the ones for libraries and tools were always added.
- **Nothing is resolved until Gradle needs it.** For bundles older than version 9, the zip is opened when compiling, setting up, or reading `paperweight.minecraftVersion`. A missing dev bundle is also only reported then.
