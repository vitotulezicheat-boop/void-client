package dev.ultimatelarp.client.cosmetics;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.regex.Pattern;

/** Validates bounded PNG cape assets and assigns safe, deterministic resource identifiers. */
public final class CapeTextureAsset {
    private CapeTextureAsset() {}
    public static final int MAX_BYTES = 4 * 1024 * 1024;
    public static final int MAX_DIMENSION = 1024;
    private static final byte[] PNG = {(byte)137,80,78,71,13,10,26,10};
    private static final Pattern NAME = Pattern.compile("[a-z0-9][a-z0-9_./-]{0,95}");

    public record Metadata(String resourceId, int width, int height, String sha256, int byteLength) {}

    /** Accepts PNG bytes only; does not write files, follow paths, or fetch remote URLs. */
    public static Metadata inspect(String namespace, String logicalName, byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        if (namespace == null || !namespace.matches("[a-z0-9_.-]{1,32}"))
            throw new IllegalArgumentException("Invalid resource namespace");
        if (logicalName == null || !NAME.matcher(logicalName).matches() || logicalName.contains("..") || logicalName.startsWith("/") || logicalName.endsWith("/"))
            throw new IllegalArgumentException("Invalid texture resource name");
        if (bytes.length < 33 || bytes.length > MAX_BYTES) throw new IllegalArgumentException("PNG must be between 33 bytes and 4 MiB");
        for (int i=0;i<PNG.length;i++) if (bytes[i] != PNG[i]) throw new IllegalArgumentException("Only PNG textures are supported");
        ByteBuffer b=ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        if (b.getInt(8)!=13 || b.getInt(12)!=0x49484452) throw new IllegalArgumentException("Invalid PNG IHDR header");
        int width=b.getInt(16), height=b.getInt(20);
        int bitDepth=bytes[24]&255, colorType=bytes[25]&255;
        if(width<1||height<1||width>MAX_DIMENSION||height>MAX_DIMENSION) throw new IllegalArgumentException("Texture dimensions must be 1–1024 pixels");
        if (!(bitDepth==8||bitDepth==16) || !(colorType==2||colorType==6)) throw new IllegalArgumentException("PNG must use 8/16-bit RGB or RGBA color");
        return new Metadata(namespace+":"+logicalName,width,height,sha256(bytes),bytes.length);
    }
    private static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 unavailable",e); }
    }
}
