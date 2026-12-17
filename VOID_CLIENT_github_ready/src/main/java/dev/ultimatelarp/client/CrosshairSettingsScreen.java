package dev.ultimatelarp.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Persistent editor for the shared Nova/Bunny/custom crosshair renderer. */
public final class CrosshairSettingsScreen extends Screen {
    private static final String MODULE = "ultimate_larp_custom_crosshair";
    private final ModuleRuntime runtime;
    private final Screen parent;
    private EditBox color;
    private EditBox size;
    private EditBox gap;
    private EditBox thickness;
    private EditBox style;
    private String message = "Settings are saved separately for each edition.";

    public CrosshairSettingsScreen(ModuleRuntime runtime, Screen parent) {
        super(Component.literal("Crosshair settings"));
        this.runtime = runtime;
        this.parent = parent;
    }

    @Override protected void init() {
        int left = (width - 360) / 2;
        int top = Math.max(24, (height - 270) / 2);
        color = field(left + 130, top + 54, "color", "#F2D9FF");
        size = field(left + 130, top + 86, "size", "5");
        gap = field(left + 130, top + 118, "gap", "2");
        thickness = field(left + 130, top + 150, "thickness", "1");
        style = field(left + 130, top + 182, "style", "cross");
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save())
                .bounds(left + 130, top + 218, 92, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> reset())
                .bounds(left + 230, top + 218, 92, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> minecraft.gui.setScreen(parent))
                .bounds(left + 230, top + 248, 92, 22).build());
    }

    private EditBox field(int x, int y, String key, String fallback) {
        EditBox box = new EditBox(font, x, y, 190, 20, Component.literal(key));
        box.setValue(runtime.setting(moduleDefinition(), key, fallback));
        addRenderableWidget(box);
        return box;
    }

    private ModuleDefinition moduleDefinition() {
        return runtime.modules().stream().filter(m -> m.id().equals(MODULE)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Custom crosshair catalogue entry missing"));
    }

    private void save() {
        String hex = color.getValue().trim();
        if (!hex.matches("#?[0-9a-fA-F]{6}")) { message = "Color must be a 6-digit HEX value."; return; }
        int s = number(size.getValue(), 1, 20);
        int g = number(gap.getValue(), 0, 20);
        int t = number(thickness.getValue(), 1, 8);
        String selectedStyle = style.getValue().trim().toLowerCase(java.util.Locale.ROOT);
        if (s < 0 || g < 0 || t < 0 || !(selectedStyle.equals("cross") || selectedStyle.equals("dot") || selectedStyle.equals("circle"))) {
            message = "Use size 1-20, gap 0-20, thickness 1-8, style cross/dot/circle."; return;
        }
        runtime.setSetting(moduleDefinition(), "color", "#" + hex.replace("#", ""));
        runtime.setSetting(moduleDefinition(), "size", Integer.toString(s));
        runtime.setSetting(moduleDefinition(), "gap", Integer.toString(g));
        runtime.setSetting(moduleDefinition(), "thickness", Integer.toString(t));
        runtime.setSetting(moduleDefinition(), "style", selectedStyle);
        message = "Saved.";
    }

    private int number(String raw, int min, int max) {
        try { int n = Integer.parseInt(raw.trim()); return n >= min && n <= max ? n : -1; }
        catch (NumberFormatException ignored) { return -1; }
    }

    private void reset() {
        color.setValue("#F2D9FF"); size.setValue("5"); gap.setValue("2");
        thickness.setValue("1"); style.setValue("cross"); message = "Defaults loaded; press Save to persist.";
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int left = (width - 360) / 2; int top = Math.max(24, (height - 270) / 2);
        graphics.fill(left, top, left + 360, top + 282, 0xEE100B1B);
        graphics.fill(left, top, left + 360, top + 3, 0xFFB45CFF);
        graphics.text(font, "CROSSHAIR EDITOR", left + 18, top + 18, 0xFFFFFFFF, false);
        graphics.text(font, "Color HEX", left + 24, top + 60, 0xFFCBB7DF, false);
        graphics.text(font, "Size", left + 24, top + 92, 0xFFCBB7DF, false);
        graphics.text(font, "Gap", left + 24, top + 124, 0xFFCBB7DF, false);
        graphics.text(font, "Thickness", left + 24, top + 156, 0xFFCBB7DF, false);
        graphics.text(font, "Style", left + 24, top + 188, 0xFFCBB7DF, false);
        graphics.text(font, message, left + 24, top + 204, 0xFFD18BFF, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
