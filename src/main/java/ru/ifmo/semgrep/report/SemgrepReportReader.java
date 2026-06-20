package ru.ifmo.semgrep.report;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.gradle.api.GradleException;
import ru.ifmo.semgrep.schema.SemgrepOutput;

import java.io.File;
import java.io.IOException;

public final class SemgrepReportReader {

    private final ObjectMapper mapper;

    public SemgrepReportReader() {
        this(new ObjectMapper(new JsonFactory()));
    }

    public SemgrepReportReader(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public SemgrepOutput read(File reportFile) {
        try {
            return mapper.readValue(reportFile, SemgrepOutput.class);
        } catch (IOException e) {
            throw new GradleException("Failed to read Semgrep report JSON: " + reportFile, e);
        }
    }

    public ObjectMapper mapper() {
        return mapper;
    }
}

