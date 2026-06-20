package ru.ifmo.task;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;
import org.gradle.work.DisableCachingByDefault;
import org.jetbrains.annotations.NotNull;
import ru.ifmo.semgrep.classification.ClassificationResult;
import ru.ifmo.semgrep.di.SemgrepScaComponentsService;
import ru.ifmo.semgrep.domain.VulnerabilityFinding;
import ru.ifmo.semgrep.schema.CliMatch;
import ru.ifmo.semgrep.schema.SemgrepOutput;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static java.lang.String.join;
import static java.nio.file.Files.createDirectories;
import static java.nio.file.Files.writeString;
import static java.util.Collections.emptyList;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@DisableCachingByDefault
public abstract class ParseSemgrepScaReportTask extends DefaultTask {

    @Internal
    public abstract Property<SemgrepScaComponentsService> getComponents();

    @InputFile
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract RegularFileProperty getReportFile();

    @OutputFile
    public abstract RegularFileProperty getSummaryFile();

    @Input
    public abstract Property<Boolean> getFailOnFindings();

    @Input
    public abstract Property<Boolean> getEnableReachableFiltration();

    @TaskAction
    public void parse() {
        var components = getComponents().get();
        var semgrepReportFile = getSemgrepReportFile();
        var semgrepOutput = components.reader().read(semgrepReportFile);
        var semgrepResults = getSemgrepResults(semgrepOutput);
        var semgrepFindings = getSemgrepFindings(semgrepResults, components);
        var classification = components.classifier().classify(semgrepFindings, getEnableReachableFiltration().get());
        var resultReportText = components.renderer().render(classification);

        getLogger().lifecycle(join("\n", resultReportText));
        writeSummary(resultReportText);

        failIfHasVulnerabilitiesFindings(classification);
    }

    @NotNull
    private File getSemgrepReportFile() {
        var report = getReportFile().get().getAsFile();
        if (!report.isFile()) {
            throw new GradleException("Semgrep SCA report not found: " + report);
        }
        return report;
    }

    @NotNull
    private List<VulnerabilityFinding> getSemgrepFindings(List<CliMatch> semgrepResults,
                                                          SemgrepScaComponentsService components) {
        return semgrepResults.stream()
                .filter(cliMatch ->
                        nonNull(cliMatch.getExtra()) && nonNull(cliMatch.getExtra().getScaInfo())
                )
                .map(components.mapper()::map)
                .toList();
    }

    private List<CliMatch> getSemgrepResults(SemgrepOutput output) {
        if (isNull(output.getResults())) {
            return emptyList();
        }
        return output.getResults();
    }

    private void writeSummary(List<String> lines) {
        var out = getSummaryFile().get().getAsFile();
        try {
            createDirectories(out.toPath().getParent());
            writeString(out.toPath(), join("\n", lines) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new GradleException("Failed to write Semgrep SCA summary: " + out, e);
        }
    }

    private void failIfHasVulnerabilitiesFindings(ClassificationResult classification) {
        boolean hasFindings = !classification.reachable().isEmpty() || !classification.undetermined().isEmpty();
        if (hasFindings && Boolean.TRUE.equals(getFailOnFindings().get())) {
            throw new GradleException("Semgrep SCA vulnerabilities detected (reachable=" + classification.reachable().size()
                    + ", undetermined=" + classification.undetermined().size() + ")");
        }
    }
}

