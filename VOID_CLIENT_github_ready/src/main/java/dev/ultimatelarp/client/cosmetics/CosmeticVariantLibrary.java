package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.*;

/**
 * Stage 17 variant catalogue. Supplies distinct immutable 3D knife silhouettes,
 * pet species rigs, UV-ready vertices and reusable finish/material definitions.
 * This remains renderer-neutral: a Minecraft/Fabric adapter owns GPU upload and draw calls.
 */
public final class CosmeticVariantLibrary {
    private CosmeticVariantLibrary() {}

    public enum Finish { FACTORY, MATTE, CHROME, NEON, HOLOGRAPHIC, CARBON, FESTIVE }
    public record MaterialDefinition(String id, int baseRgb, int accentRgb, double roughness,
                                     double metallic, double emissive, String textureKey) {
        public MaterialDefinition {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Material id is required");
            if (roughness < 0 || roughness > 1 || metallic < 0 || metallic > 1 || emissive < 0 || emissive > 1)
                throw new IllegalArgumentException("Material values must be in [0,1]");
            textureKey = textureKey == null ? "void:cosmetic/default" : textureKey;
        }
    }
    public record Model(String id, Type type, Rig rig, Map<String, MaterialDefinition> materials,
                        Finish finish, int accentRgb) {
        public Model { materials = Map.copyOf(materials); }
    }

    private static final Map<String, MaterialDefinition> METALS = Map.of(
        "steel", mat("steel",0x9CA8B8,0xE7EEFA,.28,.88,.02,"void:cosmetic/steel"),
        "dark_steel", mat("dark_steel",0x303744,0x9CA8B8,.34,.82,.01,"void:cosmetic/dark_steel"),
        "gold", mat("gold",0xD6A83D,0xFFF0A8,.24,.9,.03,"void:cosmetic/gold"),
        "grip", mat("grip",0x25212C,0x6C5A83,.78,.08,0,"void:cosmetic/grip"),
        "blade", mat("blade",0xAAB8CA,0xF5FAFF,.2,.94,.04,"void:cosmetic/blade"),
        "fur", mat("fur",0xA77B55,0xE4C49D,.92,0,0,"void:cosmetic/fur"),
        "fabric", mat("fabric",0x49346D,0xB58BFF,.88,.02,0,"void:cosmetic/fabric"),
        "accent", mat("accent",0x8B45FF,0xE4C7FF,.3,.38,.35,"void:cosmetic/accent")
    );

    public static List<Model> standardKnives() {
        Rig clips = CosmeticRig3D.standardLibrary().get(Type.KNIFE);
        List<Model> out = new ArrayList<>();
        addKnife(out, clips, "butterfly", KnifeShape.BUTTERFLY, 0x9B65FF);
        addKnife(out, clips, "karambit", KnifeShape.KARAMBIT, 0xB66CFF);
        addKnife(out, clips, "m9_bayonet", KnifeShape.M9, 0x63D8FF);
        addKnife(out, clips, "bayonet", KnifeShape.BAYONET, 0xD5DCE8);
        addKnife(out, clips, "gut_knife", KnifeShape.GUT, 0xFFB36B);
        addKnife(out, clips, "talon", KnifeShape.TALON, 0x8FE3B0);
        return List.copyOf(out);
    }

    public static List<Model> standardPets() {
        Rig clips = CosmeticRig3D.standardLibrary().get(Type.PET);
        List<Model> out = new ArrayList<>();
        addPet(out, clips, "penguin", 0x303744, 0xF4F7FF, PetShape.PENGUIN);
        addPet(out, clips, "parrot", 0x28B77A, 0xF2C94C, PetShape.PARROT);
        addPet(out, clips, "baby_dragon", 0x7046B8, 0x9AEBFF, PetShape.DRAGON);
        addPet(out, clips, "cat", 0xB98B65, 0xF5D6A8, PetShape.CAT);
        addPet(out, clips, "dog", 0xA77B55, 0xE8D0A8, PetShape.DOG);
        addPet(out, clips, "fox", 0xD96B32, 0xFFF0D7, PetShape.FOX);
        addPet(out, clips, "rabbit", 0xD9D4D0, 0xF7B9D4, PetShape.RABBIT);
        return List.copyOf(out);
    }

