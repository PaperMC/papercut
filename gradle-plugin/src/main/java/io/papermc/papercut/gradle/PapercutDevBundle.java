package io.papermc.papercut.gradle;

import groovy.json.JsonOutput;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.UntrackedTask;

/** Makes a dev bundle, which userdev sets up a plugin's server from. */
@UntrackedTask(because = "Only papercut knows if mache's sources changed")
public abstract class PapercutDevBundle extends PapercutTask {
    /** The format papercut makes, for the published metadata. The same as in {@code dev_bundle.blood}. */
    public static final int FORMAT_VERSION = 9;

    /** Called by Gradle. Use {@code tasks.register}. */
    public PapercutDevBundle() {
    }

    /** {@return the server jar with its libraries inside} */
    @Classpath
    public abstract RegularFileProperty getBundlerJar();

    /** {@return the folders with the project's sources} */
    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileCollection getSources();

    /** {@return the coordinates of every library plugins compile against, with its exact version} */
    @Input
    public abstract ListProperty<String> getCompileLibraries();

    /** {@return the coordinates of every library the server runs with, with its exact version} */
    @Input
    public abstract ListProperty<String> getRuntimeLibraries();

    /** {@return the dev bundle} */
    @OutputFile
    public abstract RegularFileProperty getOutput();

    @Override
    protected List<String> getArguments() {
        final List<String> arguments = new ArrayList<>(List.of(
            "dev-bundle",
            "--bundler", this.getBundlerJar().get().getAsFile().getAbsolutePath(),
            "--libraries", this.writeLibraries().toString(),
            "--output", this.getOutput().get().getAsFile().getAbsolutePath()
        ));
        for (final File folder : this.getSources()) {
            if (folder.exists()) {
                arguments.addAll(List.of("--source", folder.getAbsolutePath()));
            }
        }
        return arguments;
    }

    /** In a file, because there are too many for a command line on Windows. */
    private Path writeLibraries() {
        final Path file = this.getTemporaryDir().toPath().resolve("libraries.json");
        final var libraries = Map.of("compile", this.getCompileLibraries().get(), "runtime", this.getRuntimeLibraries().get());
        try {
            return Files.writeString(file, JsonOutput.toJson(libraries));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
