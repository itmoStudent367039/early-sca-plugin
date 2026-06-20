package ru.ifmo.semgrep.report;

import com.fasterxml.jackson.databind.JsonNode;
import ru.ifmo.semgrep.domain.FixVersion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.Objects.isNull;
import static java.util.Optional.empty;

public final class SemgrepMetadataExtractor {

    private static final String CVE_FIELD = "cve";
    private static final String FIX_VERSIONS_FIELD = "sca-fix-versions";

    public Optional<String> vulnerabilityId(JsonNode metadata) {
        if (isMissing(metadata)) return empty();

        var cve = metadata.get(CVE_FIELD);
        if (isMissing(cve)) return empty();

        if (cve.isTextual()) return toNonBlankTrimmed(cve.asText());
        if (!cve.isArray()) return empty();

        return extractCVE(cve);
    }

    public List<FixVersion> extractFixVersions(JsonNode metadata) {
        if (isMissing(metadata)) return emptyList();

        var fixVersionsArray = metadata.get(FIX_VERSIONS_FIELD);
        if (!isValidFixVersionsArray(fixVersionsArray)) return emptyList();

        List<FixVersion> result = new ArrayList<>();
        for (JsonNode fixVersionEntry : fixVersionsArray) {
            if (!fixVersionEntry.isObject()) {
                continue;
            }
            parseFixVersion(fixVersionEntry).ifPresent(result::add);
        }
        return result;
    }

    private boolean isValidFixVersionsArray(JsonNode node) {
        return !isMissing(node) && node.isArray();
    }

    private Optional<FixVersion> parseFixVersion(JsonNode objectNode) {
        var fieldIterator = objectNode.fieldNames();
        if (!fieldIterator.hasNext()) {
            return empty();
        }
        var module = fieldIterator.next();
        var versionNode = objectNode.get(module);
        if (isNull(versionNode) || !versionNode.isTextual()) {
            return empty();
        }
        return toNonBlankTrimmed(versionNode.asText())
                .map(version -> new FixVersion(module, version));
    }

    private boolean isMissing(JsonNode node) {
        return isNull(node) || node.isNull() || node.isMissingNode();
    }

    private Optional<String> extractCVE(JsonNode cve) {
        for (JsonNode element : cve) {
            if (isNull(element) || !element.isTextual()) {
                continue;
            }
            var id = toNonBlankTrimmed(element.asText());
            if (id.isPresent()) {
                return id;
            }
        }
        return empty();
    }

    private Optional<String> toNonBlankTrimmed(String value) {
        if (value == null) {
            return empty();
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? empty() : Optional.of(trimmed);
    }
}

