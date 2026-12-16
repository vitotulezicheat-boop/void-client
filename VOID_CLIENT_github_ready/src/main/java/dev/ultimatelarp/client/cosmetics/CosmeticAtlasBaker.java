package dev.ultimatelarp.client.cosmetics;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.zip.CRC32;

/**
 * CPU-side deterministic PNG decoder and cosmetic atlas compositor.
 * It deliberately performs no GPU calls; the Minecraft renderer owns texture upload.
 */
public final class CosmeticAtlasBaker {
    private CosmeticAtlasBaker() {}

    public record BakedAtlas(BufferedImage image, CosmeticAtlasPlanner.Layout layout,
                             Map<String, CapeTextureAsset.Metadata> assets) {
        public BakedAtlas {
            Objects.requireNonNull(image);
            Objects.requireNonNull(layout);
            assets = Map.copyOf(assets);
        }
    }

    /**
     * Decodes validated PNG assets, scales each into its padded slot, and edge-extrudes
     * the padding to reduce filtering seams. Inputs are keyed by material texture resource ID.
     */
    public static BakedAtlas bake(Map<String, byte[]> pngByResourceId, int slotSize,
                                  int padding, int maxAtlasSize) {
        Objects.requireNonNull(pngByResourceId, "pngByResourceId");
        if (pngByResourceId.isEmpty()) throw new IllegalArgumentException("At least one PNG asset is required");

        TreeMap<String, byte[]> ordered = new TreeMap<>();
        for (var entry : pngByResourceId.entrySet()) {
            String id = Objects.requireNonNull(entry.getKey(), "resource id");
            byte[] bytes = Objects.requireNonNull(entry.getValue(), "PNG bytes");
            int colon = id.indexOf(':');
            if (colon < 1 || colon == id.length() - 1) throw new IllegalArgumentException("Invalid resource ID: " + id);
            String namespace = id.substring(0, colon);
            String path = id.substring(colon + 1);
            CapeTextureAsset.inspect(namespace, path, bytes);
            verifyPngChunkCrcs(bytes);
            if (ordered.put(id, bytes.clone()) != null) throw new IllegalArgumentException("Duplicate texture resource: " + id);
        }

        CosmeticAtlasPlanner.Layout layout = CosmeticAtlasPlanner.plan(ordered.keySet(), slotSize, padding, maxAtlasSize);
        BufferedImage atlas = new BufferedImage(layout.atlasWidth(), layout.atlasHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = atlas.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        Map<String, CapeTextureAsset.Metadata> metadata = new LinkedHashMap<>();
        try {
            for (var entry : ordered.entrySet()) {
                String id = entry.getKey();
                byte[] bytes = entry.getValue();
                CapeTextureAsset.Metadata meta = CapeTextureAsset.inspect(id.substring(0, id.indexOf(':')), id.substring(id.indexOf(':') + 1), bytes);
                BufferedImage decoded;
                try (ByteArrayInputStream in = new ByteArrayInputStream(bytes)) {
                    decoded = ImageIO.read(in);
                } catch (IOException e) {
                    throw new IllegalArgumentException("Could not decode PNG: " + id, e);
                }
                if (decoded == null || decoded.getWidth() != meta.width() || decoded.getHeight() != meta.height())
                    throw new IllegalArgumentException("PNG decoder dimensions do not match IHDR: " + id);
                var slot = layout.require(id);
                int inner = slotSize - padding * 2;
                BufferedImage scaled = new BufferedImage(inner, inner, BufferedImage.TYPE_INT_ARGB);
                Graphics2D sg = scaled.createGraphics();
                try {
                    sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    double scale = Math.min((double) inner / decoded.getWidth(), (double) inner / decoded.getHeight());
                    int w = Math.max(1, (int) Math.round(decoded.getWidth() * scale));
                    int h = Math.max(1, (int) Math.round(decoded.getHeight() * scale));
                    int x = (inner - w) / 2, y = (inner - h) / 2;
                    sg.drawImage(decoded, x, y, w, h, null);
                } finally { sg.dispose(); }
                int ox = slot.x() + padding, oy = slot.y() + padding;
                graphics.drawImage(scaled, ox, oy, null);
                extrude(atlas, scaled, ox, oy, padding);
                decoded.flush(); scaled.flush();
                metadata.put(id, meta);
            }
        } finally { graphics.dispose(); }
        return new BakedAtlas(atlas, layout, metadata);
    }

    private static void extrude(BufferedImage atlas, BufferedImage tile, int ox, int oy, int pad) {
        if (pad == 0) return;
        int w = tile.getWidth(), h = tile.getHeight();
        for (int p = 1; p <= pad; p++) {
            for (int x = 0; x < w; x++) {
                atlas.setRGB(ox + x, oy - p, tile.getRGB(x, 0));
                atlas.setRGB(ox + x, oy + h - 1 + p, tile.getRGB(x, h - 1));
            }
            for (int y = -pad; y < h + pad; y++) {
                int sy = Math.max(0, Math.min(h - 1, y));
                atlas.setRGB(ox - p, oy + y, tile.getRGB(0, sy));
                atlas.setRGB(ox + w - 1 + p, oy + y, tile.getRGB(w - 1, sy));
            }
        }
    }

    /** Validates PNG chunk boundaries, ordering terminator and CRCs before decoding. */
    private static void verifyPngChunkCrcs(byte[] png) {
        int offset = 8;
        boolean ihdr = false, iend = false, idat = false;
        while (offset + 12 <= png.length) {
            long lengthLong = Integer.toUnsignedLong(readInt(png, offset));
            if (lengthLong > CapeTextureAsset.MAX_BYTES || lengthLong > png.length - offset - 12L)
                throw new IllegalArgumentException("Invalid PNG chunk length");
            int length = (int) lengthLong;
            int typeOffset = offset + 4;
            String type = new String(png, typeOffset, 4, java.nio.charset.StandardCharsets.US_ASCII);
            if (!ihdr && !type.equals("IHDR")) throw new IllegalArgumentException("PNG IHDR must be first");
            if (type.equals("IHDR")) {
                if (ihdr || length != 13) throw new IllegalArgumentException("Invalid PNG IHDR chunk");
                ihdr = true;
            }
            if (type.equals("IDAT")) idat = true;
            if (type.equals("IEND")) {
                if (length != 0 || !idat) throw new IllegalArgumentException("Invalid PNG IEND/IDAT sequence");
                iend = true;
            }
            CRC32 crc = new CRC32();
            crc.update(png, typeOffset, 4 + length);
            long expected = Integer.toUnsignedLong(readInt(png, typeOffset + 4 + length));
            if (crc.getValue() != expected) throw new IllegalArgumentException("PNG CRC mismatch in " + type);
            offset += 12 + length;
            if (iend) break;
        }
        if (!ihdr || !idat || !iend || offset != png.length) throw new IllegalArgumentException("Incomplete PNG chunk stream");
    }

    private static int readInt(byte[] bytes, int offset) {
        return (bytes[offset] & 255) << 24 | (bytes[offset + 1] & 255) << 16 |
                (bytes[offset + 2] & 255) << 8 | (bytes[offset + 3] & 255);
    }
}
