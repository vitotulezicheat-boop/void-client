package dev.ultimatelarp.client;

import java.util.List;

/** Declarative, persistent settings metadata used by the shared module settings UI. */
public record ModuleSettingSpec(String key, String label, List<String> choices, String defaultValue) {
    public ModuleSettingSpec {
        choices = List.copyOf(choices);
    }
}
