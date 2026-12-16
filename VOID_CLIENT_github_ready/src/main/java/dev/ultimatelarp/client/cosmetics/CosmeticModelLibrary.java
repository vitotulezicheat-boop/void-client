package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.*;

/** Authored low-poly 3D meshes for the reusable cosmetic rig families. Geometry is immutable. */
public final class CosmeticModelLibrary {
    private CosmeticModelLibrary() {}

    /** Detailed model set paired with the existing animation clips and stable part names. */
    public static Map<Type, Rig> standardRigs() {
        Map<Type, Rig> animated = CosmeticRig3D.standardLibrary();
        EnumMap<Type, Rig> out = new EnumMap<>(Type.class);
        for (Type type : Type.values()) {
            Rig base = animated.get(type);
            List<Part> parts = switch (type) {
                case KNIFE -> knife(); case TAIL -> tail(); case CAPE -> cape();
                case WINGS -> wings(); case PET -> pet(); case CHARM -> charm();
            };
            out.put(type, new Rig(type, parts, base.clips()));
        }
        return Collections.unmodifiableMap(out);
    }

    private static List<Part> knife() {
        List<Part> p = new ArrayList<>();
        p.add(part("handle", -1, box(-.045,-.20,-.035,.045,.20,.035,"grip"), Transform.identity()));
        p.add(part("guard", 0, box(-.15,-.035,-.045,.15,.035,.045,"metal"), at(0,.22,0)));
        p.add(part("blade", 1, bladeMesh(), at(0,.49,0)));
        return p;
    }
    private static List<Part> tail() {
        List<Part> p = new ArrayList<>(); int parent=-1;
        String[] names={"base","segment_1","segment_2","segment_3","tip"};
        double[] radii={.095,.082,.068,.052,.025};
        for(int i=0;i<names.length;i++) { p.add(part(names[i],parent,octaSegment(radii[i],radii[Math.min(i+1,4)],.20),at(0,-.16,0))); parent=i; }
        return p;
    }
    private static List<Part> cape() {
        List<Part> p=new ArrayList<>();
        p.add(part("cape_root",-1,clothPanel(0.48,0.42,0.0),Transform.identity()));
        p.add(part("cape_mid",0,clothPanel(0.46,0.42,0.035),at(0,-.40,0)));
        p.add(part("cape_tip",1,clothPanel(0.42,0.38,0.07),at(0,-.40,0)));
        return p;
    }
    private static List<Part> wings() {
        List<Part> p=new ArrayList<>();
        p.add(part("wing_root_left",-1,wingMesh(1),at(-.12,0,0)));
        p.add(part("wing_tip_left",0,wingMesh(.62),at(-.40,0,0)));
        p.add(part("wing_root_right",-1,wingMesh(1),at(.12,0,0)));
        p.add(part("wing_tip_right",2,wingMesh(.62),at(.40,0,0)));
        return p;
    }
    private static List<Part> pet() {
        List<Part> p=new ArrayList<>();
        p.add(part("body",-1,box(-.22,-.13,-.30,.22,.13,.30,"fur"),Transform.identity()));
        p.add(part("head",0,box(-.16,-.16,-.15,.16,.16,.15,"fur"),at(0,.12,-.36)));
        p.add(part("leg_fl",0,box(-.055,-.15,-.055,.055,.15,.055,"fur"),at(-.13,-.23,-.20)));
        p.add(part("leg_fr",0,box(-.055,-.15,-.055,.055,.15,.055,"fur"),at(.13,-.23,-.20)));
        p.add(part("leg_bl",0,box(-.055,-.15,-.055,.055,.15,.055,"fur"),at(-.13,-.23,.20)));
        p.add(part("leg_br",0,box(-.055,-.15,-.055,.055,.15,.055,"fur"),at(.13,-.23,.20)));
        p.add(part("tail",0,octaSegment(.07,.025,.22),at(0,.02,.30)));
        return p;
    }
    private static List<Part> charm() {
        return List.of(part("mount",-1,box(-.08,-.035,-.025,.08,.035,.025,"metal"),Transform.identity()),
                part("core",0,octaSegment(.105,.105,.18),at(0,-.13,0)),
                part("ring",1,torus(.17,.018,12,6),at(0,0,0)));
    }

