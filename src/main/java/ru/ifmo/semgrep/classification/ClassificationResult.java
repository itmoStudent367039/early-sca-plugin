package ru.ifmo.semgrep.classification;

import ru.ifmo.semgrep.domain.VulnerabilityFinding;

import java.util.List;

public record ClassificationResult(
        List<VulnerabilityFinding> reachable,
        List<VulnerabilityFinding> undetermined
) {
}

