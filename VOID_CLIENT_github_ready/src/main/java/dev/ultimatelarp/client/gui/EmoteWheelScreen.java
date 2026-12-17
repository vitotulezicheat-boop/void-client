package dev.ultimatelarp.client.gui;

import dev.ultimatelarp.client.fx.Emotes;
import dev.ultimatelarp.client.fx.Mesh;
import dev.ultimatelarp.client.fx.VoidSettings;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Radial emote picker. */
public final class EmoteWheelScreen extends Screen {
    public EmoteWheelScreen() { super(Component.literal("Emotes")); }

    private int[] slot(int i) {
        double a = Math.PI * 2 * i / Emotes.NAMES.length - Math.PI / 2;
        int radius = Math.min(96, height / 2 - 30);
        return new int[]{(int) (width / 2 + Math.cos(a) * radius), (int) (height / 2 + Math.sin(a) * radius)};
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x55000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int accent = VoidSettings.accent();
        for (int i = 0; i < Emotes.NAMES.length; i++) {
            int[] p = slot(i);
            boolean hover = Ui.inside(mouseX, mouseY, p[0] - 30, p[1] - 13, 60, 26);
            Ui.round(g, p[0] - 30, p[1] - 13, 60, 26, 12, hover ? Mesh.alpha(accent, 230) : 0xE0141019);
            g.centeredText(font, Emotes.NAMES[i], p[0], p[1] - 4, 0xFFFFFFFF);
        }
        g.centeredText(font, "EMOTES", width / 2, height / 2 - 4, accent);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < Emotes.NAMES.length; i++) {
            int[] p = slot(i);
            if (!Ui.inside(event.x(), event.y(), p[0] - 30, p[1] - 13, 60, 26)) continue;
            Emotes.play(Emotes.NAMES[i]);
            // switch to third person so the emote is visible
            if (minecraft.options.getCameraType() == CameraType.FIRST_PERSON) {
                minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            }
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { minecraft.gui.setScreen(null); }
}
