package ru.ifmo.semgrep.classification;

import ru.ifmo.semgrep.domain.FindingCategory;
import ru.ifmo.semgrep.domain.VulnerabilityFinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.Objects.isNull;
import static java.util.stream.Collectors.groupingBy;
import static ru.ifmo.semgrep.domain.FindingCategory.REACHABLE;
import static ru.ifmo.semgrep.domain.FindingCategory.UNDETERMINED;

public final class FindingClassifier {

    private final FindingClassificationPolicy policy;

    public FindingClassifier(FindingClassificationPolicy policy) {
        this.policy = policy;
    }

    public ClassificationResult classify(List<VulnerabilityFinding> findings, Boolean enableReachableFiltration) {
        Map<String, List<VulnerabilityFinding>> vulnerabilitiesById = findings.stream()
                .filter(this::filterInvalidVulnerabilityId)
                .collect(groupingBy(VulnerabilityFinding::id));

        List<VulnerabilityFinding> reachable = new ArrayList<>();
        List<VulnerabilityFinding> undetermined = new ArrayList<>();

        for (var entry : vulnerabilitiesById.entrySet()) {
            var group = entry.getValue();
            var vulnerabilityFinding = getRelevantVulnerabilityOrNull(group, enableReachableFiltration);
            if (isNull(vulnerabilityFinding)) {
                continue;
            }
            var vulnerabilityStatus = policy.classify(vulnerabilityFinding, enableReachableFiltration);
            if (vulnerabilityStatus == REACHABLE) {
                reachable.add(vulnerabilityFinding);
            } else if (vulnerabilityStatus == UNDETERMINED) {
                undetermined.add(vulnerabilityFinding);
            }
        }

        return new ClassificationResult(
                reachable,
                undetermined
        );
    }

    private boolean filterInvalidVulnerabilityId(VulnerabilityFinding vulnerabilityFinding) {
        var key = vulnerabilityFinding.id();
        return key != null && !key.isBlank();
    }

    private VulnerabilityFinding getRelevantVulnerabilityOrNull(List<VulnerabilityFinding> group,
                                                                Boolean enableReachableFiltration) {
        VulnerabilityFinding lastUndetermined = null;
        for (VulnerabilityFinding f : group) {
            FindingCategory cat = policy.classify(f, enableReachableFiltration);
            if (cat == REACHABLE) {
                return f;
            }
            if (cat == UNDETERMINED) {
                lastUndetermined = f;
            }
        }
        return lastUndetermined;
    }
}

