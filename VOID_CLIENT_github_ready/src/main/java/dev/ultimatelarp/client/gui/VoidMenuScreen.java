package dev.ultimatelarp.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ultimatelarp.client.ModuleDefinition;
import dev.ultimatelarp.client.ModuleRuntime;
import dev.ultimatelarp.client.ModuleSettingsScreen;
import dev.ultimatelarp.client.fx.Emotes;
import dev.ultimatelarp.client.fx.Mesh;
import dev.ultimatelarp.client.fx.VoidSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** VOID menu: sidebar tabs, searchable cards and a live preview of your own character. */
public final class VoidMenuScreen extends Screen {
    private static final String[] TABS = {"Cosmetics", "Knives", "Effects", "Style", "Emotes", "Modules"};
    private static final int PANEL = 0xF20C0A12, SIDE = 0xFF100D18, CARD = 0xFF17131F, HOVER = 0xFF211B2E;
    private static final int TEXT = 0xFFF5F3FA, MUTED = 0xFF8D86A0, ROW = 30;
    private static float previewTurn;
    private static String tab = "Cosmetics";

    private record Card(String title, String hint, String value, boolean on, Runnable left, Runnable right) {}

    private final ModuleRuntime runtime;
    private final Screen parent;
    private final long opened = System.nanoTime();
    private EditBox search;
    private int scroll;
    private boolean dragging;
    private int left, top, panelW, panelH, listX, listW, previewW;

    public VoidMenuScreen(ModuleRuntime runtime, Screen parent) {
        super(Component.literal("VOID CLIENT"));
        this.runtime = runtime;
        this.parent = parent;
    }

    /** Extra yaw for the preview model; zero whenever the menu is closed. */
    public static float previewTurn() { return previewTurn; }

    private void layout() {
        panelW = Math.min(520, width - 16);
        panelH = Math.min(300, height - 16);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
        previewW = panelW >= 400 ? 130 : 0;
        listX = left + 98;
        listW = panelW - 106 - previewW;
    }

