package dev.ultimatelarp.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Real, lightweight HUD adapters shared by FULL and VISUALS.
 * Each row is independently controlled by its original catalogue module ID.
 */
public final class HudVisualAdapters {
    private static final int TEXT = 0xFFF5ECFF;
    private static final int MUTED = 0xFFCBB7DF;
    private static final int ACCENT = 0xFFD18BFF;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private HudVisualAdapters() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("ultimate_larp", "shared_hud"),
                HudVisualAdapters::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        ModuleRuntime runtime = ClientBootstrap.runtime();
        if (runtime == null || client.player == null || client.level == null || client.gui.hud.isHidden()) {
            return;
        }

        List<String> rows = new ArrayList<>();
        addIfEnabled(rows, runtime, "bunny_coordinates", () -> String.format(
                "XYZ  %.1f  %.1f  %.1f", client.player.getX(), client.player.getY(), client.player.getZ()));
        addIfEnabled(rows, runtime, "bunny_biome", () -> "BIOME  " + client.level.getBiome(client.player.blockPosition())
                .unwrapKey().map(key -> key.identifier().getPath().replace('_', ' ')).orElse("unknown"));
        addIfEnabled(rows, runtime, "bunny_clock", () -> "LOCAL  " + LocalTime.now().format(CLOCK));
        addIfEnabled(rows, runtime, "bunny_world_clock", () -> "WORLD  " + worldTime(client.level.getDefaultClockTime()));
        addIfEnabled(rows, runtime, "bunny_memory", () -> "MEMORY  " + memoryUsage());
        addIfEnabled(rows, runtime, "bunny_fps_counter", () -> "FPS  " + client.getFps());
        addIfEnabled(rows, runtime, "nova_performance", () -> "FPS  " + client.getFps());

        addIfEnabled(rows, runtime, "bunny_ping", () -> {
            var info = client.getConnection() == null ? null
                    : client.getConnection().getPlayerInfo(client.player.getUUID());
            return "PING  " + (info == null ? "--" : info.getLatency() + " ms");
        });
        addIfEnabled(rows, runtime, "nova_item_counter", () -> "ITEMS  " + selectedItemCount(client));
        addIfEnabled(rows, runtime, "bunny_item_counter", () -> "ITEMS  " + selectedItemCount(client));
        addIfEnabled(rows, runtime, "nova_attack_indicator", () -> "ATTACK  "
                + Math.round(client.player.getAttackStrengthScale(0.0F) * 100.0F) + "%");
        addIfEnabled(rows, runtime, "nova_cooldown_timer", () -> "COOLDOWN  "
                + Math.round((1.0F - client.player.getAttackStrengthScale(0.0F)) * 100.0F) + "% remaining");
        addIfEnabled(rows, runtime, "bunny_cooldowns", () -> "COOLDOWN  "
                + Math.round(client.player.getAttackStrengthScale(0.0F) * 100.0F) + "% ready");
        addIfEnabled(rows, runtime, "nova_critical_health", () -> client.player.getHealth() <= 6.0F
                ? "LOW HEALTH  " + String.format("%.1f HP", client.player.getHealth()) : "");

        if (runtime.isEnabled("nova_crosshair") || runtime.isEnabled("bunny_crosshair")
                || runtime.isEnabled("ultimate_larp_custom_crosshair")) {
            drawCrosshair(graphics, client, runtime);
        }
        rows.removeIf(String::isBlank);
        if (rows.isEmpty()) return;
        int x = 8;
        int y = 8;
        int width = 0;
        for (String row : rows) width = Math.max(width, client.font.width(row));
        int panelWidth = width + 18;
        int panelHeight = rows.size() * 12 + 12;
        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xA9100818);
        graphics.fill(x, y, x + 2, y + panelHeight, ACCENT);
        graphics.fill(x + 2, y, x + panelWidth, y + 1, 0xA86F3BA0);
        int rowY = y + 7;
        for (int i = 0; i < rows.size(); i++) {
            graphics.text(client.font, rows.get(i), x + 9, rowY, i == 0 ? TEXT : MUTED, true);
            rowY += 12;
        }
    }

    private static void addIfEnabled(List<String> rows, ModuleRuntime runtime, String id,
                                    java.util.function.Supplier<String> text) {
        if (runtime.isEnabled(id)) rows.add(text.get());
    }

    private static int selectedItemCount(Minecraft client) {
        var selected = client.player.getMainHandItem();
        if (selected.isEmpty()) return 0;
        int count = 0;
        for (int slot = 0; slot < client.player.getInventory().getContainerSize(); slot++) {
            var stack = client.player.getInventory().getItem(slot);
            if (!stack.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(selected, stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void drawCrosshair(GuiGraphicsExtractor graphics, Minecraft client, ModuleRuntime runtime) {
        int cx = client.getWindow().getGuiScaledWidth() / 2;
        int cy = client.getWindow().getGuiScaledHeight() / 2;
        ModuleDefinition config = runtime.modules().stream()
                .filter(module -> module.id().equals("ultimate_larp_custom_crosshair"))
                .findFirst().orElse(null);
        int size = settingInt(runtime, config, "size", 5, 1, 20);
        int gap = settingInt(runtime, config, "gap", 2, 0, 20);
        int thickness = settingInt(runtime, config, "thickness", 1, 1, 8);
        int color = parseColor(config == null ? "#F2D9FF" : runtime.setting(config, "color", "#F2D9FF"));
        String style = config == null ? "cross" : runtime.setting(config, "style", "cross");
        if ("dot".equalsIgnoreCase(style)) {
            graphics.fill(cx - thickness, cy - thickness, cx + thickness + 1, cy + thickness + 1, color);
        } else if ("circle".equalsIgnoreCase(style)) {
            int radius = size;
            for (int x = -radius; x <= radius; x++) {
                int y = (int) Math.round(Math.sqrt(Math.max(0, radius * radius - x * x)));
                graphics.fill(cx + x, cy + y, cx + x + thickness, cy + y + thickness, color);
                graphics.fill(cx + x, cy - y, cx + x + thickness, cy - y + thickness, color);
            }
        } else {
            graphics.fill(cx - gap - size, cy, cx - gap, cy + thickness, color);
            graphics.fill(cx + gap + 1, cy, cx + gap + size + 1, cy + thickness, color);
            graphics.fill(cx, cy - gap - size, cx + thickness, cy - gap, color);
            graphics.fill(cx, cy + gap + 1, cx + thickness, cy + gap + size + 1, color);
        }
    }

    private static int settingInt(ModuleRuntime runtime, ModuleDefinition module, String key,
                                  int fallback, int min, int max) {
        if (module == null) return fallback;
        try { return Math.max(min, Math.min(max, Integer.parseInt(runtime.setting(module, key, Integer.toString(fallback))))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static int parseColor(String raw) {
        try { return 0xFF000000 | Integer.parseInt(raw.replace("#", ""), 16); }
        catch (RuntimeException ignored) { return 0xFFF2D9FF; }
    }

    private static String worldTime(long ticks) {
        long dayTicks = Math.floorMod(ticks, 24_000L);
        long minutes = (dayTicks * 60L) / 1_000L;
        long hour = (6L + minutes / 60L) % 24L;
        long minute = minutes % 60L;
        return String.format("%02d:%02d", hour, minute);
    }

    private static String memoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        return String.format("%.0f / %.0f MB", used / 1_048_576.0, runtime.maxMemory() / 1_048_576.0);
    }
}
