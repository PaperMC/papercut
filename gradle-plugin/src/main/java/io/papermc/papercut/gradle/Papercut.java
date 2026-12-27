package io.papermc.papercut.gradle;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.api.GradleException;
import org.gradle.api.Project;

/** Finds the files of a project that uses papercut. */
public final class Papercut {
    private Papercut() {
    }

    /**
     * Finds the folder with {@code papercut.json}: the project's own, or the closest one above it.
     *
     * @param project the project to start from
     * @return the folder, or null if there is none
     */
    public static Path folder(final Project project) {
        final Path root = project.getRootDir().toPath();
        for (Path folder = project.getProjectDir().toPath(); folder != null && folder.startsWith(root); folder = folder.getParent()) {
            if (Files.exists(folder.resolve("papercut.json"))) {
                return folder;
            }
        }
        return null;
    }

    /**
     * Finds the {@code papercutw} next to {@code papercut.json}.
     *
     * @param folder the folder both are in
     * @return the script for this operating system
     */
    public static Path wrapper(final Path folder) {
        final String name = File.separatorChar == '\\' ? "papercutw.bat" : "papercutw";
        final Path wrapper = folder.resolve(name);
        if (!Files.exists(wrapper)) {
            throw new GradleException("There's no " + name + " in " + folder);
        }
        return wrapper;
    }
}
