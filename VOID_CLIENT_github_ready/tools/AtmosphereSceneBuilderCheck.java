import dev.ultimatelarp.client.atmosphere.AtmosphereController;
import dev.ultimatelarp.client.atmosphere.AtmosphereSceneBuilder;

public final class AtmosphereSceneBuilderCheck {
    public static void main(String[] args) {
        var controller = new AtmosphereController();
        var player = new AtmosphereController.Vec3(100, 64, -30);
        var frame = controller.update(player, "minecraft:overworld", "Follow player", "Cyber",
                32, 16, "Smooth", 1, .75, .05);
        var first = AtmosphereSceneBuilder.build(frame, "minecraft:overworld");
        var second = AtmosphereSceneBuilder.build(frame, "minecraft:overworld");
        check(first.stars().size() == 240, "star amount creates expected star count");
        check(first.cubes().size() == 18, "floating cubes generated");
        check(first.aurora().size() == 3, "three aurora ribbons generated");
        check(first.aurora().get(0).points().size() == 49, "ribbon segment count");
        check(first.stars().get(0).position().equals(second.stars().get(0).position()), "scene is deterministic");
        check(first.stars().get(0).color().red() == 35 && first.stars().get(0).color().green() == 235,
                "Cyber palette propagated");
        check(first.stars().stream().allMatch(s -> distance(s.position(), player) <= 32.0001),
                "stars remain inside configured radius");
        var emptyFrame = new AtmosphereController.Frame("Gray", player, 32, 16, 0,
                1, .5, 150, 158, 170, "Smooth");
        check(AtmosphereSceneBuilder.build(emptyFrame, "minecraft:overworld").stars().isEmpty(),
                "zero intensity produces no visible primitives");
        System.out.println("Atmosphere scene builder checks passed.");
    }
    private static double distance(AtmosphereController.Vec3 a, AtmosphereController.Vec3 b) {
        return a.distanceTo(b);
    }
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
