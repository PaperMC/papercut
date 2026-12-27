package io.papermc.papercut.gradle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.artifacts.result.DependencyResult;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.artifacts.result.ResolvedDependencyResult;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.SetProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

/** Patched files replace the ones in a library, so they have to be from the version of it that's used. */
@DisableCachingByDefault(because = "It only compares two lists")
public abstract class CheckPatchedLibraries extends DefaultTask {
    /** {@return what papercut patches, as {@code group:name:version}} */
    @Input
    public abstract ListProperty<String> getPatched();

    /** {@return everything on the runtime classpath, written the same way} */
    @Input
    public abstract SetProperty<String> getUsed();

    /** Called by Gradle. Use {@code tasks.register}. */
    public CheckPatchedLibraries() {
        // There's nothing to make, so it only has to pass once.
        this.getOutputs().upToDateWhen(task -> true);
    }

    /** Fails if a patched library is missing, or if the build uses another version of it. */
    @TaskAction
    public void check() {
        final Set<String> used = this.getUsed().get();
        final List<String> problems = new ArrayList<>();
        for (final String library : this.getPatched().get()) {
            if (used.contains(library)) {
                continue;
            }
            final String name = library.substring(0, library.lastIndexOf(':') + 1);
            final String other = used.stream().filter(one -> one.startsWith(name)).findFirst().orElse(null);
            problems.add("  " + library + (other == null ? " isn't on the runtime classpath" : ", but the build uses " + other.substring(name.length())));
        }
        if (!problems.isEmpty()) {
            throw new GradleException("patchedLibraries in papercut.json doesn't fit the build:\n" + String.join("\n", problems)
                + "\nChange it there and run `./papercutw apply`, or change the dependency.");
        }
    }

    static Set<String> librariesOf(final ResolvedComponentResult root) {
        final Set<String> libraries = new TreeSet<>();
        final Set<ResolvedComponentResult> seen = new HashSet<>(Set.of(root));
        final Deque<ResolvedComponentResult> left = new ArrayDeque<>(seen);
        while (!left.isEmpty()) {
            final ResolvedComponentResult component = left.pop();
            if (component.getId() instanceof final ModuleComponentIdentifier id) {
                libraries.add(id.getGroup() + ":" + id.getModule() + ":" + id.getVersion());
            }
            for (final DependencyResult dependency : component.getDependencies()) {
                if (dependency instanceof final ResolvedDependencyResult resolved && seen.add(resolved.getSelected())) {
                    left.push(resolved.getSelected());
                }
            }
        }
        return libraries;
    }
}
