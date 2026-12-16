import dev.ultimatelarp.client.cosmetics.CosmeticVariantLibrary;
import dev.ultimatelarp.client.cosmetics.CosmeticRig3D;
import dev.ultimatelarp.client.cosmetics.CosmeticRenderBridge;
import java.util.*;

public final class CosmeticVariantLibraryCheck {
    public static void main(String[] args) {
        var knives = CosmeticVariantLibrary.standardKnives();
        var pets = CosmeticVariantLibrary.standardPets();
        require(knives.size() == 6, "six knife silhouettes");
        require(pets.size() == 7, "seven pet species");
        require(knives.stream().map(CosmeticVariantLibrary.Model::id).distinct().count() == knives.size(), "unique knife ids");
        require(pets.stream().map(CosmeticVariantLibrary.Model::id).distinct().count() == pets.size(), "unique pet ids");
        for (var model : knives) validate(model, CosmeticRig3D.Type.KNIFE);
        for (var model : pets) validate(model, CosmeticRig3D.Type.PET);
        var source = knives.get(0);
        var finished = CosmeticVariantLibrary.withFinish(source, CosmeticVariantLibrary.Finish.HOLOGRAPHIC, 0xA64DFF);
        require(finished.finish() == CosmeticVariantLibrary.Finish.HOLOGRAPHIC, "finish assignment");
        require(finished.accentRgb() == 0xA64DFF, "RGB accent assignment");
        require(!finished.materials().equals(source.materials()), "finish creates independent material map");
        var bridge = CosmeticRenderBridge.standardWithVariants(48);
        var owner = UUID.randomUUID();
        var anchors = Map.of(CosmeticRenderBridge.Attachment.FIRST_PERSON_HAND,
            new CosmeticRenderBridge.Anchor(CosmeticRig3D.Vec3.zero(),CosmeticRig3D.Vec3.zero()));
        var request = new CosmeticRenderBridge.Request(owner,CosmeticRig3D.Type.KNIFE,"butterfly",
            CosmeticRenderBridge.Attachment.FIRST_PERSON_HAND,"inspect",.4,1,true,true);
        var packet = bridge.prepare(request,anchors).orElseThrow();
        require(packet.meshParts().stream().anyMatch(part -> part.name().equals("handle_left")), "variant rig reaches render bridge");
        require(!bridge.materialsFor(CosmeticRig3D.Type.KNIFE,"butterfly").isEmpty(), "variant materials reach render bridge");
        var butterflyIdle = CosmeticVariantLibrary.samplePose(knives.get(0),"idle",.4).transforms().get("handle_left");
        var butterflyInspect = CosmeticVariantLibrary.samplePose(knives.get(0),"inspect",.4).transforms().get("handle_left");
        require(Math.abs(butterflyIdle.rotation().z()-butterflyInspect.rotation().z()) > .01, "butterfly inspect flip animation");
        System.out.println("CosmeticVariantLibraryCheck: PASS (6 knives, 7 pet species, UVs, normals, finishes, animated variants, bridge routing)");
    }
    private static void validate(CosmeticVariantLibrary.Model model, CosmeticRig3D.Type expected) {
        require(model.type() == expected, "variant rig type");
        require(!model.rig().parts().isEmpty(), "non-empty 3D model");
        require(model.rig().clips().containsKey("idle"), "idle animation preserved");
        for (var part : model.rig().parts()) {
            require(!part.vertices().isEmpty() && !part.triangles().isEmpty(), "mesh triangles exist: " + part.name());
            for (var vertex : part.vertices()) {
                require(Double.isFinite(vertex.u()) && Double.isFinite(vertex.v()), "finite UV coordinates");
                double normalLength = Math.sqrt(vertex.normal().x()*vertex.normal().x()+vertex.normal().y()*vertex.normal().y()+vertex.normal().z()*vertex.normal().z());
                require(Math.abs(normalLength - 1.0) < 1e-6, "normalized mesh normal");
            }
        }
    }
    private static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}