    private static Part part(String name,int parent,List<Vertex> v,Transform pose) {
        List<Triangle> t=new ArrayList<>();
        // Mesh builders emit faces as triangle triples encoded by consecutive vertex groups.
        for(int i=0;i+2<v.size();i+=3) t.add(new Triangle(i,i+1,i+2, "surface"));
        return new Part(name,parent,v,t,pose);
    }
    private static Transform at(double x,double y,double z){return new Transform(new Vec3(x,y,z),Vec3.zero(),new Vec3(1,1,1));}
    private static List<Vertex> box(double x0,double y0,double z0,double x1,double y1,double z1,String mat) {
        Vec3[] c={new Vec3(x0,y0,z0),new Vec3(x1,y0,z0),new Vec3(x1,y1,z0),new Vec3(x0,y1,z0),new Vec3(x0,y0,z1),new Vec3(x1,y0,z1),new Vec3(x1,y1,z1),new Vec3(x0,y1,z1)};
        int[][] f={{0,2,1,0,3,2},{4,5,6,4,6,7},{0,1,5,0,5,4},{3,7,6,3,6,2},{0,4,7,0,7,3},{1,2,6,1,6,5}};
        List<Vertex> v=new ArrayList<>(); for(int[] face:f) for(int idx:face) v.add(vertex(c[idx],mat)); return v;
    }
    private static List<Vertex> bladeMesh(){
        Vec3[] c={new Vec3(-.055,0,-.025),new Vec3(.055,0,-.025),new Vec3(.035,.72,-.012),new Vec3(0,.84,0),new Vec3(-.035,.72,.012),new Vec3(-.055,0,.025),new Vec3(.055,0,.025)};
        int[][] f={{0,1,2},{0,2,4},{0,4,5},{1,6,2},{5,4,3},{4,2,3},{2,6,3},{0,5,6},{0,6,1}};
        return indexed(c,f,"blade");
    }
    private static List<Vertex> octaSegment(double r0,double r1,double length){
        int sides=8; List<Vec3> c=new ArrayList<>();
        for(int i=0;i<sides;i++){double a=2*Math.PI*i/sides;c.add(new Vec3(Math.cos(a)*r0,0,Math.sin(a)*r0));}
        for(int i=0;i<sides;i++){double a=2*Math.PI*i/sides;c.add(new Vec3(Math.cos(a)*r1,-length,Math.sin(a)*r1));}
        List<Vertex> v=new ArrayList<>(); for(int i=0;i<sides;i++){int j=(i+1)%sides; addTri(v,c.get(i),c.get(j),c.get(sides+j));addTri(v,c.get(i),c.get(sides+j),c.get(sides+i));}
        return v;
    }
    private static List<Vertex> clothPanel(double width,double height,double curve){
        List<Vertex> v=new ArrayList<>(); int rows=4,cols=6;
        for(int y=0;y<rows;y++) for(int x=0;x<cols;x++){
            double px=((double)x/(cols-1)-.5)*width, py=-((double)y/(rows-1))*height;
            double pz=curve*Math.pow((double)y/(rows-1),2)+.018*Math.sin(x*Math.PI/(cols-1));
            v.add(vertex(new Vec3(px,py,pz),"fabric"));
        }
        List<Vertex> tri=new ArrayList<>(); for(int y=0;y<rows-1;y++)for(int x=0;x<cols-1;x++){int a=y*cols+x,b=a+1,c=a+cols,d=c+1;tri.add(v.get(a));tri.add(v.get(c));tri.add(v.get(b));tri.add(v.get(b));tri.add(v.get(c));tri.add(v.get(d));} return tri;
    }
    private static List<Vertex> wingMesh(double scale){
        Vec3 root=new Vec3(0,0,0), tip=new Vec3(-.62*scale,.18*scale,0), upper=new Vec3(-.25*scale,.38*scale,.025), lower=new Vec3(-.35*scale,-.25*scale,.025), mid=new Vec3(-.30*scale,.02*scale,.10);
        return indexed(new Vec3[]{root,upper,tip,lower,mid},new int[][]{{0,1,4},{1,2,4},{2,3,4},{3,0,4}},"membrane");
    }
    private static List<Vertex> torus(double radius,double tube,int major,int minor){
        List<Vertex> v=new ArrayList<>();
        for(int i=0;i<major;i++){double a=2*Math.PI*i/major,b=2*Math.PI*(i+1)/major;for(int j=0;j<minor;j++){double c=2*Math.PI*j/minor,d=2*Math.PI*(j+1)/minor;Vec3 p00=torusPoint(radius,tube,a,c),p10=torusPoint(radius,tube,b,c),p11=torusPoint(radius,tube,b,d),p01=torusPoint(radius,tube,a,d);addTri(v,p00,p10,p11);addTri(v,p00,p11,p01);}}
        return v;
    }
    private static Vec3 torusPoint(double r,double t,double a,double b){double q=r+t*Math.cos(b);return new Vec3(q*Math.cos(a),t*Math.sin(b),q*Math.sin(a));}
    private static List<Vertex> indexed(Vec3[] points,int[][] faces,String material){List<Vertex> v=new ArrayList<>();for(int[] f:faces)addTri(v,points[f[0]],points[f[1]],points[f[2]]);return v;}
    private static void addTri(List<Vertex> v,Vec3 a,Vec3 b,Vec3 c){v.add(vertex(a,"surface"));v.add(vertex(b,"surface"));v.add(vertex(c,"surface"));}
    private static Vertex vertex(Vec3 p,String material){return new Vertex(p,new Vec3(0,1,0),0,0);}
}
