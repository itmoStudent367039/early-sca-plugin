package ru.ifmo.semgrep.mapping;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.jetbrains.annotations.Nullable;
import ru.ifmo.semgrep.domain.VulnerabilityFinding;
import ru.ifmo.semgrep.report.SemgrepMetadataExtractor;
import ru.ifmo.semgrep.schema.CliMatch;
import ru.ifmo.semgrep.schema.DependencyMatch;
import ru.ifmo.semgrep.schema.FoundDependency;
import ru.ifmo.semgrep.schema.ScaMatch;

public final class SemgrepFindingMapper {

    private final ObjectMapper mapper;
    private final SemgrepMetadataExtractor metadataExtractor;

    public SemgrepFindingMapper(ObjectMapper mapper, SemgrepMetadataExtractor metadataExtractor) {
        this.mapper = mapper;
        this.metadataExtractor = metadataExtractor;
    }

    public VulnerabilityFinding map(CliMatch match) {
        var extra = match.getExtra();
        var scaInfo = extra.getScaInfo();
        var metadata = mapper.valueToTree(extra.getMetadata());
        var dependencyInfo = getFoundDependency(scaInfo);

        var id = metadataExtractor.vulnerabilityId(metadata)
                .orElseGet(match::getCheckId);
        var fixVersions = metadataExtractor.extractFixVersions(metadata);
        var module = dependencyInfo == null || dependencyInfo.getPackage() == null ? "<unknown>" : dependencyInfo.getPackage();
        var version = dependencyInfo == null || dependencyInfo.getVersion() == null ? "<unknown>" : dependencyInfo.getVersion();
        var transitivity = dependencyInfo == null || dependencyInfo.getTransitivity() == null ? "<unknown>" : dependencyInfo.getTransitivity().toString();
        var severity = extra.getSeverity() == null ? "<unknown>" : extra.getSeverity().toString();

        return new VulnerabilityFinding(
                id,
                severity,
                module,
                version,
                transitivity,
                scaInfo.getReachabilityRule(),
                scaInfo.getReachable(),
                fixVersions
        );
    }

    @Nullable
    private FoundDependency getFoundDependency(ScaMatch scaInfo) {
        DependencyMatch dm = scaInfo.getDependencyMatch();
        return dm == null ? null : dm.getFoundDependency();
    }
}

