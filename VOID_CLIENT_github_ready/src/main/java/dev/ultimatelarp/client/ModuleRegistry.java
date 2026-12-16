package dev.ultimatelarp.client;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ModuleRegistry {
    private final Edition edition;
    private final Map<String, ModuleDefinition> modules;

    public ModuleRegistry(Edition edition, List<ModuleDefinition> catalogue) {
        this.edition = edition;
        Map<String, ModuleDefinition> accepted = new LinkedHashMap<>();
        for (ModuleDefinition module : catalogue) {
            if (module.isAvailableIn(edition)) {
                if (accepted.putIfAbsent(module.id(), module) != null) {
                    throw new IllegalArgumentException("Duplicate module ID: " + module.id());
                }
            }
        }
        this.modules = Map.copyOf(accepted);
    }

    public Edition edition() { return edition; }
    public List<ModuleDefinition> all() { return List.copyOf(modules.values()); }
    public Optional<ModuleDefinition> find(String id) { return Optional.ofNullable(modules.get(id)); }
    public long countForCollection(String collection) {
        return modules.values().stream().filter(m -> m.collection().equalsIgnoreCase(collection)).count();
    }
}