    /** Variant-aware inspect/idle sampling: butterfly handles flip independently and curved blades roll. */
    public static PoseSample samplePose(Model model, String animation, double elapsed) {
        PoseSample base = CosmeticRig3D.sample(model.rig(), animation, elapsed);
        Map<String, Transform> pose = new LinkedHashMap<>(base.transforms());
        double t = Math.max(0, elapsed);
        double wave = Math.sin(t * (animation.equals("inspect") ? 15.0 : 3.2));
        if (model.id().equals("butterfly")) {
            double flip = animation.equals("inspect") ? wave * 2.2 : wave * .08;
            rotateZ(pose, "handle_left", flip);
            rotateZ(pose, "handle_right", -flip);
            rotateY(pose, "blade", animation.equals("inspect") ? wave * 1.4 : 0);
        } else if (model.id().equals("karambit") || model.id().equals("talon")) {
            rotateZ(pose, "blade", animation.equals("inspect") ? wave * .85 : wave * .035);
        } else if (model.id().equals("m9_bayonet") && animation.equals("inspect")) {
            rotateY(pose, "blade", wave * .32);
        }
        return new PoseSample(pose);
    }
    private static void rotateZ(Map<String,Transform> pose,String name,double amount) {
        Transform old=pose.get(name); if(old!=null) pose.put(name,new Transform(old.translation(),new Vec3(old.rotation().x(),old.rotation().y(),old.rotation().z()+amount),old.scale()));
    }
    private static void rotateY(Map<String,Transform> pose,String name,double amount) {
        Transform old=pose.get(name); if(old!=null) pose.put(name,new Transform(old.translation(),new Vec3(old.rotation().x(),old.rotation().y()+amount,old.rotation().z()),old.scale()));
    }

    public static Model withFinish(Model source, Finish finish, int accentRgb) {
        Objects.requireNonNull(source); Objects.requireNonNull(finish);
        Map<String, MaterialDefinition> materials = new LinkedHashMap<>(source.materials());
        MaterialDefinition blade = materials.get("blade");
        if (blade != null) {
            double roughness = switch (finish) { case MATTE -> .82; case CHROME -> .12; case HOLOGRAPHIC -> .18; default -> blade.roughness(); };
            double metallic = finish == Finish.MATTE ? .25 : finish == Finish.FACTORY ? .7 : .96;
            double emissive = finish == Finish.NEON || finish == Finish.HOLOGRAPHIC ? .7 : finish == Finish.FESTIVE ? .18 : blade.emissive();
            materials.put("blade", new MaterialDefinition("blade_" + finish.name().toLowerCase(Locale.ROOT),
                blade.baseRgb(), accentRgb & 0xFFFFFF, roughness, metallic, emissive,
                "void:cosmetic/finish/" + finish.name().toLowerCase(Locale.ROOT)));
        }
        materials.put("accent", mat("accent", accentRgb, accentRgb, .3, .4,
            finish == Finish.NEON || finish == Finish.HOLOGRAPHIC ? .8 : .12, "void:cosmetic/accent"));
        return new Model(source.id(), source.type(), source.rig(), materials, finish, accentRgb & 0xFFFFFF);
    }

    private enum KnifeShape { BUTTERFLY, KARAMBIT, M9, BAYONET, GUT, TALON }
    private enum PetShape { PENGUIN, PARROT, DRAGON, CAT, DOG, FOX, RABBIT }

