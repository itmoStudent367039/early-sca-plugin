package ru.ifmo.semgrep.domain;

public record FixVersion(String module, String version) {

    @Override
    public String toString() {
        return module + ":" + version;
    }
}

