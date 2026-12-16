package dev.ultimatelarp.client;

import java.util.ArrayList;
import java.util.List;

/** Renderer-independent skeleton line/joint geometry. Pose coordinates are world-space. */
public final class SkeletonGeometry {
    private SkeletonGeometry() {}
    public enum Style { FLAT_STICK, ARTICULATED_3D }
    public record Vec3(double x, double y, double z) {
        public Vec3 add(double dx,double dy,double dz){ return new Vec3(x+dx,y+dy,z+dz); }
        public double distance(Vec3 p){ double a=x-p.x,b=y-p.y,c=z-p.z; return Math.sqrt(a*a+b*b+c*c); }
    }
    public record Bone(Vec3 from, Vec3 to, int argb, float thickness, String layer) {}
    public record Joint(Vec3 center, double radius, int argb, String layer) {}
    public record Geometry(List<Bone> bones, List<Joint> joints) {
        public Geometry { bones=List.copyOf(bones); joints=List.copyOf(joints); }
    }
    /** Joint positions required from the entity pose adapter. */
    public record Pose(Vec3 head, Vec3 neck, Vec3 chest, Vec3 pelvis,
                       Vec3 leftShoulder, Vec3 leftElbow, Vec3 leftHand,
                       Vec3 rightShoulder, Vec3 rightElbow, Vec3 rightHand,
                       Vec3 leftHip, Vec3 leftKnee, Vec3 leftFoot,
                       Vec3 rightHip, Vec3 rightKnee, Vec3 rightFoot) {}
    public record Options(Style style, int color, int outlineColor, int fillColor,
                          float thickness, double jointRadius, boolean glow,
                          boolean outline, boolean fill, float opacity) {
        public Options {
            style = style == null ? Style.ARTICULATED_3D : style;
            thickness = clamp(thickness, 0.5f, 8f);
            jointRadius = Math.max(0.008, Math.min(0.12, jointRadius));
            opacity = clamp(opacity, 0f, 1f);
        }
        public static Options defaults() {
            return new Options(Style.ARTICULATED_3D, 0xFFB45CFF, 0xFF180A24,
                    0x665D2A80, 2.2f, 0.035, true, true, false, 1f);
        }
    }

    public static Geometry build(Pose p, Options o) {
        if (p == null || o == null) throw new IllegalArgumentException("Pose and options are required");
        List<Bone> bones = new ArrayList<>();
        List<Joint> joints = new ArrayList<>();
        int main = withOpacity(o.color(), o.opacity());
        int outline = withOpacity(o.outlineColor(), o.opacity());
        int fill = withOpacity(o.fillColor(), o.opacity());
        link(bones,p.head(),p.neck(),main,o,"head-neck");
        link(bones,p.neck(),p.chest(),main,o,"spine-upper");
        link(bones,p.chest(),p.pelvis(),main,o,"spine-lower");
        link(bones,p.neck(),p.leftShoulder(),main,o,"left-clavicle");
        link(bones,p.neck(),p.rightShoulder(),main,o,"right-clavicle");
        link(bones,p.leftShoulder(),p.leftElbow(),main,o,"left-upper-arm");
        link(bones,p.leftElbow(),p.leftHand(),main,o,"left-forearm");
        link(bones,p.rightShoulder(),p.rightElbow(),main,o,"right-upper-arm");
        link(bones,p.rightElbow(),p.rightHand(),main,o,"right-forearm");
        link(bones,p.pelvis(),p.leftHip(),main,o,"left-hip");
        link(bones,p.pelvis(),p.rightHip(),main,o,"right-hip");
        link(bones,p.leftHip(),p.leftKnee(),main,o,"left-thigh");
        link(bones,p.leftKnee(),p.leftFoot(),main,o,"left-shin");
        link(bones,p.rightHip(),p.rightKnee(),main,o,"right-thigh");
        link(bones,p.rightKnee(),p.rightFoot(),main,o,"right-shin");
        if (o.style()==Style.ARTICULATED_3D) {
            addJoint(joints,p.head(),o.jointRadius()*1.65,fill,"head-joint");
            for (Vec3 v : List.of(p.neck(),p.chest(),p.pelvis(),p.leftShoulder(),p.leftElbow(),p.leftHand(),
                    p.rightShoulder(),p.rightElbow(),p.rightHand(),p.leftHip(),p.leftKnee(),p.leftFoot(),
                    p.rightHip(),p.rightKnee(),p.rightFoot())) addJoint(joints,v,o.jointRadius(),fill,"articulated-joint");
        } else {
            addJoint(joints,p.head(),o.jointRadius()*1.4,main,"flat-head-marker");
        }
        return new Geometry(bones,joints);
    }

    private static void link(List<Bone> out,Vec3 a,Vec3 b,int color,Options o,String layer) {
        if (a==null || b==null) throw new IllegalArgumentException("All pose joints must be supplied");
        if (o.outline()) out.add(new Bone(a,b,withOpacity(o.outlineColor(),o.opacity()),o.thickness()+2f,"outline:"+layer));
        out.add(new Bone(a,b,color,o.thickness(),layer));
        if (o.glow()) out.add(new Bone(a,b,withOpacity(o.color(),o.opacity()*0.28f),o.thickness()+5f,"glow:"+layer));
    }
    private static void addJoint(List<Joint> out,Vec3 p,double r,int color,String layer) {
        if (p!=null) out.add(new Joint(p,r,color,layer));
    }
    private static int withOpacity(int argb,float opacity) {
        int a=(argb>>>24)&255; int alpha=Math.round(a*clamp(opacity,0f,1f));
        return (argb&0x00FFFFFF)|(alpha<<24);
    }
    private static float clamp(float v,float min,float max){ return Math.max(min,Math.min(max,v)); }
}
