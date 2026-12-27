package io.papermc.papercut.gradle;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.initialization.Settings;

/**
 * Makes Gradle use the same mache as papercut when that one is in a folder. This has to happen before Gradle has any
 * projects, so it goes in {@code settings.gradle.kts}.
 */
public final class PapercutSettingsPlugin implements Plugin<Settings> {
    /** Called by Gradle when a build applies the plugin. */
    public PapercutSettingsPlugin() {
    }

    @Override
    public void apply(final Settings settings) {
        final Path root = settings.getRootDir().toPath();
        final File file = root.resolve(PapercutLock.FILE).toFile();
        final String text = settings.getProviders().fileContents(settings.getLayout().getSettingsDirectory().file(PapercutLock.FILE)).getAsText().getOrNull();
        if (text == null) {
            return;
        }
        final String path = PapercutLock.parse(text).machePath();
        if (path != null) {
            settings.includeBuild(buildOf(root.resolve(path).normalize(), file));
        }
    }

    /** The Gradle build that a version of mache is in. Its project for publishing is what replaces the published one. */
    private static Path buildOf(final Path mache, final File lock) {
        if (!Files.exists(mache.resolve("papercut.json"))) {
            throw new GradleException(lock + " uses the mache in " + mache + ", which isn't there. Change mache in papercut.json and run `./papercutw apply`");
        }
        for (Path folder = mache; folder != null; folder = folder.getParent()) {
            if (Files.exists(folder.resolve("settings.gradle.kts")) || Files.exists(folder.resolve("settings.gradle"))) {
                return folder;
            }
        }
        throw new GradleException("The mache in " + mache + " isn't in a Gradle build");
    }
}
