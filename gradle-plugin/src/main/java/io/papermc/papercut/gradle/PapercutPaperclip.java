package io.papermc.papercut.gradle;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Properties;
import javax.inject.Inject;
import org.gradle.api.file.Directory;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.ProjectLayout;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Provider;
import org.gradle.api.provider.ProviderFactory;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.work.DisableCachingByDefault;

/** Makes a Paperclip from a bundler jar. Unlike the others, everything it depends on is known. */
@DisableCachingByDefault(because = "Making it again is about as fast as downloading it")
public abstract class PapercutPaperclip extends PapercutTask {
    /** Called by Gradle. Use {@code tasks.register}. */
    public PapercutPaperclip() {
    }

    /** {@return the jar to make a Paperclip from} */
    @Classpath
    public abstract RegularFileProperty getBundlerJar();

    /** {@return the files with the Minecraft version and the papercut that runs, which can be a local build} */
    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    protected FileCollection getVersions() {
        return this.getLayout().files(
            this.getFolder().file("papercut.lock"),
            this.getFolder().file("papercut/wrapper/papercut-wrapper.properties"),
            this.getProviders().environmentVariable("PAPERCUT_BINARY").orElse(this.getLocalBinary()).map(List::of).orElse(List.of())
        );
    }

    private Provider<String> getLocalBinary() {
        final Directory folder = this.getFolder().get();
        return this.getProviders().fileContents(folder.file("papercut/wrapper/papercut-wrapper.local.properties")).getAsText().map(text -> {
            final Properties properties = new Properties();
            try {
                properties.load(new StringReader(text));
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
            final String binary = properties.getProperty("binary");
            return binary == null ? null : folder.file(binary).getAsFile().getPath();
        });
    }

    /** {@return what reads environment variables and files} */
    @Inject
    protected abstract ProviderFactory getProviders();

    /** {@return what makes collections of files} */
    @Inject
    protected abstract ProjectLayout getLayout();

    /** {@return the Paperclip} */
    @OutputFile
    public abstract RegularFileProperty getOutput();

    @Override
    protected List<String> getArguments() {
        return List.of(
            "paperclip",
            "--bundler", this.getBundlerJar().get().getAsFile().getAbsolutePath(),
            "--output", this.getOutput().get().getAsFile().getAbsolutePath()
        );
    }
}
