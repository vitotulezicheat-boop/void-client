package dev.ultimatelarp.client.cosmetics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/** Deterministic, renderer-neutral texture-atlas layout and UV remapping plan. */
public final class CosmeticAtlasPlanner {
    private CosmeticAtlasPlanner() {}

    public record Rect(int x, int y, int width, int height) {}
    public record Layout(int atlasWidth, int atlasHeight, int columns, int rows,
                         int padding, Map<String, Rect> slots) {
        public Layout { slots = Map.copyOf(slots); }
        public Rect require(String materialId) {
            Rect rect = slots.get(materialId);
            if (rect == null) throw new IllegalArgumentException("Material is not in this atlas: " + materialId);
            return rect;
        }
        public double[] mapUv(String materialId, double u, double v) {
            Rect r = require(materialId);
            double innerW = Math.max(1, r.width() - padding * 2.0);
            double innerH = Math.max(1, r.height() - padding * 2.0);
            double localU = fract(u), localV = fract(v);
            return new double[]{(r.x() + padding + localU * innerW) / atlasWidth,
                    (r.y() + padding + localV * innerH) / atlasHeight};
        }
    }

    /** Creates stable alphabetical slots; each slot is square and power-of-two sized. */
    public static Layout plan(Iterable<String> materialIds, int slotSize, int padding, int maxAtlasSize) {
        Objects.requireNonNull(materialIds);
        if (slotSize < 16 || (slotSize & (slotSize - 1)) != 0) throw new IllegalArgumentException("Slot size must be a power of two >= 16");
        if (padding < 0 || padding * 2 >= slotSize / 2) throw new IllegalArgumentException("Invalid atlas padding");
        if (maxAtlasSize < slotSize || (maxAtlasSize & (maxAtlasSize - 1)) != 0) throw new IllegalArgumentException("Maximum atlas size must be a power of two >= slot size");
        TreeSet<String> ids = new TreeSet<>();
        for (String id : materialIds) {
            if (id == null || !id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") || id.contains(".."))
                throw new IllegalArgumentException("Invalid material resource ID: " + id);
            ids.add(id);
        }
        if (ids.isEmpty()) throw new IllegalArgumentException("At least one material is required");
        int capacityPerSide = maxAtlasSize / slotSize;
        int columns = Math.min(capacityPerSide, (int)Math.ceil(Math.sqrt(ids.size())));
        int rows = (int)Math.ceil((double)ids.size() / columns);
        if (rows > capacityPerSide) throw new IllegalArgumentException("Material set exceeds maximum atlas capacity");
        int width = columns * slotSize, height = rows * slotSize;
        Map<String, Rect> slots = new LinkedHashMap<>(); int i = 0;
        for (String id : ids) slots.put(id, new Rect((i % columns) * slotSize, (i / columns) * slotSize, slotSize, slotSize));
        return new Layout(width, height, columns, rows, padding, slots);
    }

    /** Converts a model's material definitions into the deterministic atlas slot plan. */
    public static Layout plan(CosmeticVariantLibrary.Model model, int slotSize, int padding, int maxAtlasSize) {
        Objects.requireNonNull(model);
        List<String> ids = new ArrayList<>();
        model.materials().values().stream().sorted(Comparator.comparing(CosmeticVariantLibrary.MaterialDefinition::id))
                .forEach(m -> ids.add(m.textureKey()));
        return plan(ids, slotSize, padding, maxAtlasSize);
    }

    private static double fract(double value) {
        if (!Double.isFinite(value)) return 0;
        return value - Math.floor(value);
    }
}
