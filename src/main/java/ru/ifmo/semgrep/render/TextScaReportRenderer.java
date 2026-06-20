package ru.ifmo.semgrep.render;

import ru.ifmo.semgrep.classification.ClassificationResult;
import ru.ifmo.semgrep.domain.VulnerabilityFinding;

import java.util.ArrayList;
import java.util.List;

import static java.lang.String.format;
import static java.util.stream.Collectors.joining;

public final class TextScaReportRenderer {

    public List<String> render(ClassificationResult result) {
        List<String> out = new ArrayList<>();
        renderSection(out, "Reachable vulnerabilities", result.reachable());
        out.add("");
        renderSection(out, "Undetermined vulnerabilities", result.undetermined());
        return out;
    }

    private void renderSection(List<String> out,
                               String title,
                               List<VulnerabilityFinding> findings) {
        out.add(format("%s — %d", title, findings.size()));
        out.add("");
        for (int i = 0; i < findings.size(); i++) {
            var vulnerabilityFinding = findings.get(i);
            out.add(format(
                    "%d) [%s] %s in %s",
                    i + 1,
                    vulnerabilityFinding.severity(),
                    vulnerabilityFinding.id(),
                    vulnerabilityFinding.dependencyDisplay()
            ));
            var fix = renderFixs(vulnerabilityFinding);
            out.add(format("> Fix: Upgrade to versions [%s]", fix));
            out.add("");
        }
    }

    private String renderFixs(VulnerabilityFinding vulnerabilityFinding) {
        return vulnerabilityFinding.fixVersions()
                .stream()
                .map(Object::toString)
                .collect(joining(", "));
    }
}

