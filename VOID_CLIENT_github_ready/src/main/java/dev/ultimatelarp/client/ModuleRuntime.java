package dev.ultimatelarp.client;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Runtime registry: catalogue availability, live toggle state and persistence. */
public final class ModuleRuntime {
    private static final Set<String> IMPLEMENTED_MODULES = Set.of(
            "nova_fullbright", "bunny_fullbright",
            "bunny_coordinates", "bunny_biome", "bunny_clock",
            "bunny_world_clock", "bunny_memory", "bunny_fps_counter",
            "nova_performance",
            "nova_crosshair", "bunny_crosshair", "ultimate_larp_custom_crosshair",
            "nova_cooldown_timer", "bunny_cooldowns",
            "nova_critical_health", "nova_attack_indicator",
            "nova_item_counter", "bunny_item_counter", "bunny_ping",
            "void_atmosphere"
    );
    private final ModuleRegistry registry;
    private final ModuleStateStore store;
    private final List<Consumer<ModuleDefinition>> listeners = new CopyOnWriteArrayList<>();

    public ModuleRuntime(ModuleRegistry registry, ModuleStateStore store) {
        this.registry = registry;
        this.store = store;
    }

    public Edition edition() { return registry.edition(); }
    public List<ModuleDefinition> modules() { return registry.all(); }
    public boolean isImplemented(ModuleDefinition module) {
        return IMPLEMENTED_MODULES.contains(module.id());
    }

    public boolean isEnabled(ModuleDefinition module) {
        return isImplemented(module) && store.isEnabled(module.id());
    }

    public boolean isEnabled(String moduleId) {
        return IMPLEMENTED_MODULES.contains(moduleId)
                && registry.find(moduleId).map(module -> store.isEnabled(module.id())).orElse(false);
    }

    public void setEnabled(ModuleDefinition module, boolean enabled) {
        if (!isImplemented(module)) {
            throw new UnsupportedOperationException("Module behavior is not implemented yet: " + module.name());
        }
        if (registry.find(module.id()).isEmpty()) {
            throw new IllegalArgumentException("Module is not available in " + edition() + ": " + module.id());
        }
        store.setEnabled(module.id(), enabled);
        persist();
        listeners.forEach(listener -> listener.accept(module));
    }

    public void toggle(ModuleDefinition module) { setEnabled(module, !isEnabled(module)); }

    public String setting(ModuleDefinition module, String key, String fallback) {
        return store.getSetting(module.id(), key, fallback);
    }

    public void setSetting(ModuleDefinition module, String key, String value) {
        store.setSetting(module.id(), key.toLowerCase(Locale.ROOT), value);
        persist();
    }

    public void addListener(Consumer<ModuleDefinition> listener) { listeners.add(listener); }

    private void persist() {
        try { store.save(); }
        catch (IOException exception) {
            throw new IllegalStateException("Could not save VOID CLIENT settings", exception);
        }
    }
}
