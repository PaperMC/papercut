package io.papermc.papercut.gradle;

import java.nio.file.Path;
import java.util.List;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.process.ExecOperations;
import org.gradle.work.DisableCachingByDefault;

/** Asks papercut for something the build needs. It comes from papercut's store, so it's quick when nothing changed.
 * Each type has to be untracked itself, because Gradle doesn't inherit that. */
@DisableCachingByDefault(because = "Abstract super-class, not to be instantiated directly")
public abstract class PapercutTask extends DefaultTask {
    /** Called by Gradle. Use {@code tasks.register}. */
    public PapercutTask() {
    }

    /** {@return the folder with {@code papercut.json}} */
    @Internal
    public abstract DirectoryProperty getFolder();

    /** {@return what starts papercut} */
    @Inject
    protected abstract ExecOperations getExec();

    /** {@return the command line for papercut, without the program} */
    @Internal
    protected abstract List<String> getArguments();

    /** Runs papercut in the folder, and fails if it does. */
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
