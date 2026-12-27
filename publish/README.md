# Publishing

This publishes `io.papermc:papercut`, with the program for each platform. Gradle also uploads a `.sha256` file for each, which `papercut wrapper` reads.

The [build workflow](../.github/workflows/build.yml) builds and tests every branch on each platform. The version is `VERSION` in `papercut/version.blood`:

- **Snapshots:** while it ends in `-SNAPSHOT`, every push to `main` publishes one. `papercut --version` also has its commit.
- **Releases:** set the version without `-SNAPSHOT`, and publish a GitHub release for that commit with the tag `v` and the version. The workflow signs its files with Paper's GPG key, and the Gradle plugins go to the Gradle Plugin Portal instead of Paper's repository. Then set the next `-SNAPSHOT`.

To publish by hand, put `papercut-linux-x86_64`, `papercut-linux-arm64`, `papercut-macos-arm64` and `papercut-windows-x86_64` in `bin/release`, and run:

```sh
./publish/gradlew -p publish publish
```

`-Pbinaries=DIR` takes the programs from another folder, and `-Prepository=URL` publishes to another repository.
