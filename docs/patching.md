# Patching

`papercut apply` sets up the sources with your project's patches on top. You edit and commit them, and `papercut rebuild` turns that back into patches.

> **`apply` and `apply-or-move` wipe everything you haven't rebuilt, without a warning.** That includes commits, and an unfinished rebase or `git am`.

## Changing patches

Minecraft's sources are in `src/minecraft/java`, and its resources are next to it. Both are Git repositories, and so are the folders a fork gets from its upstream, such as `paper-api`. mache's sources are in `src/main/java`, and only have file patches. The others have two kinds of patches:

- **File patches** each change one file. All of them together are one commit, tagged `file`.
- **Feature patches** are whole commits on top of that. Resources don't have any.

| To | Do this |
|---|---|
| Change or add a file patch | Edit the file, and run `papercut fixup sources` |
| Add a feature patch | Edit, and commit |
| Change a feature patch | Change its commit, for example with `git rebase -i file` |

Then run `papercut rebuild`. It only sees what's committed, and **deletes everything else in the patch folder**. To keep a feature patch that isn't applied, move it to another folder first, such as `features-unapplied`.

To work on some of the patches, name them, as in `papercut apply sources` or `papercut rebuild paper-api:features`. `papercut apply --help` lists the names.

A feature patch can bring its own access transformers. Put them in its commit message, after a line that starts with `== AT ==`.

## When a patch doesn't apply

- **File patches:** the hunks that don't fit go to the rejected folder as `.rej` files, and everything else is applied. Add them by hand, then `fixup` and `rebuild`. `rebuild` doesn't check for leftover `.rej` files, so a hunk you forget is lost. With `gitFilePatches`, `apply` stops at a patch that doesn't fit instead.
- **Feature patches:** resolve it, `git add` the files, and run `git am --continue`. Then `rebuild`. You can also rebuild halfway, which keeps the later patches. The file of the one you're on is gone until you finish it and rebuild.
- **Files with a patch of their own,** such as build files: the `.rej` file is next to the patch.

`apply --fuzzy` also places hunks whose surrounding code changed a little. Check the result and rebuild, because the next normal `apply` starts from the saved patches again.

Without it, a hunk can only move up or down. If it's exactly where its header says, access modifiers and `final` may differ, and the file keeps its own.

## Updating Minecraft

1. Set the new mache version, or in a fork, the new upstream commit. In mache, set the new Minecraft version and rename its folder. Set `updatingFrom` to the full hash of your own project's last commit before that.
2. Move the feature patches to a folder next to `features`, such as `features_unapplied`. `rebuild` deletes the ones in `features` that aren't applied, also in folders inside it.
3. Run `papercut apply-or-move sources`. In a fork, also for each upstream folder, such as `paper-server`.
4. That moved the patches that don't fit to the rejected folder. Work through them by hand, or with [patch roulette](#patch-roulette).
5. `fixup`, then `rebuild`.
6. Move the feature patches back one at a time. `apply` each one, fix what doesn't fit, and `rebuild`.
7. Remove `updatingFrom` when the update is done.

`updatingFrom` gives Git the files your patches were made for, which it needs to merge them. The new Minecraft also goes on top of the old one in the same history, so blame goes back past the update. While it's set, `apply` doesn't touch the rejected folder, or write `.rej` files for sources.

## Patch roulette

Splits the rejected patches between everyone who works on an update. It needs a server, set as `roulette` in `papercut.json`. The first time, your browser opens to log in.

1. Whoever runs the update shares the rejected patches with `papercut roulette push`.
2. `roulette apply` picks some for you, reserves them and applies them.
3. Work through them, then `fixup` and `rebuild`.
4. `roulette finish` marks them as done, and deletes them from the rejected folder. `roulette cancel` gives them back.

If the server stops answering halfway through `finish` or `cancel`, run it again. `roulette clear` deletes the list for everyone, and can't be undone.

Each set of patches has its own list, such as `folia-26.4.1` and `folia-paper-server-26.4.1`, so a fork can use its upstream's server. The server has to be behind Cloudflare Access with Managed OAuth.
