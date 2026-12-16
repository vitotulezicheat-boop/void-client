import dev.ultimatelarp.client.cosmetics.CosmeticRig3D;
import dev.ultimatelarp.client.cosmetics.CosmeticRenderBridge;
import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRenderBridge.*;

public final class CosmeticRenderBridgeCheck {
    public static void main(String[] args) {
        Map<Type,Rig> library=CosmeticRig3D.standardLibrary();
        if(library.size()!=6) throw new AssertionError("Expected six cosmetic rig families");
        CosmeticRenderBridge bridge=new CosmeticRenderBridge(library,32);
        UUID owner=UUID.randomUUID();
        Map<Attachment,Anchor> anchors=Map.of(Attachment.BACK,new Anchor(Vec3.zero(),Vec3.zero()));
        Request visible=new Request(owner,Type.TAIL,"fox-tail",Attachment.BACK,"walk",0.2,9,true,true);
        var packet=bridge.prepare(visible,anchors).orElseThrow();
        if(packet.meshParts().size()!=5 || packet.pose().transforms().size()!=5) throw new AssertionError("Tail mesh/pose incomplete");
        if(bridge.cachedMeshCount()!=1) throw new AssertionError("Mesh should be cached");
        if(bridge.prepare(new Request(owner,Type.TAIL,"fox-tail",Attachment.BACK,"walk",0.2,2000,true,true),anchors).isPresent()) throw new AssertionError("Distance culling failed");
        if(bridge.prepare(new Request(owner,Type.TAIL,"fox-tail",Attachment.BACK,"walk",0.2,1,false,true),anchors).isPresent()) throw new AssertionError("Visibility culling failed");
        if(bridge.prepare(new Request(owner,Type.TAIL,"fox-tail",Attachment.BACK,"walk",0.2,1,true,false),anchors).isPresent()) throw new AssertionError("Enable gate failed");
        bridge.invalidateCosmetic("fox-tail"); if(bridge.cachedMeshCount()!=0) throw new AssertionError("Cache invalidation failed");
        System.out.println("PASS: six rig families, attachment packets, animation transforms, cache reuse/invalidation, visibility and distance culling.");
    }
}
