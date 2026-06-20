package ru.ifmo.task;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;
import org.gradle.process.ExecOperations;
import org.gradle.work.DisableCachingByDefault;

import javax.inject.Inject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

import static java.lang.String.format;
import static java.nio.file.Files.createDirectories;

@DisableCachingByDefault
public abstract class SemgrepCiTask extends DefaultTask {

    @Input
    public abstract Property<String> getSemgrepExecutable();

    @OutputFile
    public abstract RegularFileProperty getJsonOutputFile();

    @Inject
    protected abstract ExecOperations getExecOperations();

    @TaskAction
    public void runScan() {
        var out = getJsonOutputFile().get().getAsFile();
        createDirectoriesForReportFile(out);
        getExecOperations().exec(spec -> {
            spec.setExecutable(getSemgrepExecutable().get());
            spec.args(
                    "ci",
                    "--supply-chain",
                    "-q",
                    "--json-output",
                    out.getAbsolutePath()
            );
            spec.setErrorOutput(new ByteArrayOutputStream());
            spec.setStandardOutput(new ByteArrayOutputStream());
        });

    }

    private void createDirectoriesForReportFile(File out) {
        try {
            createDirectories(out.toPath().getParent());
        } catch (IOException e) {
            throw new GradleException(
                    format("Failed to create output directory for Semgrep report: %s", out.getParentFile()),
                    e
            );
        }
    }
}

