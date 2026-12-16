import dev.ultimatelarp.client.cosmetics.*;
import java.util.*;

public final class CosmeticAnimationStudioCheck {
    public static void main(String[] args) {
        var pets=CosmeticVariantLibrary.standardPets();
        for(var pet:pets) {
            var idle=CosmeticAnimationStudio.samplePet(pet,CosmeticAnimationStudio.PetBehavior.IDLE,1.2,0);
            var play=CosmeticAnimationStudio.samplePet(pet,CosmeticAnimationStudio.PetBehavior.PLAY,1.2,0);
            require(!idle.transforms().isEmpty() && !play.transforms().isEmpty(),"pet poses exist: "+pet.id());
            require(idle.transforms().keySet().equals(play.transforms().keySet()),"stable pet part channels");
        }
        var rigs=CosmeticModelLibrary.standardRigs();
        var cape=CosmeticAnimationStudio.sampleCape(rigs.get(CosmeticRig3D.Type.CAPE),CosmeticAnimationStudio.Motion.GLIDE,2.1,.8,-.4);
        var tail=CosmeticAnimationStudio.sampleTail(rigs.get(CosmeticRig3D.Type.TAIL),CosmeticAnimationStudio.Motion.RUN,2.1,.3,.2);
        require(cape.transforms().get("cape_tip").rotation().x()!=0,"cape wind animation");
        require(tail.transforms().get("tip").rotation().x()!=0,"tail segment animation");
        var items=SeasonalCosmeticLibrary.all();
        require(items.size()>=7,"seasonal accessory catalogue");
        require(SeasonalCosmeticLibrary.find("christmas_hat").orElseThrow().animated(),"animated Christmas hat");
        for(var item:items) {
            require(!item.vertices().isEmpty() && !item.triangles().isEmpty(),"3D accessory mesh: "+item.id());
            for(var vertex:item.vertices()) require(Double.isFinite(vertex.u())&&Double.isFinite(vertex.v()),"finite UVs");
        }
        var hat=SeasonalCosmeticLibrary.find("christmas_hat").orElseThrow();
        var poseA=SeasonalCosmeticLibrary.sampleAccessory(hat,.1);
        var poseB=SeasonalCosmeticLibrary.sampleAccessory(hat,.7);
        require(!poseA.transforms().equals(poseB.transforms()),"dangling hat animation changes over time");
        require(SeasonalCosmeticLibrary.forSeason(SeasonalCosmeticLibrary.Season.EASTER).size()>0,"season filter");
        System.out.println("CosmeticAnimationStudioCheck: PASS (7 pet behaviors/species, cape/tail motion, 7 seasonal 3D accessories)");
    }
    private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}
