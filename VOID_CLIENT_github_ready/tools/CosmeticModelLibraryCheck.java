import dev.ultimatelarp.client.cosmetics.*;
import java.util.*;

public final class CosmeticModelLibraryCheck {
    public static void main(String[] args) {
        var rigs = CosmeticModelLibrary.standardRigs();
        if (rigs.size()!=6) throw new AssertionError("Expected six cosmetic rig families");
        for (var entry : rigs.entrySet()) {
            var rig=entry.getValue();
            if (rig.parts().isEmpty() || rig.clips().isEmpty()) throw new AssertionError("Empty rig: "+entry.getKey());
            Set<String> names=new HashSet<>();
            for (var part:rig.parts()) {
                if (!names.add(part.name())) throw new AssertionError("Duplicate part: "+part.name());
                if (part.vertices().size()<12 || part.triangles().size()<4) throw new AssertionError("Mesh too simple: "+part.name());
                for (var tri:part.triangles()) {
                    int n=part.vertices().size();
                    if (tri.a()<0||tri.b()<0||tri.c()<0||tri.a()>=n||tri.b()>=n||tri.c()>=n) throw new AssertionError("Bad index");
                }
                if (part.parent()>=rig.parts().size()) throw new AssertionError("Bad parent");
            }
            for (String clip:rig.clips().keySet()) {
                var pose=CosmeticRig3D.sample(rig,clip,rig.clips().get(clip).duration()*.37);
                if (pose.transforms().size()!=rig.parts().size()) throw new AssertionError("Pose channel mismatch");
            }
        }
        var bridge=CosmeticRenderBridge.standard(48);
        if (bridge==null) throw new AssertionError("Bridge factory failed");
        System.out.println("CosmeticModelLibraryCheck: PASS (6 detailed rig families)");
    }
}
