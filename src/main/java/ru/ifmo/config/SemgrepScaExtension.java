package ru.ifmo.config;

import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.Property;

import javax.inject.Inject;

public abstract class SemgrepScaExtension {

    private final Property<String> semgrepVersion;
    private final Property<String> pythonExecutable;
    private final Property<Boolean> failOnFindings;
    private final Property<Boolean> enableReachableFiltration;

    @Inject
    public SemgrepScaExtension(ObjectFactory objects) {
        this.semgrepVersion = objects.property(String.class).convention("1.75.0");
        this.pythonExecutable = objects.property(String.class).convention("python3");
        this.failOnFindings = objects.property(Boolean.class).convention(true);
        this.enableReachableFiltration = objects.property(Boolean.class).convention(true);
    }

    public Property<String> getSemgrepVersion() {
        return semgrepVersion;
    }

    public Property<String> getPythonExecutable() {
        return pythonExecutable;
    }

    public Property<Boolean> getFailOnFindings() {
        return failOnFindings;
    }

    public Property<Boolean> getEnableReachableFiltration() {
        return enableReachableFiltration;
    }
}

