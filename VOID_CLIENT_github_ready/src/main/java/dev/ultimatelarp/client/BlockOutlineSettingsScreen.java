package dev.ultimatelarp.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Configuration and design preview for the additive Block Outline specification.
 * The world-space renderer is deliberately not advertised as implemented yet. */
public final class BlockOutlineSettingsScreen extends Screen {
    private static final String MODULE = "ultimate_larp_block_outline";
    private final ModuleRuntime runtime;
    private final Screen parent;
    private EditBox outlineColor, faceColor, dotColor, arcColor;
    private String message = "Editor preview only — world rendering is still in development.";
    private boolean edgeFrame, topFace, dotGrid, diamond, faceGlass, centerArcs;

    public BlockOutlineSettingsScreen(ModuleRuntime runtime, Screen parent) {
        super(Component.literal("Block Outline settings"));
        this.runtime = runtime;
        this.parent = parent;
    }

    @Override protected void init() {
        int left = (width - 430) / 2;
        int top = Math.max(18, (height - 300) / 2);
        ModuleDefinition module = module();
        outlineColor = field(left + 150, top + 52, "outline_color", "#B45CFF");
        faceColor = field(left + 150, top + 82, "face_color", "#A64DFF");
        dotColor = field(left + 150, top + 112, "dot_color", "#B45CFF");
        arcColor = field(left + 150, top + 142, "arc_color", "#FFFFFF");
        edgeFrame = bool(module, "edge_frame", true);
        topFace = bool(module, "top_face", true);
        dotGrid = bool(module, "dot_grid", true);
        diamond = bool(module, "diamond_perimeter", false);
        faceGlass = bool(module, "glass_face", true);
        centerArcs = bool(module, "center_arcs", true);
        addRenderableWidget(toggle(left + 18, top + 184, "3D edge frame", "edge_frame", edgeFrame));
        addRenderableWidget(toggle(left + 150, top + 184, "Top-face tint", "top_face", topFace));
        addRenderableWidget(toggle(left + 282, top + 184, "Dot grid", "dot_grid", dotGrid));
        addRenderableWidget(toggle(left + 18, top + 210, "Ground diamond", "diamond_perimeter", diamond));
        addRenderableWidget(toggle(left + 150, top + 210, "Glass face", "glass_face", faceGlass));
        addRenderableWidget(toggle(left + 282, top + 210, "Center arcs", "center_arcs", centerArcs));
        addRenderableWidget(Button.builder(Component.literal("Save colors"), b -> saveColors())
                .bounds(left + 18, top + 258, 112, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> reset())
                .bounds(left + 146, top + 258, 82, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> minecraft.gui.setScreen(parent))
                .bounds(left + 244, top + 258, 82, 22).build());
    }

    private EditBox field(int x, int y, String key, String fallback) {
        EditBox box = new EditBox(font, x, y, 150, 20, Component.literal(key));
        box.setValue(runtime.setting(module(), key, fallback));
        addRenderableWidget(box);
        return box;
    }

    private Button toggle(int x, int y, String label, String key, boolean initial) {
        return Button.builder(Component.literal(label + ": " + (initial ? "ON" : "OFF")), b -> {
            boolean next = !Boolean.parseBoolean(runtime.setting(module(), key, Boolean.toString(initial)));
            runtime.setSetting(module(), key, Boolean.toString(next));
            b.setMessage(Component.literal(label + ": " + (next ? "ON" : "OFF")));
        }).bounds(x, y, 124, 20).build();
    }

    private boolean bool(ModuleDefinition module, String key, boolean fallback) {
        return Boolean.parseBoolean(runtime.setting(module, key, Boolean.toString(fallback)));
    }

