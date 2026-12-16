import dev.ultimatelarp.client.cosmetics.CosmeticAtlasBaker;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Map;

public final class CosmeticAtlasBakerCheck {
    private static byte[] png(int width, int height, int color) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) image.setRGB(x, y, color);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "PNG", out)) throw new AssertionError("PNG writer unavailable");
        return out.toByteArray();
    }
    public static void main(String[] args) throws Exception {
        byte[] purple = png(16, 8, 0xFF8844CC);
        byte[] cyan = png(8, 16, 0xFF22CCEE);
        var baked = CosmeticAtlasBaker.bake(Map.of("void:cosmetic/purple", purple, "void:cosmetic/cyan", cyan), 64, 2, 256);
        if (baked.image().getWidth() != 128 || baked.image().getHeight() != 64) throw new AssertionError("atlas dimensions");
        var purpleSlot = baked.layout().require("void:cosmetic/purple");
        int px = purpleSlot.x() + 2 + 20, py = purpleSlot.y() + 2 + 20;
        if (baked.image().getRGB(px, py) != 0xFF8844CC) throw new AssertionError("decoded pixel placement");
        if (baked.image().getRGB(purpleSlot.x(), purpleSlot.y() + 22) != 0xFF8844CC) throw new AssertionError("edge extrusion");
        byte[] corrupt = purple.clone(); corrupt[corrupt.length - 5] ^= 0x01;
        boolean rejected = false;
        try { CosmeticAtlasBaker.bake(Map.of("void:cosmetic/bad", corrupt), 64, 2, 128); }
        catch (IllegalArgumentException expected) { rejected = true; }
        if (!rejected) throw new AssertionError("corrupt PNG CRC accepted");
        baked.image().flush();
        System.out.println("CosmeticAtlasBakerCheck: PASS");
    }
}