    private static void addKnife(List<Model> out, Rig clips, String id, KnifeShape shape, int accent) {
        List<Part> parts = new ArrayList<>();
        if (shape == KnifeShape.BUTTERFLY) {
            parts.add(part("handle_left", -1, box(-.055,-.25,-.045,.055,.18,.045,"grip"), at(-.07,-.04,0)));
            parts.add(part("handle_right", -1, box(-.055,-.25,-.045,.055,.18,.045,"grip"), at(.07,-.04,0)));
            parts.add(part("pivot", -1, cylinder(.055,.035,12,"gold"), at(0,.18,0)));
            parts.add(part("blade", 2, blade(shape), at(0,.20,0)));
        } else {
            parts.add(part("handle", -1, box(-.052,-.22,-.04,.052,.22,.04,"grip"), Transform.identity()));
            parts.add(part("guard", 0, box(-.15,-.035,-.045,.15,.035,.045,"steel"), at(0,.23,0)));
            parts.add(part("blade", 1, blade(shape), at(0,.48,0)));
            if (shape == KnifeShape.KARAMBIT || shape == KnifeShape.TALON)
                parts.add(part("pommel_ring", 0, torus(.075,.018,16,6), at(0,-.23,0)));
        }
        Map<String, MaterialDefinition> mats = new LinkedHashMap<>(METALS);
        mats.put("accent", mat("accent",accent,accent,.3,.4,.35,"void:cosmetic/accent"));
        out.add(new Model(id, Type.KNIFE, new Rig(Type.KNIFE, parts, clips.clips()), mats, Finish.FACTORY, accent));
    }

    private static List<Vertex> blade(KnifeShape shape) {
        return switch (shape) {
            case KARAMBIT -> indexed(new Vec3[]{new Vec3(-.12,0,0),new Vec3(.12,0,0),new Vec3(.22,.22,0),new Vec3(.18,.48,0),new Vec3(.02,.72,0),new Vec3(-.08,.55,0),new Vec3(.06,.30,0)},
                new int[][]{{0,1,2},{0,2,6},{6,2,3},{6,3,5},{5,3,4}},"blade");
            case TALON -> indexed(new Vec3[]{new Vec3(-.1,0,0),new Vec3(.1,0,0),new Vec3(.15,.24,0),new Vec3(.02,.56,0),new Vec3(-.13,.72,0),new Vec3(-.04,.36,0)},
                new int[][]{{0,1,2},{0,2,5},{5,2,3},{5,3,4}},"blade");
            case GUT -> indexed(new Vec3[]{new Vec3(-.1,0,0),new Vec3(.1,0,0),new Vec3(.13,.5,0),new Vec3(.02,.62,0),new Vec3(-.16,.5,0),new Vec3(-.04,.35,0)},
                new int[][]{{0,1,2},{0,2,5},{5,2,3},{5,3,4}},"blade");
            case M9 -> indexed(new Vec3[]{new Vec3(-.075,0,-.025),new Vec3(.075,0,-.025),new Vec3(.065,.65,-.01),new Vec3(0,.86,0),new Vec3(-.065,.65,.01),new Vec3(-.075,0,.025),new Vec3(.075,0,.025)},
                new int[][]{{0,1,2},{0,2,4},{0,4,5},{1,6,2},{5,4,3},{4,2,3},{2,6,3}},"blade");
            case BAYONET -> indexed(new Vec3[]{new Vec3(-.06,0,0),new Vec3(.06,0,0),new Vec3(.045,.72,0),new Vec3(0,.9,0),new Vec3(-.045,.72,0)},
                new int[][]{{0,1,2},{0,2,4},{2,3,4}},"blade");
            case BUTTERFLY -> indexed(new Vec3[]{new Vec3(-.07,0,0),new Vec3(.07,0,0),new Vec3(.045,.66,0),new Vec3(0,.82,0),new Vec3(-.045,.66,0)},
                new int[][]{{0,1,2},{0,2,4},{2,3,4}},"blade");
        };
    }

