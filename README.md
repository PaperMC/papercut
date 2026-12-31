# papercut

papercut is the toolkit for working with Minecraft in [Paper](https://github.com/PaperMC/Paper), its forks and their plugins. It's one native program, written in [Blood](https://github.com/anomalyco/blood), that:

- downloads and decompiles Minecraft's server or client
- applies a project's patches, turns your changes back into patches, and helps move them to a new Minecraft version
- sets up forks on top of another project's finished sources
- makes the Paperclip that people download and run as their server
- makes dev bundles, and turns them into the server jar and sources that plugins compile against

Gradle does the compiling, and papercut's Gradle plugins connect the two.

## Usage

People working on Paper or a fork run papercut themselves, with the project's `papercutw` script. It downloads the version the project needs and runs it:

```sh
./papercutw apply      # set up the sources and apply the patches
./papercutw rebuild    # turn your commits back into patches
```

`./papercutw --help` lists every command. For plugins, the userdev Gradle plugin runs papercut.

### Shell completions

Save what `./papercutw --completions bash`, `zsh` or `fish` prints to:

| Shell | File |
|---|---|
| bash | `~/.local/share/bash-completion/completions/papercutw`, with bash-completion installed |
| zsh | `_papercutw`, in a folder in your `fpath` |
| fish | `~/.config/fish/conf.d/papercutw.fish` |

Do it again when a newer papercut has new commands.

### Starting a fork

Copy `papercutw`, `papercutw.bat` and the `papercut` folder from the upstream's repository, so your fork uses the same version of papercut. Then write a [`papercut.json`](docs/configuration.md), set up the Gradle build, and run `./papercutw apply`.

## Documentation

- [Patching](docs/patching.md): applying, editing and rebuilding patches, and updating Minecraft
- [Configuration](docs/configuration.md): `papercut.json`, your own settings, downloads and versions
- [Gradle](docs/gradle.md): the Gradle plugins, dev bundles and userdev
- [Design](docs/design.md): how papercut works, and why
- [Coming from paperweight](docs/from-paperweight.md): which command replaces which task, and what's different

## Building

Building papercut needs Blood 0.0.29.

```sh
blood pkg fetch
blood build papercut.main -o bin/papercut --release
blood test papercut
```

To use your build in a project, see [local builds](docs/configuration.md#local-builds). To publish it, see [publishing](publish/README.md).

## License

papercut is released under the [MIT License](LICENSE).

`diffpatch` is ported from [DiffPatch](https://github.com/TheCBProject/DiffPatch), and parts of `bsdiff` are based on [jbsdiff](https://github.com/malensek/jbsdiff). `papercut licenses` prints their licenses.
