package ru.ifmo.task;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;
import org.gradle.process.ExecOperations;
import org.gradle.work.DisableCachingByDefault;

import javax.inject.Inject;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.file.Files.*;

@DisableCachingByDefault
public abstract class InstallSemgrepTask extends DefaultTask {

    @Input
    public abstract Property<String> getSemgrepVersion();

    @Input
    public abstract Property<String> getPythonExecutable();

    @OutputDirectory
    public abstract DirectoryProperty getVenvDir();

    @OutputFile
    public abstract RegularFileProperty getMarkerFile();

    @Inject
    protected abstract ExecOperations getExecOperations();

    @Internal
    public File getVenvPythonFile() {
        return getVenvDir().file("bin/python").get().getAsFile();
    }

    @Internal
    public File getSemgrepExecutableFile() {
        return getVenvDir().file("bin/semgrep").get().getAsFile();
    }

    @TaskAction
    public void install() {
        var venvPython = getVenvPythonFile().toPath();
        ensureVenvExists(venvPython);

        run(venvPython, "-m", "pip", "install", "--upgrade", "pip", "--quiet");
        run(venvPython, "-m", "pip", "install", "semgrep==" + getSemgrepVersion().get(), "--quiet");

        var semgrepExe = getSemgrepExecutableFile();
        if (!semgrepExe.isFile()) {
            throw new GradleException("Semgrep was not installed: expected executable at " + semgrepExe);
        }

        writeMarker(getMarkerFile().get().getAsFile().toPath());
    }

    private void ensureVenvExists(Path venvPython) {
        if (isRegularFile(venvPython)) {
            return;
        }
        var venvDir = getVenvDir().get().getAsFile().toPath();
        initVenv(venvDir);
        if (!isRegularFile(venvPython)) {
            throw new GradleException("Failed to create venv python at " + venvPython);
        }
    }

    private void initVenv(Path venvDir) {
        try {
            createDirectories(venvDir);
        } catch (IOException e) {
            throw new GradleException("Failed to create venv directory: " + venvDir, e);
        }
        getLogger().lifecycle("Creating Semgrep venv at {}", venvDir);
        run(getPythonExecutable().get(), "-m", "venv", venvDir.toString());
    }

    private void run(Path executable, String... args) {
        run(executable.toString(), args);
    }

    private void run(String executable, String... args) {
        getExecOperations().exec(spec -> {
            spec.setExecutable(executable);
            spec.args((Object[]) args);
        });
    }

    private void writeMarker(Path marker) {
        try {
            createDirectories(marker.getParent());
            var content = "semgrepVersion=" + getSemgrepVersion().get() + "\n";
            writeString(marker, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new GradleException("Failed to write marker file: " + marker, e);
        }
    }
}

