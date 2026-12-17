package dev.ultimatelarp.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Generic per-module settings editor. Values persist per edition and module. */
public final class ModuleSettingsScreen extends Screen {
    private static final int PANEL = 0xEE100B1B;
    private static final int PURPLE = 0xFFB45CFF;
    private static final int MUTED = 0xFFB7A9C7;
    private final ModuleRuntime runtime;
    private final ModuleDefinition module;
    private final Screen parent;
    private final List<ModuleSettingSpec> specs;

    public ModuleSettingsScreen(ModuleRuntime runtime, ModuleDefinition module, Screen parent) {
        super(Component.literal("VOID CLIENT · " + module.name()));
        this.runtime = runtime; this.module = module; this.parent = parent;
        this.specs = ModuleSettingsCatalog.forModule(module);
    }

    @Override protected void init() {
        clearWidgets();
        int panelWidth = Math.min(500, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(12, (height - 390) / 2);
        int rowY = top + 70;
        int maxRows = Math.max(1, Math.min(specs.size(), (height - 150) / 31));
        for (int i = 0; i < maxRows; i++) {
            ModuleSettingSpec spec = specs.get(i);
            int y = rowY + i * 31;
            addRenderableWidget(Button.builder(Component.literal(spec.label() + "  ·  " + value(spec)), b -> cycle(spec))
                    .bounds(left + 18, y, panelWidth - 36, 25).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Reset settings"), b -> reset())
                .bounds(left + 18, top + Math.min(350, height - top - 58), 130, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(left + panelWidth - 98, top + Math.min(350, height - top - 58), 80, 22).build());
    }

    private String value(ModuleSettingSpec spec) { return runtime.setting(module, spec.key(), spec.defaultValue()); }

    private void cycle(ModuleSettingSpec spec) {
        int current = spec.choices().indexOf(value(spec));
        String next = spec.choices().get((current + 1 + spec.choices().size()) % spec.choices().size());
        runtime.setSetting(module, spec.key(), next);
        rebuildWidgets();
    }

    private void reset() {
        for (ModuleSettingSpec spec : specs) runtime.setSetting(module, spec.key(), spec.defaultValue());
        rebuildWidgets();
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelWidth = Math.min(500, width - 24), panelHeight = Math.min(430, height - 24);
        int left = (width - panelWidth) / 2, top = (height - panelHeight) / 2;
        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 3, PURPLE);
        graphics.text(font, module.name() + " SETTINGS", left + 18, top + 18, 0xFFFFFFFF, false);
        graphics.text(font, runtime.edition().name() + "  ·  " + specs.size() + " CONFIGURABLE CONTROLS", left + 18, top + 38, MUTED, false);
        graphics.text(font, "Select a row to cycle its value. Settings save automatically.", left + 18, top + panelHeight - 22, MUTED, false);
    }

    @Override public void onClose() { minecraft.gui.setScreen(parent); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