    private static void addPet(List<Model> out, Rig clips, String id, int fur, int accent, PetShape shape) {
        List<Part> p = new ArrayList<>();
        p.add(part("body",-1,box(-.20,-.16,-.28,.20,.16,.28,"fur"),Transform.identity()));
        p.add(part("head",0,box(-.15,-.15,-.15,.15,.15,.15,"fur"),at(0,.12,-.32)));
        p.add(part("leg_front_left",0,box(-.045,-.14,-.045,.045,.14,.045,"fur"),at(-.12,-.22,-.18)));
        p.add(part("leg_front_right",0,box(-.045,-.14,-.045,.045,.14,.045,"fur"),at(.12,-.22,-.18)));
        p.add(part("leg_back_left",0,box(-.045,-.14,-.045,.045,.14,.045,"fur"),at(-.12,-.22,.18)));
        p.add(part("leg_back_right",0,box(-.045,-.14,-.045,.045,.14,.045,"fur"),at(.12,-.22,.18)));
        switch (shape) {
            case PENGUIN -> { p.add(part("belly",0,box(-.14,-.12,-.035,.14,.12,.035,"accent"),at(0,-.01,-.285))); p.add(part("beak",1,cone(.055,.12,"gold"),at(0,-.01,-.19))); p.add(part("wing_left",0,box(-.045,-.16,-.07,.045,.16,.07,"dark_steel"),at(-.22,0,0))); p.add(part("wing_right",0,box(-.045,-.16,-.07,.045,.16,.07,"dark_steel"),at(.22,0,0))); }
            case PARROT -> { p.add(part("crest",1,cone(.08,.18,"accent"),at(0,.18,0))); p.add(part("beak",1,cone(.07,.12,"gold"),at(0,-.02,-.18))); p.add(part("wing_left",0,wing(1),at(-.18,0,0))); p.add(part("wing_right",0,wing(-1),at(.18,0,0))); }
            case DRAGON -> { p.add(part("snout",1,box(-.10,-.07,-.14,.10,.07,.08,"accent"),at(0,-.03,-.17))); p.add(part("horn_left",1,cone(.045,.16,"gold"),at(-.10,.14,.02))); p.add(part("horn_right",1,cone(.045,.16,"gold"),at(.10,.14,.02))); p.add(part("wing_left",0,wing(1),at(-.19,.10,.02))); p.add(part("wing_right",0,wing(-1),at(.19,.10,.02))); }
            case CAT -> { p.add(part("ear_left",1,cone(.07,.17,"fur"),at(-.10,.17,0))); p.add(part("ear_right",1,cone(.07,.17,"fur"),at(.10,.17,0))); p.add(part("tail",0,octa(.07,.025,.42,"fur"),at(0,.04,.28))); }
            case DOG -> { p.add(part("ear_left",1,box(-.07,-.16,-.04,.02,.08,.04,"fur"),at(-.14,.04,.02))); p.add(part("ear_right",1,box(-.02,-.16,-.04,.07,.08,.04,"fur"),at(.14,.04,.02))); p.add(part("muzzle",1,box(-.09,-.07,-.08,.09,.04,.04,"accent"),at(0,-.06,-.16))); p.add(part("tail",0,octa(.07,.025,.32,"fur"),at(0,.08,.28))); }
            case FOX -> { p.add(part("ear_left",1,cone(.065,.2,"accent"),at(-.10,.16,0))); p.add(part("ear_right",1,cone(.065,.2,"accent"),at(.10,.16,0))); p.add(part("muzzle",1,cone(.07,.17,"accent"),at(0,-.04,-.18))); p.add(part("tail",0,octa(.11,.025,.46,"accent"),at(0,.05,.29))); }
            case RABBIT -> { p.add(part("ear_left",1,box(-.045,0,-.035,.045,.34,.035,"fur"),at(-.09,.20,0))); p.add(part("ear_right",1,box(-.045,0,-.035,.045,.34,.035,"fur"),at(.09,.20,0))); p.add(part("tail",0,sphere(.09,8,5,"accent"),at(0,-.02,.29))); }
        }
        Map<String,MaterialDefinition> mats = new LinkedHashMap<>(METALS);
        mats.put("fur",mat("fur",fur,accent,.92,0,0,"void:cosmetic/pets/"+id));
        mats.put("accent",mat("accent",accent,fur,.55,.08,.03,"void:cosmetic/pets/"+id+"_accent"));
        out.add(new Model(id,Type.PET,new Rig(Type.PET,p,clips.clips()),mats,Finish.FACTORY,accent));
    }

