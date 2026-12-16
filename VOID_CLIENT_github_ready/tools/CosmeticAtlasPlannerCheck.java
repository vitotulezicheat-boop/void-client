import dev.ultimatelarp.client.cosmetics.*;
import java.util.List;

public final class CosmeticAtlasPlannerCheck {
    public static void main(String[] args) {
        var layout = CosmeticAtlasPlanner.plan(List.of("void:cosmetic/z", "void:cosmetic/a", "void:cosmetic/m"), 64, 2, 256);
        if (layout.slots().size() != 3 || layout.atlasWidth() <= 0 || layout.atlasHeight() <= 0) throw new AssertionError("layout dimensions");
        var uv = layout.mapUv("void:cosmetic/a", .5, .5);
        if (uv[0] <= 0 || uv[0] >= 1 || uv[1] <= 0 || uv[1] >= 1) throw new AssertionError("uv mapping");
        var repeat = layout.mapUv("void:cosmetic/a", 1.5, -0.5);
        if (Math.abs(repeat[0] - uv[0]) > 1e-9 || Math.abs(repeat[1] - uv[1]) > 1e-9) throw new AssertionError("repeat wrapping");
        var knife = CosmeticVariantLibrary.standardKnives().get(0);
        var modelLayout = CosmeticAtlasPlanner.plan(knife, 64, 2, 512);
        if (!modelLayout.slots().containsValue(modelLayout.require(knife.materials().values().iterator().next().textureKey()))) throw new AssertionError("model material slots");
        boolean rejected = false;
        try { CosmeticAtlasPlanner.plan(List.of("../unsafe"), 64, 2, 256); } catch (IllegalArgumentException expected) { rejected = true; }
        if (!rejected) throw new AssertionError("unsafe id guard");
        System.out.println("CosmeticAtlasPlannerCheck: PASS");
    }
}
