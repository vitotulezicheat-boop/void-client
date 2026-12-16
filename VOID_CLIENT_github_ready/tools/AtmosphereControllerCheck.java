import dev.ultimatelarp.client.atmosphere.AtmosphereController;

public final class AtmosphereControllerCheck {
    public static void main(String[] args) {
        var controller = new AtmosphereController();
        var origin = new AtmosphereController.Vec3(0, 64, 0);
        var nearEdge = new AtmosphereController.Vec3(24, 64, 0);
        var outside = new AtmosphereController.Vec3(40, 64, 0);
        var around = controller.update(nearEdge, "overworld", "Around player", "Cyber", 32, 16, "Smooth", 1, .5, .05);
        require(around.style().equals("Cyber") && around.red() == 35 && around.green() == 235, "Cyber palette");
        require(around.intensity() == 1.0, "Around-player center should remain full strength");
        controller.setWorldAnchor(origin);
        var worldFade = controller.update(outside, "overworld", "World Area", "Gray", 32, 16, "Smooth", 1, .5, .05);
        require(worldFade.intensity() == 0.0, "Outside radius should be invisible");
        var worldMiddle = controller.update(nearEdge, "overworld", "World Area", "Gray", 32, 16, "Smooth", 1, .5, .05);
        require(worldMiddle.intensity() > 0 && worldMiddle.intensity() < 1, "World-area fade should be gradual");
        var follow = controller.update(outside, "overworld", "Follow player", "Violet Aurora", 32, 16, "Smooth", 1, .5, .05);
        require(follow.intensity() == 1.0 && follow.center().equals(outside), "Follow-player center");
        controller.reset();
        var travelStart = controller.update(origin, "overworld", "Travel mode", "Cyber", 32, 16, "Smooth", 1, .5, .05);
        require(travelStart.intensity() > 0.0 && travelStart.intensity() < 1.0, "Travel transition should fade in");
        AtmosphereController.Frame travelEnd = travelStart;
        for (int i = 0; i < 8; i++) travelEnd = controller.update(origin, "overworld", "Travel mode", "Cyber", 32, 16, "Smooth", 1, .5, .25);
        require(travelEnd.intensity() > 0.99, "Travel transition should complete");
        System.out.println("Atmosphere spatial controller checks: PASS");
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
