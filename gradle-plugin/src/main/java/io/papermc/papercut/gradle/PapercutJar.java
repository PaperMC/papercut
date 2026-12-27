package io.papermc.papercut.gradle;

import java.util.List;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.UntrackedTask;

/** One of Minecraft's jars. */
@UntrackedTask(because = "Only papercut knows if anything changed")
public abstract class PapercutJar extends PapercutTask {
    /** Called by Gradle. Use {@code tasks.register}. */
    public PapercutJar() {
    }

    /** {@return {@code server-jar} for Mojang's server jar with its libraries inside, or {@code minecraft-jar} for Minecraft on its own} */
    @Input
    public abstract Property<String> getCommand();

    /** {@return the jar} */
    @OutputFile
    public abstract RegularFileProperty getOutput();

    @Override
    protected List<String> getArguments() {
        return List.of(this.getCommand().get(), "--output", this.getOutput().get().getAsFile().getAbsolutePath());
    }
}
