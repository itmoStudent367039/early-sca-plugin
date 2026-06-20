package ru.ifmo.semgrep.classification;

import ru.ifmo.semgrep.domain.FindingCategory;
import ru.ifmo.semgrep.domain.VulnerabilityFinding;

public interface FindingClassificationPolicy {
    FindingCategory classify(VulnerabilityFinding finding, Boolean enableReachableFiltration);
}

