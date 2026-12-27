package io.papermc.papercut.gradle;

import java.nio.file.Path;
import java.util.List;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.process.ExecOperations;

/** Asks papercut for something the build needs. It comes from papercut's store, so it's quick when nothing changed.
 * Each type has to be untracked itself, because Gradle doesn't inherit that. */
public abstract class PapercutTask extends DefaultTask {
    /** The folder with {@code papercut.json}. */
    @Internal
    public abstract DirectoryProperty getFolder();

    @Inject
    protected abstract ExecOperations getExec();

    @Internal
    protected abstract List<String> getArguments();

    @TaskAction
    public void run() {
        final Path folder = this.getFolder().get().getAsFile().toPath();
        this.getExec().exec(spec -> {
            spec.workingDir(folder);
            spec.executable(Papercut.wrapper(folder));
            spec.args(this.getArguments());
        });
    }
}
