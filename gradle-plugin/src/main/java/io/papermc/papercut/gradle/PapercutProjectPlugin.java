package io.papermc.papercut.gradle;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.inject.Inject;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.jvm.toolchain.JavaLauncher;
import org.gradle.jvm.toolchain.JavaToolchainService;

/**
 * The project's side of papercut: tells it which JDK the project uses, and checks that the libraries it patches are the
 * ones that get used. paperweight and sculptor apply this to the project with Minecraft in it, so nobody has to do it
 * themselves.
 */
public abstract class PapercutProjectPlugin implements Plugin<Project> {
    /** Called by Gradle when a build applies the plugin. */
    public PapercutProjectPlugin() {
    }

    /** {@return what finds the project's JDK} */
    @Inject
    protected abstract JavaToolchainService getToolchains();

    @Override
    public void apply(final Project project) {
        project.afterEvaluate(this::writeJdk);
        project.getPlugins().withType(JavaPlugin.class, plugin -> checkLibraries(project));
    }

    private static void checkLibraries(final Project project) {
        final TaskProvider<CheckPatchedLibraries> check = project.getTasks().register("checkPatchedLibraries", CheckPatchedLibraries.class, task -> {
            task.setDescription("Checks that the libraries papercut patches are on the runtime classpath.");
            task.getPatched().set(PapercutLock.of(project).map(PapercutLock::patchedLibraries));
            task.getUsed().set(project.getConfigurations().named(JavaPlugin.RUNTIME_CLASSPATH_CONFIGURATION_NAME)
                .flatMap(classpath -> classpath.getIncoming().getResolutionResult().getRootComponent())
                .map(CheckPatchedLibraries::librariesOf));
        });
        project.getTasks().named(JavaPlugin.COMPILE_JAVA_TASK_NAME, task -> task.dependsOn(check));
    }

    /** Written while configuring, so it changes when the build does. */
    private void writeJdk(final Project project) {
        final Path root = Papercut.folder(project);
        final JavaPluginExtension java = project.getExtensions().findByType(JavaPluginExtension.class);
        if (java == null || root == null) {
            return;
        }
        final Path folder = root.resolve("papercut/local");
        final Path file = folder.resolve("jdk");
        try {
            final JavaLauncher launcher;
            try {
                launcher = this.getToolchains().launcherFor(java.getToolchain()).get();
            } catch (final GradleException e) {
                // Not every build needs the JDK, so a missing one isn't an error. The old path has to go, or papercut would keep using it.
                project.getLogger().info("Couldn't find the JDK for papercut", e);
                Files.deleteIfExists(file);
                return;
            }
            Files.createDirectories(folder);
            replace(folder.resolve(".gitignore"), "*\n");
            replace(file, launcher.getMetadata().getInstallationPath().getAsFile().getAbsolutePath() + "\n");
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** papercut can be reading it at the same time, so it's never half written. */
    private static void replace(final Path file, final String text) throws IOException {
        final Path next = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
        Files.writeString(next, text);
        Files.move(next, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}
