# Design

How papercut works inside. You don't need this to use it.

## papercut and Gradle

papercut does what's special to Minecraft: decompiling, patches, Paperclips, dev bundles and the server jar for plugins. Gradle does what every Java project needs. People run the commands that change files they edit, and Gradle tasks only run the ones that make a file nobody edits, such as a Paperclip.

Setting up sources can't wait for Gradle: a fork's build files can be patches too, so they have to be there before Gradle can configure the project.

The two share information through files. `papercut.lock` has the resolved versions, so Gradle can load a project without running papercut. `papercut/local` has what only this checkout needs, such as the path of the JDK. If one of them needs a file that's missing there, it runs the other to write it.

papercut is made for Paper, its forks and their plugins, not as a general patcher. A feature belongs here only if Paper or a real fork needs it.

## The chain

Every project is the one before it, plus patches:

```text
Mojang jar -> mache -> Paper -> Folia -> forks
```

**mache** is the recipe for turning Mojang's jar into source that compiles: the tools, their arguments and patches. One mache covers the server and the client, because the client's jar has the whole server in it with identical sources.

For Paper, papercut then makes the sources like this:

1. Run codebook, which prepares Mojang's jar, and the decompiler.
2. Apply mache's patches.
3. Apply Paper's access transformers with JST.
4. Import the library files that Paper patches.
5. Apply Paper's file patches, then its feature patches.

A fork starts from its upstream's finished source, and adds its own access transformers, imports and patches.

**A dev bundle** is a finished project for plugin developers: a Paperclip for the classes, and patches on top of mache for the sources.

## The store

The result of every step is kept in one folder per user, named by a hash of everything that went into it: the step, its settings, the tool versions and its inputs. If any of that changes, papercut makes a new one. That's how Folia can start from Paper's finished source.

- The store only saves time. Without it, papercut makes the same things again.
- Files are copied into a project, never linked, so cleaning up the store can't break a checkout. On btrfs, XFS, ZFS and APFS, the copies share space until one side changes.
- If two runs need the same missing result, one makes it while the other waits.
- Its path has a format number, and papercut versions with the same number share a store.

## Git

papercut's own commits ignore personal Git settings, so they're the same for everyone. Applying patches in your folders does use them, so your merge tools work. Commits there are never signed.

Only one command runs at a time in a checkout. Git worktrees each have their own source folders, so they can run at the same time.

## Patches

[`diffpatch`](../diffpatch/README.md) makes and applies the text patches. `bsdiff` makes the ones inside a Paperclip, in the format Paperclip already reads. It's made for jars, and packs most of the patch with gzip instead of bzip2, which Java unpacks much faster on a server's first launch.

## Installing

Projects commit `papercutw`, a script that downloads papercut and checks its hash, without Gradle. Userdev has papercut as a normal Gradle dependency instead, and pins a version for each dev bundle format, so papercut never has to read old ones.

## mache's Gradle build

It's two projects. One has no Java plugin, and offers exactly what mache publishes. The other compiles the source, and gets its libraries from the first. In a single project, an included build would also offer the Java plugin's variants, and Gradle would pick the wrong ones.