    @Override
    protected void init() {
        layout();
        String previous = search == null ? "" : search.getValue();
        search = new EditBox(font, listX, top + 10, listW, 18, Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        search.setValue(previous);
        search.setResponder(value -> scroll = 0);
        addRenderableWidget(search);
    }

    private List<Card> cards() {
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        List<Card> cards = new ArrayList<>();
        for (VoidSettings.Option option : VoidSettings.options()) {
            if (query.isEmpty() ? !option.tab().equals(tab) : !matches(query, option.title(), option.hint(), option.tab())) continue;
            String value = VoidSettings.get(option.key());
            cards.add(new Card(option.title(), option.hint(), value, !value.equals("Off"),
                    () -> VoidSettings.cycle(option.key(), 1), () -> VoidSettings.cycle(option.key(), -1)));
        }
        for (String emote : Emotes.NAMES) {
            if (query.isEmpty() ? !tab.equals("Emotes") : !matches(query, emote, "emote", "Emotes")) continue;
            boolean playing = emote.equals(Emotes.active());
            cards.add(new Card(emote, "Click to play, G opens the wheel", playing ? "Playing" : "Play", playing,
                    () -> Emotes.play(emote), Emotes::stop));
        }
        for (ModuleDefinition module : runtime.modules()) {
            if (!runtime.isImplemented(module)) continue;
            if (query.isEmpty() ? !tab.equals("Modules") : !matches(query, module.name(), module.category(), "Modules")) continue;
            boolean enabled = runtime.isEnabled(module);
            cards.add(new Card(module.name() + " (" + module.collection() + ")", "Right-click for settings",
                    enabled ? "On" : "Off", enabled, () -> runtime.toggle(module),
                    () -> minecraft.gui.setScreen(new ModuleSettingsScreen(runtime, module, this))));
        }
        return cards;
    }

    private static boolean matches(String query, String... texts) {
        for (String text : texts) if (text.toLowerCase(Locale.ROOT).contains(query)) return true;
        return false;
    }

    private int listTop() { return top + 36; }
    private int rows() { return Math.max(1, (panelH - 44) / ROW); }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        layout();
        int accent = VoidSettings.accent();
        double age = Math.min(1, (System.nanoTime() - opened) / 2.2e8);
        int slide = (int) Math.round(Math.pow(1 - age, 3) * 14);

        Ui.round(g, left - 1, top - 1 + slide, panelW + 2, panelH + 2, 9, Mesh.alpha(accent, 90));
        Ui.round(g, left, top + slide, panelW, panelH, 8, PANEL);
        Ui.round(g, left + 4, top + 4 + slide, 88, panelH - 8, 6, SIDE);
        g.text(font, "VOID", left + 14, top + 14 + slide, accent, false);
        g.text(font, "CLIENT", left + 14 + font.width("VOID "), top + 14 + slide, TEXT, false);

        for (int i = 0; i < TABS.length; i++) {
            int y = top + 36 + i * 22 + slide;
            boolean selected = TABS[i].equals(tab) && search.getValue().isEmpty();
            if (selected || Ui.inside(mouseX, mouseY, left + 10, y, 76, 19)) {
                Ui.round(g, left + 10, y, 76, 19, 5, selected ? Mesh.alpha(accent, 70) : HOVER);
            }
            if (selected) g.fill(left + 10, y + 4, left + 12, y + 15, accent);
            g.text(font, TABS[i], left + 18, y + 6, selected ? TEXT : MUTED, false);
        }

        List<Card> cards = cards();
        scroll = Math.max(0, Math.min(scroll, cards.size() - rows()));
        for (int row = 0; row < rows() && scroll + row < cards.size(); row++) {
            Card card = cards.get(scroll + row);
            int y = listTop() + row * ROW + slide;
            boolean hover = Ui.inside(mouseX, mouseY, listX, y, listW, ROW - 3);
            Ui.round(g, listX, y, listW, ROW - 3, 6, hover ? HOVER : CARD);
            int valueW = Math.max(46, font.width(card.value()) + 14);
            int textW = listW - valueW - 22;
            g.text(font, font.plainSubstrByWidth(card.title(), textW), listX + 8, y + 4, TEXT, false);
            g.text(font, font.plainSubstrByWidth(card.hint(), textW), listX + 8, y + 15, MUTED, false);
            Ui.round(g, listX + listW - valueW - 6, y + 6, valueW, 15, 7, card.on() ? Mesh.alpha(accent, 200) : 0xFF2A2536);
            g.centeredText(font, card.value(), listX + listW - valueW / 2 - 6, y + 10, TEXT);
        }
        if (cards.isEmpty()) g.text(font, "Nothing matches", listX + 8, listTop() + 8, MUTED, false);

        if (previewW > 0) preview(g, slide, accent);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void preview(GuiGraphicsExtractor g, int slide, int accent) {
        int x = left + panelW - previewW - 2, y = top + 10 + slide, w = previewW - 6, h = panelH - 20;
        Ui.round(g, x, y, w, h, 6, SIDE);
        g.fillGradient(x + 2, y + h / 2, x + w - 2, y + h - 2, 0x00000000, Mesh.alpha(accent, 50));
        if (minecraft.player == null) {
            g.centeredText(font, "Join a world", x + w / 2, y + h / 2, MUTED);
            return;
        }
        // passing the centre as the mouse position keeps the model upright and facing forward
        InventoryScreen.extractEntityInInventoryFollowsMouse(g, x, y, x + w, y + h - 14, Math.min(62, h / 4),
                0.0625f, x + w / 2f, y + (h - 14) / 2f, minecraft.player);
        g.centeredText(font, "Drag to turn", x + w / 2, y + h - 12, MUTED);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        boolean primary = event.button() == InputConstants.MOUSE_BUTTON_LEFT;
        if (!primary && event.button() != InputConstants.MOUSE_BUTTON_RIGHT) return false;
        for (int i = 0; i < TABS.length; i++) {
            if (Ui.inside(mx, my, left + 10, top + 36 + i * 22, 76, 19)) {
                tab = TABS[i];
                search.setValue("");
                scroll = 0;
                return true;
            }
        }
        List<Card> cards = cards();
        for (int row = 0; row < rows() && scroll + row < cards.size(); row++) {
            if (Ui.inside(mx, my, listX, listTop() + row * ROW, listW, ROW - 3)) {
                Card card = cards.get(scroll + row);
                (primary ? card.left() : card.right()).run();
                return true;
            }
        }
        if (previewW > 0 && Ui.inside(mx, my, left + panelW - previewW - 2, top + 10, previewW - 6, panelH - 20)) {
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging) {
            previewTurn = (previewTurn + (float) dragX * 3) % 360;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (int) Math.signum(vertical));
        return true;
    }

    @Override
    public void removed() { previewTurn = 0; }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}
