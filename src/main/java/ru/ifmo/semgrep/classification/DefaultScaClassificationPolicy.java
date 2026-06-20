package ru.ifmo.semgrep.classification;

import ru.ifmo.semgrep.domain.FindingCategory;
import ru.ifmo.semgrep.domain.VulnerabilityFinding;

import static java.lang.Boolean.TRUE;
import static ru.ifmo.semgrep.domain.FindingCategory.*;

public final class DefaultScaClassificationPolicy implements FindingClassificationPolicy {

    @Override
    public FindingCategory classify(VulnerabilityFinding finding, Boolean enableReachableFiltration) {
        if (!enableReachableFiltration) {
            return UNDETERMINED;
        }
        boolean reachable = TRUE.equals(finding.reachabilityRule()) && TRUE.equals(finding.reachable());
        boolean undetermined = !TRUE.equals(finding.reachabilityRule());

        if (reachable) {
            return REACHABLE;
        }
        if (undetermined) {
            return UNDETERMINED;
        }
        return IGNORED;
    }
}

