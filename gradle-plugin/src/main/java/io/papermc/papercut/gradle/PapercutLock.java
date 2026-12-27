package io.papermc.papercut.gradle;

import groovy.json.JsonSlurper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.gradle.api.Project;
import org.gradle.api.provider.Provider;

/**
 * What papercut set up, from {@code papercut.lock}.
 *
 * @param minecraft the Minecraft version
 * @param mache the Maven coordinates of mache, or null in mache itself
 * @param machePath the folder mache is in, or null for a published one
 * @param patchedLibraries the names and versions of the libraries with patched files
 */
public record PapercutLock(String minecraft, String mache, String machePath, List<String> patchedLibraries) {
    static final String FILE = "papercut.lock";

    private static final String SOURCES = ":sources";

    /**
     * Reads the lock in a project's {@link Papercut#folder}.
     *
     * @param project the project
     * @return what the lock says
     */
    public static Provider<PapercutLock> of(final Project project) {
        return project.getProviders().fileContents(project.getLayout().file(project.provider(() -> Papercut.folder(project).resolve(FILE).toFile())))
            .getAsText().map(PapercutLock::parse);
    }

    static PapercutLock parse(final String text) {
        final Map<?, ?> lock = (Map<?, ?>) new JsonSlurper().parseText(text);
        final Map<?, ?> minecraft = (Map<?, ?>) lock.get("minecraft");
        final Map<?, ?> mache = lock.get("mache") instanceof final Map<?, ?> map ? map : Map.of();
        final String path = (String) mache.get("path");

        final List<String> names = new ArrayList<>();
        for (final Object artifact : (List<?>) lock.get("artifacts")) {
            names.add((String) ((Map<?, ?>) artifact).get("name"));
        }
        if (lock.get("snapshots") instanceof final List<?> snapshots) {
            snapshots.forEach(name -> names.add((String) name));
        }
        // Only patched libraries have their sources in there.
        final List<String> libraries = names.stream()
            .filter(name -> name.endsWith(SOURCES))
            .map(name -> name.substring(0, name.length() - SOURCES.length()))
            .toList();
        return new PapercutLock((String) minecraft.get("id"), (String) mache.get("name"), path == null || path.isEmpty() ? null : path, libraries);
    }
}