    private ModuleDefinition module() {
        return runtime.modules().stream().filter(m -> m.id().equals(MODULE)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Block Outline catalogue entry missing"));
    }

    private void saveColors() {
        if (!valid(outlineColor.getValue()) || !valid(faceColor.getValue())
                || !valid(dotColor.getValue()) || !valid(arcColor.getValue())) {
            message = "Each color must be a 6-digit HEX value.";
            return;
        }
        runtime.setSetting(module(), "outline_color", hex(outlineColor.getValue()));
        runtime.setSetting(module(), "face_color", hex(faceColor.getValue()));
        runtime.setSetting(module(), "dot_color", hex(dotColor.getValue()));
        runtime.setSetting(module(), "arc_color", hex(arcColor.getValue()));
        message = "Colors saved for this edition.";
    }

    private boolean valid(String value) { return value != null && value.trim().matches("#?[0-9a-fA-F]{6}"); }
    private String hex(String value) { return "#" + value.trim().replace("#", "").toUpperCase(java.util.Locale.ROOT); }

    private void reset() {
        outlineColor.setValue("#B45CFF"); faceColor.setValue("#A64DFF");
        dotColor.setValue("#B45CFF"); arcColor.setValue("#FFFFFF");
        message = "Default colors loaded; press Save colors.";
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int left = (width - 430) / 2, top = Math.max(18, (height - 300) / 2);
        g.fill(left, top, left + 430, top + 294, 0xEE100B1B);
        g.fill(left, top, left + 430, top + 3, 0xFFB45CFF);
        g.text(font, "BLOCK OUTLINE EDITOR", left + 18, top + 14, 0xFFFFFFFF, false);
        g.text(font, "Outline HEX", left + 18, top + 57, 0xFFCBB7DF, false);
        g.text(font, "Face HEX", left + 18, top + 87, 0xFFCBB7DF, false);
        g.text(font, "Dot HEX", left + 18, top + 117, 0xFFCBB7DF, false);
        g.text(font, "Arc HEX", left + 18, top + 147, 0xFFCBB7DF, false);
        drawPreview(g, left + 355, top + 106);
        g.text(font, message, left + 18, top + 282, 0xFFD18BFF, false);
    }

    private void drawPreview(GuiGraphicsExtractor g, int cx, int cy) {
        int purple = color(outlineColor.getValue(), 0xFFB45CFF);
        int white = color(arcColor.getValue(), 0xFFFFFFFF);
        // Face brackets and a compact center-out dot / three-arc / three-arc motif.
        g.fill(cx - 42, cy - 34, cx - 38, cy - 18, purple); g.fill(cx - 42, cy - 34, cx - 26, cy - 30, purple);
        g.fill(cx + 38, cy - 34, cx + 42, cy - 18, purple); g.fill(cx + 26, cy - 34, cx + 42, cy - 30, purple);
        g.fill(cx - 42, cy + 18, cx - 38, cy + 34, purple); g.fill(cx - 42, cy + 30, cx - 26, cy + 34, purple);
        g.fill(cx + 38, cy + 18, cx + 42, cy + 34, purple); g.fill(cx + 26, cy + 30, cx + 42, cy + 34, purple);
        g.fill(cx - 2, cy - 2, cx + 3, cy + 3, purple);
        if (centerArcs) {
            arc(g, cx, cy, 12, purple, 0); arc(g, cx, cy, 12, purple, 120); arc(g, cx, cy, 12, purple, 240);
            arc(g, cx, cy, 19, white, 60); arc(g, cx, cy, 19, white, 180); arc(g, cx, cy, 19, white, 300);
        }
        g.text(font, "PREVIEW", cx - 22, cy + 48, 0xFFCBB7DF, false);
    }

    private void arc(GuiGraphicsExtractor g, int cx, int cy, int radius, int color, int start) {
        for (int step = 0; step <= 22; step++) {
            double angle = Math.toRadians(start + step * 1.65);
            int x = cx + (int) Math.round(Math.cos(angle) * radius);
            int y = cy + (int) Math.round(Math.sin(angle) * radius);
            g.fill(x, y, x + 2, y + 2, color);
        }
    }

    private int color(String raw, int fallback) {
        try { return 0xFF000000 | Integer.parseInt(raw.trim().replace("#", ""), 16); }
        catch (RuntimeException ignored) { return fallback; }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
