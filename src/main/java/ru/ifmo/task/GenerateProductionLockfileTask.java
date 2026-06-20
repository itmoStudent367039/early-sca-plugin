package ru.ifmo.task;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.NamedDomainObjectSet;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;
import org.jetbrains.annotations.NotNull;
import ru.ifmo.config.SecurityExtension;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import static java.util.regex.Pattern.CASE_INSENSITIVE;
import static java.util.regex.Pattern.compile;

@DisableCachingByDefault
public abstract class GenerateProductionLockfileTask extends DefaultTask {

    @TaskAction
    public void generate() {
        if (hasNotWriteLocksStartParameter()) {
            throw new GradleException("Run with: --write-locks");
        }
        var extension = getProject().getExtensions()
                .getByType(SecurityExtension.class);
        var excludedConfigPatterns = compilePatterns(extension.getExcludedPatterns().getOrElse(List.of()));
        var selected = getProductionConfigurations(excludedConfigPatterns);
        if (selected.isEmpty()) {
            getLogger().warn("No resolvable configurations matched for locking.");
        }
        resolveDependencies(selected);
    }

    private boolean hasNotWriteLocksStartParameter() {
        return !getProject().getGradle()
                .getStartParameter()
                .isWriteDependencyLocks();
    }

    @NotNull
    private NamedDomainObjectSet<Configuration> getProductionConfigurations(List<Pattern> excludedConfigPatterns) {
        return getProject().getConfigurations().matching(config -> {
            if (!config.isCanBeResolved()) {
                return false;
            }
            return excludedConfigPatterns.stream()
                    .noneMatch(p -> p.matcher(config.getName()).find());
        });
    }

    private void resolveDependencies(NamedDomainObjectSet<Configuration> selected) {
        for (var cfg : selected) {
            try {
                cfg.getIncoming().getFiles().getFiles();
            } catch (Exception e) {
                throw new GradleException("Failed to resolve configuration: " + cfg.getName(), e);
            }
        }
    }

    private List<Pattern> compilePatterns(List<String> patterns) {
        return patterns.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(pattern -> !pattern.isEmpty())
                .map(pattern -> compile(pattern, CASE_INSENSITIVE))
                .toList();
    }
}
