import dev.ultimatelarp.client.atmosphere.*;
import java.util.List;

public final class AtmosphereRenderCompilerCheck {
    public static void main(String[] args) {
        var color = new AtmosphereSceneBuilder.Color(35, 235, 255, .75f);
        var star = new AtmosphereSceneBuilder.Star(new AtmosphereController.Vec3(10, 2, -3), .2f, color);
        var cube = new AtmosphereSceneBuilder.Cube(new AtmosphereController.Vec3(0, 0, 0), 1, 45, color);
        var ribbon = new AtmosphereSceneBuilder.Ribbon(List.of(
                new AtmosphereController.Vec3(0, 0, 0), new AtmosphereController.Vec3(1, 1, 0),
                new AtmosphereController.Vec3(2, 0, 0)), .1f, color);
        var scene = new AtmosphereSceneBuilder.Scene(List.of(star), List.of(cube), List.of(ribbon),
                new AtmosphereController.Vec3(0, 0, 0), 32, 1);
        var camera = new AtmosphereRenderCompiler.Camera(new AtmosphereRenderCompiler.Vec3(10, 2, -3),
                new AtmosphereRenderCompiler.Vec3(1, 0, 0), new AtmosphereRenderCompiler.Vec3(0, 1, 0));
        var packet = AtmosphereRenderCompiler.compile(scene, camera);
        require(packet.batches().size() == 3, "three render layers");
        require(packet.vertexCount() == 6 + 36 + 12, "billboard, cube and ribbon triangle counts");
        require(packet.batches().get(0).layer().equals("atmosphere_stars"), "star layer name");
        var first = packet.batches().get(0).vertices().get(0);
        require(Math.abs(first.x()) <= .11f && Math.abs(first.y()) <= .11f && Math.abs(first.z()) <= .001f,
                "camera-relative billboard centered at camera");
        require(first.red() > 0 && first.green() < first.blue() && first.alpha() == .75f,
                "normalized palette and alpha");
        require(AtmosphereRenderCompiler.compile(null, camera).vertexCount() == 0, "null scene safe");
        System.out.println("AtmosphereRenderCompilerCheck: PASS");
    }
    private static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}
