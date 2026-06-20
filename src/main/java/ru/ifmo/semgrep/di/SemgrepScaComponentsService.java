package ru.ifmo.semgrep.di;

import org.gradle.api.services.BuildService;
import org.gradle.api.services.BuildServiceParameters;
import ru.ifmo.semgrep.classification.DefaultScaClassificationPolicy;
import ru.ifmo.semgrep.classification.FindingClassifier;
import ru.ifmo.semgrep.mapping.SemgrepFindingMapper;
import ru.ifmo.semgrep.render.TextScaReportRenderer;
import ru.ifmo.semgrep.report.SemgrepMetadataExtractor;
import ru.ifmo.semgrep.report.SemgrepReportReader;

import javax.inject.Inject;

public abstract class SemgrepScaComponentsService implements BuildService<BuildServiceParameters.None> {

    private final SemgrepReportReader reader;
    private final SemgrepFindingMapper mapper;
    private final FindingClassifier classifier;
    private final TextScaReportRenderer renderer;

    @Inject
    public SemgrepScaComponentsService() {
        this.reader = new SemgrepReportReader();
        var metadataExtractor = new SemgrepMetadataExtractor();
        this.mapper = new SemgrepFindingMapper(reader.mapper(), metadataExtractor);
        this.classifier = new FindingClassifier(new DefaultScaClassificationPolicy());
        this.renderer = new TextScaReportRenderer();
    }

    public SemgrepReportReader reader() {
        return reader;
    }

    public SemgrepFindingMapper mapper() {
        return mapper;
    }

    public FindingClassifier classifier() {
        return classifier;
    }

    public TextScaReportRenderer renderer() {
        return renderer;
    }
}

