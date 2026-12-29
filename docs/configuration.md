# Configuration

A project's settings are in `papercut.json`, at the root of the repository. For mache, it's in the folder of the Minecraft version.

With `"$schema": "papercut/schema.json"`, your editor completes and explains every setting, so this page only has what the schema can't tell you.

This is a small fork of Paper, with patches for Minecraft and for `paper-api`:

```json
{
  "$schema": "papercut/schema.json",
  "name": "myfork",
  "downloads": {
    "repositories": [
      "https://repo.papermc.io/repository/maven-public"
    ]
  },
  "upstream": {
    "name": "paper",
    "git": "https://github.com/PaperMC/Paper.git",
    "commit": "<the full commit hash>"
  },
  "minecraft": {
    "patches": "myfork-server/minecraft-patches",
    "output": "myfork-server/src/minecraft"
  },
  "upstreamDirs": [
    {
      "from": "paper-api",
      "exclude": [
        "build.gradle.kts"
      ],
      "patches": "myfork-api/paper-patches",
      "output": "paper-api"
    }
  ],
  "upstreamFiles": [
    {
      "from": "paper-api/build.gradle.kts",
      "patch": "myfork-api/build.gradle.kts.patch",
      "output": "myfork-api/build.gradle.kts"
    }
  ]
}
```

For complete ones, see `papercut.json` in the repositories of mache, Paper and Folia.

## Working on several projects

An upstream is normally a Git repository and a full commit hash. It can also be a folder, which papercut uses as it is, with uncommitted changes:

```json
"upstream": {
  "name": "paper",
  "path": "../Paper"
}
```

So can mache: `"mache": { "path": "../mache/versions/26.4.1" }`. For Gradle to use the same one, the project needs [the settings plugin](gradle.md#plugins).

A fork inherits Minecraft's version, mache and the patched libraries, but not `patchDefaults` or `downloads`.

## Patching libraries

List the library with its version in `patchedLibraries`, and papercut imports the files your patches change. To start on a file nobody has patched yet, add it to the file that `imports` names.

## The version of papercut

Each project pins its papercut, and `./papercutw` downloads and runs it. To change it:

```sh
./papercutw wrapper 0.2.0
```

This also updates the scripts and the schema, but never `papercut.json`. For a snapshot, it pins the newest build, so everyone gets the same one.

**A fork has to pin the same version as its upstream.** `allowDifferentPapercut: true` in `upstream` makes that a warning, which is unsupported. If a papercut update breaks something, such as a renamed setting, give it its own commit before a Minecraft update, because papercut has to be able to read the old commit in `updatingFrom`.

### Local builds

To use your own build of papercut, set `PAPERCUT_BINARY` to it. To keep it for one clone, write `papercut/wrapper/papercut-wrapper.local.properties`:

```properties
binary=../papercut/bin/papercut
```

The path starts at the folder with `papercutw` in it, or is absolute. Gradle uses it too.

## Downloads

Minecraft comes from Mojang, and everything else from `downloads.repositories`, in order. Each one is an `https://` URL or `mavenLocal`, and there are no defaults.

- **Releases** are locked in `papercut.lock`, and have to match its hashes, also in `mavenLocal`. `apply` updates it. To only do that, for example in a workflow that updates versions, run `papercut lock`.
- **Snapshots** work like in Gradle: a remote one is checked for a newer build after 24 hours, or right away with `--refresh-dependencies`.
- **Gradle's proxy and login settings** don't apply, and neither does `maven.repo.local`.

papercut downloads with your system's `curl`, not with Blood's own TLS, until that has been audited. For a proxy, set `https_proxy`. Your `.curlrc` doesn't apply.

## Files

| File | |
|---|---|
| `papercut.json` | Your project's settings |
| `papercut.lock` | Exact versions and hashes |
| `papercutw`, `papercutw.bat` | Run the pinned papercut |
| `papercut/schema.json` | For editors |
| `papercut/wrapper/papercut-wrapper.properties` | Pins papercut |
| `papercut/wrapper/papercut-wrapper.local.properties` | Your local build. Not in Git |
| `papercut/local/` | Shared between papercut and Gradle. Not in Git |

The others are committed.

## Your own settings

Settings for this machine are in `config.json`, and [their schema](../schema/config.schema.json) explains them. They can move the store, or use mirrors for papercut's own downloads, which don't include Gradle's or `papercutw`'s. They go before the project's settings.

| | Linux and macOS | Windows |
|---|---|---|
| Your settings | `~/.config/papercut` | `%APPDATA%\papercut` |
| The store | `~/.cache/papercut` | `%LOCALAPPDATA%\papercut` |
| Logins | `~/.local/state/papercut` | `%LOCALAPPDATA%\papercut` |

On Linux and macOS, `XDG_CONFIG_HOME`, `XDG_CACHE_HOME` and `XDG_STATE_HOME` are used if they're set.

## The store

The store holds downloads and finished sources, shared by all your checkouts. papercut removes what wasn't used for 31 days, and more if it's over 10 GB. You can delete it when no papercut, build or IDE is using it, and papercut makes everything again.

`PAPERCUT_STORE` moves all of it. `store` in your own settings moves everything except the versions that `papercutw` downloads, because the script can't read those settings.
