package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.*;

/** Small reusable 3D seasonal accessory catalogue; all geometry is immutable and renderer-neutral. */
public final class SeasonalCosmeticLibrary {
    private SeasonalCosmeticLibrary() {}
    public enum Season { CHRISTMAS, EASTER, HALLOWEEN, VALENTINES, SUMMER, WINTER }
    public record Accessory(String id, Season season, String anchor, List<Vertex> vertices,
                            List<Triangle> triangles, int baseRgb, int accentRgb, boolean animated) {
        public Accessory { vertices=List.copyOf(vertices); triangles=List.copyOf(triangles); }
    }
    private static final List<Accessory> ITEMS=List.of(
        hat("christmas_hat",Season.CHRISTMAS,0xB82036,0xF5F2EA,true),
        antlers("winter_antlers",Season.WINTER,0x8B5A35,0xD6B48A),
        ears("easter_bunny_ears",Season.EASTER,0xF0D8E5,0xD98DB5),
        hat("pumpkin_cap",Season.HALLOWEEN,0xE87524,0x34213F,false),
        heart("valentine_heart",Season.VALENTINES,0xE84A78,0xFFC1D4),
        hat("summer_sun_hat",Season.SUMMER,0xE9C45D,0xFFF0B2,false),
        ears("winter_earmuffs",Season.WINTER,0x8B65C8,0xD8C8FF)
    );
    public static List<Accessory> all(){return ITEMS;}
    public static List<Accessory> forSeason(Season season){return ITEMS.stream().filter(a->a.season()==season).toList();}
    public static Optional<Accessory> find(String id){return ITEMS.stream().filter(a->a.id().equals(id)).findFirst();}

    /** Bob-and-tilt motion makes the dangling hat tip visibly move without a renderer dependency. */
    public static PoseSample sampleAccessory(Accessory item,double elapsedSeconds) {
        double t=Double.isFinite(elapsedSeconds)?Math.max(0,elapsedSeconds):0;
        double bob=item.animated()?Math.sin(t*4.8)*.10:0;
        double tilt=item.animated()?Math.sin(t*3.1)*.18:0;
        Transform root=new Transform(new Vec3(0,bob,0),new Vec3(0,0,tilt),new Vec3(1,1,1));
        Transform tip=new Transform(new Vec3(0,-.18,0),new Vec3(tilt*.7,0,tilt*1.5),new Vec3(1,1,1));
        return new PoseSample(Map.of("accessory_root",root,"dangling_tip",tip));
    }
    private static Accessory hat(String id,Season s,int base,int accent,boolean animated){
        List<Vertex> v=new ArrayList<>(); addBox(v,-.18,0,-.16,.18,.09,.16); addCone(v,.16,.34,.0,.08,0);
        addSphere(v,.065,.37,0,0); return make(id,s,"HEAD",v,base,accent,animated);
    }
    private static Accessory antlers(String id,Season s,int base,int accent){
        List<Vertex> v=new ArrayList<>(); addBox(v,-.22,0,-.035,-.15,.30,.035); addBox(v,.15,0,-.035,.22,.30,.035);
        addBox(v,-.29,.17,-.035,-.16,.23,.035); addBox(v,.16,.17,-.035,.29,.23,.035);
        return make(id,s,"HEAD",v,base,accent,false);
    }
    private static Accessory ears(String id,Season s,int base,int accent){
        List<Vertex> v=new ArrayList<>(); addBox(v,-.16,0,-.045,-.06,.40,.045); addBox(v,.06,0,-.045,.16,.40,.045);
        return make(id,s,"HEAD",v,base,accent,false);
    }
    private static Accessory heart(String id,Season s,int base,int accent){
        List<Vertex> v=new ArrayList<>();
        Vec3 top=new Vec3(0,.27,0),left=new Vec3(-.22,.13,0),right=new Vec3(.22,.13,0),bottom=new Vec3(0,-.22,0),lobeL=new Vec3(-.16,.34,0),lobeR=new Vec3(.16,.34,0);
        tri(v,lobeL,left,top);tri(v,left,bottom,top);tri(v,top,bottom,right);tri(v,top,right,lobeR);
        return make(id,s,"CHEST",v,base,accent,false);
    }
    private static Accessory make(String id,Season s,String anchor,List<Vertex> v,int base,int accent,boolean animated){
        List<Triangle> t=new ArrayList<>();for(int i=0;i+2<v.size();i+=3)t.add(new Triangle(i,i+1,i+2,"seasonal"));
        return new Accessory(id,s,anchor,v,t,base,accent,animated);
    }
    private static void addBox(List<Vertex> out,double x0,double y0,double z0,double x1,double y1,double z1){
        Vec3[] p={new Vec3(x0,y0,z0),new Vec3(x1,y0,z0),new Vec3(x1,y1,z0),new Vec3(x0,y1,z0),new Vec3(x0,y0,z1),new Vec3(x1,y0,z1),new Vec3(x1,y1,z1),new Vec3(x0,y1,z1)};
        int[][] f={{0,2,1},{0,3,2},{4,5,6},{4,6,7},{0,1,5},{0,5,4},{3,7,6},{3,6,2},{0,4,7},{0,7,3},{1,2,6},{1,6,5}};
        for(int[] q:f)tri(out,p[q[0]],p[q[1]],p[q[2]]);
    }
    private static void addCone(List<Vertex> out,double r,double h,double x,double y,double z){
        Vec3 tip=new Vec3(x,y+h,z);int n=12;for(int i=0;i<n;i++){double a=i*Math.PI*2/n,b=(i+1)*Math.PI*2/n;tri(out,new Vec3(x+Math.cos(a)*r,y,z+Math.sin(a)*r),new Vec3(x+Math.cos(b)*r,y,z+Math.sin(b)*r),tip);}
    }
    private static void addSphere(List<Vertex> out,double r,double y,double x,double z){
        Vec3 c=new Vec3(x,y,z);for(int i=0;i<8;i++){double a=i*Math.PI/4,b=(i+1)*Math.PI/4;tri(out,c,new Vec3(x+Math.cos(a)*r,y,z+Math.sin(a)*r),new Vec3(x+Math.cos(b)*r,y,z+Math.sin(b)*r));}
    }
    private static void tri(List<Vertex> out,Vec3 a,Vec3 b,Vec3 c){
        Vec3 ab=b.add(a.scale(-1)),ac=c.add(a.scale(-1));Vec3 n=new Vec3(ab.y()*ac.z()-ab.z()*ac.y(),ab.z()*ac.x()-ab.x()*ac.z(),ab.x()*ac.y()-ab.y()*ac.x());
        double len=Math.sqrt(n.x()*n.x()+n.y()*n.y()+n.z()*n.z());if(len>1e-9)n=n.scale(1/len);else n=new Vec3(0,1,0);
        out.add(new Vertex(a,n,0,0));out.add(new Vertex(b,n,1,0));out.add(new Vertex(c,n,.5,1));
    }
}
