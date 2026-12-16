import dev.ultimatelarp.client.SkeletonGeometry;
import dev.ultimatelarp.client.SkeletonGeometry.*;

public final class SkeletonGeometryCheck {
    public static void main(String[] args) {
        Pose p = new Pose(v(0,1.8,0),v(0,1.6,0),v(0,1.3,0),v(0,0.9,0),
                v(-0.25,1.5,0),v(-0.4,1.2,0),v(-0.45,0.9,0),
                v(0.25,1.5,0),v(0.4,1.2,0),v(0.45,0.9,0),
                v(-0.12,0.9,0),v(-0.14,0.5,0),v(-0.14,0.1,0),
                v(0.12,0.9,0),v(0.14,0.5,0),v(0.14,0.1,0));
        Geometry articulated=SkeletonGeometry.build(p,Options.defaults());
        long main=articulated.bones().stream().filter(b -> !b.layer().startsWith("outline:") && !b.layer().startsWith("glow:")).count();
        long outlines=articulated.bones().stream().filter(b -> b.layer().startsWith("outline:")).count();
        long glows=articulated.bones().stream().filter(b -> b.layer().startsWith("glow:")).count();
        if(main!=15 || outlines!=15 || glows!=15 || articulated.joints().size()!=16)
            throw new AssertionError("Unexpected articulated skeleton primitive counts: main="+main+", outlines="+outlines+", glows="+glows+", joints="+articulated.joints().size());
        Options flat=new Options(Style.FLAT_STICK,0xFFFFFFFF,0xFF000000,0x00000000,2,0.03,false,false,false,0.5f);
        Geometry stick=SkeletonGeometry.build(p,flat);
        if(stick.bones().size()!=15 || stick.joints().size()!=1)
            throw new AssertionError("Flat stick style should contain 15 bones and one head marker");
        if((stick.bones().get(0).argb()>>>24)!=128)
            throw new AssertionError("Opacity was not applied to ARGB alpha");
        System.out.println("PASS: 15 articulated bones, optional outline/glow layers, 16 joints, flat stick style, and opacity.");
    }
    private static Vec3 v(double x,double y,double z){ return new Vec3(x,y,z); }
}
