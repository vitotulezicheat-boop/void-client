package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.*;

/** Stage 15 renderer boundary: attachment resolution, visibility culling, shared mesh cache and draw packets. */
public final class CosmeticRenderBridge {
    public enum Attachment { FIRST_PERSON_HAND, THIRD_PERSON_HAND, BACK, LEFT_SHOULDER, RIGHT_SHOULDER, WAIST, HEAD, WORLD_FOLLOW }
    public record Anchor(Vec3 position,Vec3 rotation) {}
    public record Request(UUID owner,Type type,String cosmeticId,Attachment attachment,String animation,
                          double animationTime,double distanceSquared,boolean visible,boolean enabled) {}
    public record DrawPacket(UUID owner,String cosmeticId,Type type,Anchor anchor,PoseSample pose,
                             List<Part> meshParts,double distanceSquared) {
        public DrawPacket { meshParts=List.copyOf(meshParts); }
    }
    private final Map<Type,Rig> rigs;
    private final Map<String,Rig> variantRigs;
    private final Map<String,CosmeticVariantLibrary.Model> variantModels;
    private final Map<String,Map<String,CosmeticVariantLibrary.MaterialDefinition>> variantMaterials;
    private final Map<String,List<Part>> meshCache=new ConcurrentHashMap<>();
    private final double maxDistanceSquared;
    /** Uses authored detailed 3D geometry with the standard animation clips. */
    public static CosmeticRenderBridge standard(double maxDistance){
        return new CosmeticRenderBridge(CosmeticModelLibrary.standardRigs(), maxDistance);
    }
    public static CosmeticRenderBridge standardWithVariants(double maxDistance){
        List<CosmeticVariantLibrary.Model> models = new ArrayList<>();
        models.addAll(CosmeticVariantLibrary.standardKnives());
        models.addAll(CosmeticVariantLibrary.standardPets());
        return new CosmeticRenderBridge(CosmeticModelLibrary.standardRigs(), models, maxDistance);
    }
    public CosmeticRenderBridge(Map<Type,Rig> rigs,double maxDistance){
        this(rigs, List.of(), maxDistance);
    }
    public CosmeticRenderBridge(Map<Type,Rig> rigs,Collection<CosmeticVariantLibrary.Model> variants,double maxDistance){
        this.rigs=Map.copyOf(rigs);
        Map<String,Rig> variantMap=new HashMap<>();
        Map<String,CosmeticVariantLibrary.Model> modelMap=new HashMap<>();
        Map<String,Map<String,CosmeticVariantLibrary.MaterialDefinition>> materialMap=new HashMap<>();
        for(CosmeticVariantLibrary.Model model:variants){
            String key=model.type()+":"+model.id();
            variantMap.put(key,model.rig()); modelMap.put(key,model); materialMap.put(key,model.materials());
        }
        this.variantRigs=Map.copyOf(variantMap); this.variantModels=Map.copyOf(modelMap); this.variantMaterials=Map.copyOf(materialMap);
        this.maxDistanceSquared=Math.max(0,maxDistance*maxDistance);
    }
    /** Read-only material definitions for a registered variant; empty for generic catalogue rigs. */
    public Map<String,CosmeticVariantLibrary.MaterialDefinition> materialsFor(Type type,String cosmeticId){
        return variantMaterials.getOrDefault(type+":"+cosmeticId,Map.of());
    }
    /** Returns no packet for disabled, invisible, unknown or out-of-range cosmetics. */
    public Optional<DrawPacket> prepare(Request request,Map<Attachment,Anchor> anchors){
        if(request==null || !request.enabled() || !request.visible() || request.distanceSquared()>maxDistanceSquared) return Optional.empty();
        String variantKey=request.type()+":"+request.cosmeticId();
        Rig rig=variantRigs.getOrDefault(variantKey,rigs.get(request.type())); Anchor anchor=anchors.get(request.attachment());
        if(rig==null || anchor==null || request.cosmeticId()==null || request.cosmeticId().isBlank()) return Optional.empty();
        List<Part> parts=meshCache.computeIfAbsent(request.type()+":"+request.cosmeticId(),k->rig.parts());
        CosmeticVariantLibrary.Model variant=variantModels.get(variantKey);
        PoseSample pose=variant==null ? CosmeticRig3D.sample(rig,request.animation(),request.animationTime())
            : CosmeticVariantLibrary.samplePose(variant,request.animation(),request.animationTime());
        return Optional.of(new DrawPacket(request.owner(),request.cosmeticId(),request.type(),anchor,pose,parts,request.distanceSquared()));
    }
    public int cachedMeshCount(){ return meshCache.size(); }
    public void invalidateCosmetic(String cosmeticId){ meshCache.keySet().removeIf(k->k.endsWith(":"+cosmeticId)); }
    public void clearCache(){ meshCache.clear(); }
}
