import dev.ultimatelarp.client.cosmetics.*;
import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.Vec3;

public final class PetGroupControllerCheck {
    public static void main(String[] args) {
        var pets=PetGroupController.createGroup(List.of("penguin","cat","baby_dragon"),5);
        require(pets.size()==5 && pets.get(4).species().equals("cat"),"1-5/custom group species cycling");
        var player=new PetGroupController.PlayerPose(new Vec3(10,64,20),0);
        for(var formation:PetGroupController.Formation.values()) {
            var a=PetGroupController.layout(pets,formation,player,1.25,1.0);
            var b=PetGroupController.layout(pets,formation,player,1.25,1.0);
            require(a.equals(b),"stable formation: "+formation);
            require(a.size()==5 && a.stream().map(PetGroupController.PetPose::id).distinct().count()==5,"unique pet positions");
            for(var pose:a) require(Double.isFinite(pose.position().x())&&Double.isFinite(pose.position().z()),"finite world position");
        }
        var rotated=PetGroupController.layout(pets,PetGroupController.Formation.LINE,
            new PetGroupController.PlayerPose(player.position(),Math.PI/2),1.25,0);
        require(Math.abs(rotated.get(0).position().x()-11.25)<1e-8,"formation rotates with player yaw");
        expectFailure(()->PetGroupController.createGroup(List.of("cat"),0),"reject zero pets");
        expectFailure(()->PetGroupController.createGroup(List.of("cat"),33),"reject excessive group");
        expectFailure(()->PetGroupController.layout(List.of(pets.get(0),pets.get(0)),PetGroupController.Formation.LINE,player,1,0),"reject duplicate ids");

        var frame=new CosmeticAttachmentResolver.PlayerFrame(new Vec3(0,64,0),0,1.8,1);
        var anchors=CosmeticAttachmentResolver.resolve(frame);
        require(anchors.size()==CosmeticRenderBridge.Attachment.values().length,"all attachment anchors resolved");
        var left=anchors.get(CosmeticRenderBridge.Attachment.LEFT_SHOULDER).position();
        var right=anchors.get(CosmeticRenderBridge.Attachment.RIGHT_SHOULDER).position();
        require(left.x()<right.x(),"separate shoulder anchors");
        var turned=CosmeticAttachmentResolver.resolve(new CosmeticAttachmentResolver.PlayerFrame(new Vec3(0,64,0),Math.PI/2,1.8,1));
        require(Math.abs(turned.get(CosmeticRenderBridge.Attachment.BACK).position().x()-.16)<1e-8,"back anchor follows player yaw");
        System.out.println("PetGroupControllerCheck: PASS (four formations, 1-32 group limits, yaw, shoulder/world anchors)");
    }
    private static void expectFailure(Runnable r,String message){try{r.run();throw new AssertionError(message);}catch(IllegalArgumentException expected){}}
    private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}
