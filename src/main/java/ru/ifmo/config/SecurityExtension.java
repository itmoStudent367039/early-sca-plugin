package ru.ifmo.config;


import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.ListProperty;

import javax.inject.Inject;

import static java.util.List.of;

public abstract class SecurityExtension {

    private final ListProperty<String> excludedPatterns;

    @Inject
    public SecurityExtension(ObjectFactory objects) {
        this.excludedPatterns = objects.listProperty(String.class);
        this.excludedPatterns.convention(of("^test", "^annotation"));
    }

    public ListProperty<String> getExcludedPatterns() {
        return excludedPatterns;
    }
}
