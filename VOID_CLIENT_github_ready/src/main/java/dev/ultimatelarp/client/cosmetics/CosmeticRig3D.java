package dev.ultimatelarp.client.cosmetics;

import java.util.*;

/** Immutable renderer-neutral 3D cosmetic meshes and keyframe animation clips. */
public final class CosmeticRig3D {
    private CosmeticRig3D() {}
    public enum Type { KNIFE, TAIL, CAPE, WINGS, PET, CHARM }
    public record Vec3(double x,double y,double z) {
        public Vec3 add(Vec3 b){ return new Vec3(x+b.x,y+b.y,z+b.z); }
        public Vec3 scale(double s){ return new Vec3(x*s,y*s,z*s); }
        public static Vec3 zero(){ return new Vec3(0,0,0); }
    }
    public record Vertex(Vec3 position, Vec3 normal, double u, double v) {}
    public record Triangle(int a,int b,int c,String material) {}
    public record Part(String name,int parent,List<Vertex> vertices,List<Triangle> triangles,Transform bindPose) {
        public Part { vertices=List.copyOf(vertices); triangles=List.copyOf(triangles); }
    }
    public record Transform(Vec3 translation,Vec3 rotation,Vec3 scale) {
        public Transform { Objects.requireNonNull(translation); Objects.requireNonNull(rotation); Objects.requireNonNull(scale); }
        public static Transform identity(){ return new Transform(Vec3.zero(),Vec3.zero(),new Vec3(1,1,1)); }
    }
    public record Keyframe(double time,Map<String,Transform> pose) { public Keyframe { pose=Map.copyOf(pose); } }
    public record Clip(String name,double duration,boolean loop,List<Keyframe> frames) {
        public Clip { frames=List.copyOf(frames); if(duration<=0 || frames.isEmpty()) throw new IllegalArgumentException("Invalid animation clip"); }
    }
    public record Rig(Type type,List<Part> parts,Map<String,Clip> clips) {
        public Rig { parts=List.copyOf(parts); clips=Map.copyOf(clips); }
    }
    public record PoseSample(Map<String,Transform> transforms) { public PoseSample { transforms=Map.copyOf(transforms); } }

    /** Standard immutable rig library; construct once and share between renderers. */
    public static Map<Type,Rig> standardLibrary(){
        EnumMap<Type,Rig> m=new EnumMap<>(Type.class);
        m.put(Type.KNIFE,rig(Type.KNIFE,List.of("handle","guard","blade"),Map.of("idle",clip("idle",2,true,0,0.04),"inspect",clip("inspect",1.1,false,0,1.1),"return",clip("return",0.35,false,0,0.35))));
        m.put(Type.TAIL,rig(Type.TAIL,List.of("base","segment_1","segment_2","segment_3","tip"),Map.of("idle",clip("idle",2,true,0,0.18),"walk",clip("walk",0.65,true,0,0.65),"run",clip("run",0.38,true,0,0.38),"jump",clip("jump",0.8,false,0,0.8))));
        m.put(Type.CAPE,rig(Type.CAPE,List.of("cape_root","cape_mid","cape_tip"),Map.of("idle",clip("idle",2,true,0,0.12),"walk",clip("walk",0.8,true,0,0.3),"run",clip("run",0.5,true,0,0.55),"flutter",clip("flutter",0.6,true,0,0.7))));
        m.put(Type.WINGS,rig(Type.WINGS,List.of("wing_root_left","wing_tip_left","wing_root_right","wing_tip_right"),Map.of("idle",clip("idle",2,true,0,0.08),"flutter",clip("flutter",0.55,true,0,0.9),"fold",clip("fold",0.4,false,0,0.7))));
        m.put(Type.PET,rig(Type.PET,List.of("body","head","leg_fl","leg_fr","leg_bl","leg_br","tail"),Map.of("idle",clip("idle",2,true,0,0.1),"walk",clip("walk",0.8,true,0,0.45),"run",clip("run",0.45,true,0,0.7),"sleep",clip("sleep",2,true,0,0.15),"look",clip("look",1.2,false,0,0.8))));
        m.put(Type.CHARM,rig(Type.CHARM,List.of("mount","core","ring"),Map.of("idle",clip("idle",2,true,0,0.1),"hover",clip("hover",1.5,true,0,0.2),"pulse",clip("pulse",0.8,true,0,0.5))));
        return Collections.unmodifiableMap(m);
    }
    private static Rig rig(Type type,List<String> names,Map<String,Clip> clips){
        List<Part> parts=new ArrayList<>(); int parent=-1;
        for(String name:names){ parts.add(new Part(name,parent,box(0.08,0.08,0.08),List.of(new Triangle(0,1,2,"base"),new Triangle(0,2,3,"base")),Transform.identity())); parent=parts.size()-1; }
        return new Rig(type,parts,clips);
    }
    private static List<Vertex> box(double x,double y,double z){
        Vec3 n=new Vec3(0,1,0); return List.of(new Vertex(new Vec3(-x,-y,-z),n,0,0),new Vertex(new Vec3(x,-y,-z),n,1,0),new Vertex(new Vec3(x,y,-z),n,1,1),new Vertex(new Vec3(-x,y,-z),n,0,1));
    }
    private static Clip clip(String name,double duration,boolean loop,double from,double to){
        return new Clip(name,duration,loop,List.of(new Keyframe(from,Map.of()),new Keyframe(to,Map.of())));
    }
    /** Samples normalized time with linear transform interpolation; missing channels use identity. */
    public static PoseSample sample(Rig rig,String clipName,double elapsed){
        Clip clip=rig.clips().get(clipName); if(clip==null) clip=rig.clips().get("idle");
        double t=clip.loop()?((elapsed%clip.duration())+clip.duration())%clip.duration():Math.max(0,Math.min(clip.duration(),elapsed));
        double phase=(t/clip.duration())*Math.PI*2.0;
        Map<String,Transform> out=new LinkedHashMap<>();
        for(int i=0;i<rig.parts().size();i++) {
            Part p=rig.parts().get(i); double angle=0; Vec3 offset=Vec3.zero();
            switch(rig.type()) {
                case KNIFE -> { if(clipName.equals("inspect")) angle=Math.sin(Math.min(1.0,t/clip.duration())*Math.PI)*1.25; else if(clipName.equals("return")) angle=(1.0-t/clip.duration())*0.65; else angle=Math.sin(phase)*0.025; }
                case TAIL -> angle=Math.sin(phase-i*0.62)*(clipName.equals("run")?0.34:0.16);
                case CAPE -> angle=Math.sin(phase-i*0.45)*(clipName.equals("run")?0.48:0.22);
                case WINGS -> angle=Math.sin(phase)*(clipName.equals("flutter")?0.85:clipName.equals("fold")?0.35:0.08)*(i%2==0?1:-1);
                case PET -> { if(p.name().startsWith("leg_")) angle=Math.sin(phase+(i%2)*Math.PI)*(clipName.equals("run")?0.75:0.35); if(p.name().equals("head") && clipName.equals("look")) angle=0.45; }
                case CHARM -> { angle=Math.sin(phase)*0.12; offset=new Vec3(0,Math.sin(phase)*0.025,0); }
            }
            out.put(p.name(),new Transform(p.bindPose().translation().add(offset),new Vec3(angle,0,0),p.bindPose().scale()));
        }
        return new PoseSample(out);
    }
}