    private static MaterialDefinition mat(String id,int base,int accent,double rough,double metal,double glow,String texture){
        return new MaterialDefinition(id,base&0xFFFFFF,accent&0xFFFFFF,rough,metal,glow,texture);
    }
    private static Part part(String name,int parent,List<Vertex> vertices,Transform pose){
        List<Triangle> triangles=new ArrayList<>(); for(int i=0;i+2<vertices.size();i+=3) triangles.add(new Triangle(i,i+1,i+2,"surface"));
        return new Part(name,parent,vertices,triangles,pose);
    }
    private static Transform at(double x,double y,double z){return new Transform(new Vec3(x,y,z),Vec3.zero(),new Vec3(1,1,1));}
    private static List<Vertex> box(double x0,double y0,double z0,double x1,double y1,double z1,String material){
        Vec3[] c={new Vec3(x0,y0,z0),new Vec3(x1,y0,z0),new Vec3(x1,y1,z0),new Vec3(x0,y1,z0),new Vec3(x0,y0,z1),new Vec3(x1,y0,z1),new Vec3(x1,y1,z1),new Vec3(x0,y1,z1)};
        int[][] f={{0,2,1,0,3,2},{4,5,6,4,6,7},{0,1,5,0,5,4},{3,7,6,3,6,2},{0,4,7,0,7,3},{1,2,6,1,6,5}};
        List<Vertex> out=new ArrayList<>(); for(int[] face:f)for(int i:face)out.add(v(c[i],material)); return normals(out);
    }
    private static List<Vertex> indexed(Vec3[] points,int[][] faces,String material){List<Vertex> out=new ArrayList<>();for(int[] f:faces)for(int i:f)out.add(v(points[i],material));return normals(out);}
    private static List<Vertex> cylinder(double radius,double depth,int sides,String material){List<Vertex> out=new ArrayList<>();for(int i=0;i<sides;i++){double a=i*Math.PI*2/sides,b=(i+1)*Math.PI*2/sides;Vec3 p0=new Vec3(Math.cos(a)*radius,-depth,Math.sin(a)*radius),p1=new Vec3(Math.cos(b)*radius,-depth,Math.sin(b)*radius),p2=new Vec3(Math.cos(b)*radius,depth,Math.sin(b)*radius),p3=new Vec3(Math.cos(a)*radius,depth,Math.sin(a)*radius);out.addAll(indexed(new Vec3[]{p0,p1,p2,p3},new int[][]{{0,1,2},{0,2,3}},material));}return out;}
    private static List<Vertex> cone(double radius,double height,String material){return indexed(new Vec3[]{new Vec3(-radius,0,-radius),new Vec3(radius,0,-radius),new Vec3(radius,0,radius),new Vec3(-radius,0,radius),new Vec3(0,height,0)},new int[][]{{0,1,4},{1,2,4},{2,3,4},{3,0,4}},material);}
    private static List<Vertex> octa(double r0,double r1,double length,String material){List<Vertex> out=new ArrayList<>();for(int i=0;i<8;i++){double a=i*Math.PI/4,b=(i+1)*Math.PI/4;Vec3 a0=new Vec3(Math.cos(a)*r0,0,Math.sin(a)*r0),b0=new Vec3(Math.cos(b)*r0,0,Math.sin(b)*r0),a1=new Vec3(Math.cos(a)*r1,-length,Math.sin(a)*r1),b1=new Vec3(Math.cos(b)*r1,-length,Math.sin(b)*r1);out.addAll(indexed(new Vec3[]{a0,b0,b1,a1},new int[][]{{0,1,2},{0,2,3}},material));}return out;}
    private static List<Vertex> sphere(double radius,int rings,int segments,String material){List<Vertex> out=new ArrayList<>();for(int y=0;y<rings;y++){double p0=-Math.PI/2+Math.PI*y/rings,p1=-Math.PI/2+Math.PI*(y+1)/rings;for(int x=0;x<segments;x++){double a=2*Math.PI*x/segments,b=2*Math.PI*(x+1)/segments;Vec3 p00=spherePoint(radius,p0,a),p10=spherePoint(radius,p0,b),p11=spherePoint(radius,p1,b),p01=spherePoint(radius,p1,a);out.addAll(indexed(new Vec3[]{p00,p10,p11,p01},new int[][]{{0,1,2},{0,2,3}},material));}}return out;}
    private static Vec3 spherePoint(double r,double p,double a){return new Vec3(r*Math.cos(p)*Math.cos(a),r*Math.sin(p),r*Math.cos(p)*Math.sin(a));}
    private static List<Vertex> torus(double radius,double tube,int major,int minor){List<Vertex> out=new ArrayList<>();for(int i=0;i<major;i++){double a=i*2*Math.PI/major,b=(i+1)*2*Math.PI/major;for(int j=0;j<minor;j++){double c=j*2*Math.PI/minor,d=(j+1)*2*Math.PI/minor;Vec3 p0=torusPoint(radius,tube,a,c),p1=torusPoint(radius,tube,b,c),p2=torusPoint(radius,tube,b,d),p3=torusPoint(radius,tube,a,d);out.addAll(indexed(new Vec3[]{p0,p1,p2,p3},new int[][]{{0,1,2},{0,2,3}},"gold"));}}return out;}
    private static Vec3 torusPoint(double r,double t,double a,double b){double q=r+t*Math.cos(b);return new Vec3(q*Math.cos(a),t*Math.sin(b),q*Math.sin(a));}
    private static List<Vertex> wing(int side){double s=side;return indexed(new Vec3[]{new Vec3(0,0,0),new Vec3(s*.28,.30,0),new Vec3(s*.65,.12,0),new Vec3(s*.38,-.24,0),new Vec3(s*.25,.02,.06)},new int[][]{{0,1,4},{1,2,4},{2,3,4},{3,0,4}},"accent");}
    private static Vertex v(Vec3 p,String material){return new Vertex(p,new Vec3(0,1,0),p.x()+.5,p.y()+.5);}
    /** Recomputes a flat normal per triangle and retains deterministic planar UVs. */
    private static List<Vertex> normals(List<Vertex> input){List<Vertex> out=new ArrayList<>(input.size());for(int i=0;i+2<input.size();i+=3){Vec3 a=input.get(i).position(),b=input.get(i+1).position(),c=input.get(i+2).position();Vec3 ab=b.add(a.scale(-1)),ac=c.add(a.scale(-1));Vec3 n=new Vec3(ab.y()*ac.z()-ab.z()*ac.y(),ab.z()*ac.x()-ab.x()*ac.z(),ab.x()*ac.y()-ab.y()*ac.x());double len=Math.sqrt(n.x()*n.x()+n.y()*n.y()+n.z()*n.z());if(len>1e-9)n=n.scale(1/len);else n=new Vec3(0,1,0);for(int j=0;j<3;j++){Vertex old=input.get(i+j);out.add(new Vertex(old.position(),n,old.u(),old.v()));}}return List.copyOf(out);}
}
