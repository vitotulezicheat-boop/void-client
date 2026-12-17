package dev.ultimatelarp.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Dark-purple searchable module browser using the Minecraft 26.3 extraction GUI API. */
public final class ModuleScreen extends Screen {
    private static final int PANEL = 0xEE100B1B;
    private static final int PANEL_ALT = 0xF51B1029;
    private static final int PURPLE = 0xFFB45CFF;
    private static final int MUTED = 0xFFB7A9C7;
    private final ModuleRuntime runtime;
    private final Screen parent;
    private final Set<String> categories = new LinkedHashSet<>();
    private String selectedCategory = "All";
    private EditBox search;
    private int scroll;
    private List<ModuleDefinition> visible = List.of();

    public ModuleScreen(ModuleRuntime runtime, Screen parent) {
        super(Component.literal("VOID CLIENT"));
        this.runtime = runtime;
        this.parent = parent;
        runtime.modules().stream().map(ModuleDefinition::category).sorted().forEach(categories::add);
    }

    @Override
    protected void init() {
        int left = Math.max(12, (width - 620) / 2);
        int top = Math.max(12, (height - 430) / 2);
        search = new EditBox(font, left + 18, top + 54, 270, 22, Component.literal("Search modules"));
        search.setHint(Component.literal("Search modules..."));
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("Crosshair"), button -> minecraft.gui.setScreen(new CrosshairSettingsScreen(runtime, this)))
                .bounds(left + 455, top + 54, 78, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Block Outline"), button -> minecraft.gui.setScreen(new BlockOutlineSettingsScreen(runtime, this)))
                .bounds(left + 340, top + 54, 108, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(left + 540, top + 54, 62, 22).build());
        refreshVisible();
    }

    private void refreshVisible() {
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        visible = runtime.modules().stream()
                .filter(module -> selectedCategory.equals("All") || module.category().equalsIgnoreCase(selectedCategory))
                .filter(module -> query.isEmpty() || module.name().toLowerCase(Locale.ROOT).contains(query)
                        || module.collection().toLowerCase(Locale.ROOT).contains(query)
                        || module.notes().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(ModuleDefinition::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
        scroll = Math.min(scroll, Math.max(0, visible.size() - rowsAvailable()));
    }

    private int rowsAvailable() { return Math.max(1, (Math.min(470, height - 24) - 154) / 27); }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelWidth = Math.min(620, width - 24);
        int panelHeight = Math.min(470, height - 24);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 3, PURPLE);
        graphics.text(font, "VOID CLIENT", left + 18, top + 16, 0xFFFFFFFF, false);
        graphics.text(font, runtime.edition().name() + "  /  " + runtime.modules().size() + " MODULES", left + 18, top + 32, MUTED, false);

        int categoryY = top + 88;
        List<String> tabs = new ArrayList<>();
        tabs.add("All");
        tabs.addAll(categories);
        int tabX = left + 18;
        for (String category : tabs) {
            int tabWidth = Math.max(42, font.width(category) + 16);
            if (tabX + tabWidth > left + panelWidth - 12) break;
            graphics.fill(tabX, categoryY, tabX + tabWidth, categoryY + 20,
                    selectedCategory.equals(category) ? 0xFF54277A : PANEL_ALT);
            graphics.centeredText(font, category, tabX + tabWidth / 2, categoryY + 6,
                    selectedCategory.equals(category) ? 0xFFFFFFFF : MUTED);
            tabX += tabWidth + 5;
        }

        int listTop = top + 116;
        for (int row = 0; row < rowsAvailable(); row++) {
            int index = scroll + row;
            if (index >= visible.size()) break;
            ModuleDefinition module = visible.get(index);
            int y = listTop + row * 27;
            boolean implemented = runtime.isImplemented(module);
            boolean enabled = runtime.isEnabled(module);
            graphics.fill(left + 16, y, left + panelWidth - 16, y + 24, enabled ? 0xFF2B183B : PANEL_ALT);
            graphics.text(font, module.name(), left + 26, y + 8, 0xFFFFFFFF, false);
            graphics.text(font, module.collection() + "  ·  " + module.kind(), left + 250, y + 8, MUTED, false);
            int toggleX = left + panelWidth - 90;
            if (implemented) {
                graphics.fill(toggleX, y + 4, toggleX + 64, y + 20, enabled ? 0xFF7436A5 : 0xFF44384F);
                graphics.centeredText(font, enabled ? "ON" : "OFF", toggleX + 32, y + 8, 0xFFFFFFFF);
            } else {
                graphics.text(font, "CATALOGUED", toggleX - 2, y + 8, MUTED, false);
            }
        }
        graphics.text(font, "Left-click: toggle  ·  Right-click: settings  ·  CATALOGUED entries are read-only  ·  Scroll",
                left + 18, top + panelHeight - 22, MUTED, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) return false;
        int panelWidth = Math.min(620, width - 24);
        int panelHeight = Math.min(470, height - 24);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        int categoryY = top + 88;
        if (mouseY >= categoryY && mouseY <= categoryY + 20) {
            List<String> tabs = new ArrayList<>(); tabs.add("All"); tabs.addAll(categories);
            int x = left + 18;
            for (String category : tabs) {
                int w = Math.max(42, font.width(category) + 16);
                if (x + w > left + panelWidth - 12) break;
                if (mouseX >= x && mouseX <= x + w) {
                    selectedCategory = category; scroll = 0; refreshVisible(); return true;
                }
                x += w + 5;
            }
        }
        int listTop = top + 116;
        int row = (int) ((mouseY - listTop) / 27);
        if (mouseY >= listTop && row >= 0 && row < rowsAvailable()) {
            int index = scroll + row;
            if (index < visible.size()) {
                ModuleDefinition selected = visible.get(index);
                if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
                    minecraft.gui.setScreen(new ModuleSettingsScreen(runtime, selected, this));
                } else if (runtime.isImplemented(selected)) {
                    runtime.toggle(selected);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(Math.max(0, visible.size() - rowsAvailable()),
                scroll - (int) Math.signum(verticalAmount) * 3));
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (search != null) refreshVisible();
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
