package dev.ultimatelarp.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Renderer-independent world geometry for Block Outline.
 * Coordinates are world-space doubles. A Fabric/Minecraft render adapter must
 * translate them camera-relative and submit the returned primitives.
 */
public final class BlockOutlineGeometry {
    private static final double EPS = 1.0e-4;
    private BlockOutlineGeometry() {}

    public enum Face { UP, DOWN, NORTH, SOUTH, EAST, WEST }
    public record Vec3(double x, double y, double z) {
        public Vec3 add(double dx, double dy, double dz) { return new Vec3(x + dx, y + dy, z + dz); }
    }
    public record Segment(Vec3 from, Vec3 to, int argb, float width, String layer) {}
    public record Quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int argb, String layer) {}
    public record Dot(Vec3 center, double radius, int argb, String layer) {}
    public record Geometry(List<Segment> segments, List<Quad> quads, List<Dot> dots) {
        public Geometry {
            segments = List.copyOf(segments); quads = List.copyOf(quads); dots = List.copyOf(dots);
        }
    }
    public record Options(boolean edgeFrame, boolean topFace, boolean dotGrid,
                          boolean groundDiamond, boolean glassFace, boolean centerArcs,
                          int outlineArgb, int faceArgb, int dotArgb, int arcArgb,
                          float lineWidth, int gridColumns, int gridRows) {
        public Options {
            lineWidth = Math.max(0.5f, Math.min(8.0f, lineWidth));
            gridColumns = Math.max(2, Math.min(12, gridColumns));
            gridRows = Math.max(2, Math.min(12, gridRows));
        }
        public static Options defaults() {
            return new Options(true, true, true, false, true, true,
                    0xFFB45CFF, 0x55A64DFF, 0xFFB45CFF, 0xFFFFFFFF, 2.0f, 5, 5);
        }
    }

    /** Build all enabled primitives for a unit block at the supplied integer position. */
    public static Geometry build(int blockX, int blockY, int blockZ, Face selectedFace, Options o) {
        List<Segment> lines = new ArrayList<>();
        List<Quad> faces = new ArrayList<>();
        List<Dot> dots = new ArrayList<>();
        double x = blockX, y = blockY, z = blockZ;

        if (o.edgeFrame()) addCubeEdges(lines, x, y, z, o.outlineArgb(), o.lineWidth());
        if (o.topFace()) faces.add(new Quad(v(x,y+1+EPS,z), v(x+1,y+1+EPS,z),
                v(x+1,y+1+EPS,z+1), v(x,y+1+EPS,z+1), o.faceArgb(), "top-face-tint"));
        if (o.dotGrid()) addTopGrid(dots, x, y, z, o);
        if (o.groundDiamond()) addGroundDiamond(lines, x, y, z, o.outlineArgb(), o.lineWidth());
        if (selectedFace != null && o.glassFace()) addSelectedFace(lines, faces, dots, x, y, z, selectedFace, o);
        return new Geometry(lines, faces, dots);
    }

    private static void addCubeEdges(List<Segment> out, double x, double y, double z, int color, float width) {
        Vec3[] c = {v(x,y,z),v(x+1,y,z),v(x+1,y,z+1),v(x,y,z+1),
                    v(x,y+1,z),v(x+1,y+1,z),v(x+1,y+1,z+1),v(x,y+1,z+1)};
        int[][] edges = {{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},{0,4},{1,5},{2,6},{3,7}};
        for (int[] e : edges) out.add(new Segment(c[e[0]], c[e[1]], color, width, "cube-edge"));
    }

    private static void addTopGrid(List<Dot> out, double x, double y, double z, Options o) {
        for (int row=0; row<o.gridRows(); row++) for (int col=0; col<o.gridColumns(); col++) {
            double px = x + 0.12 + 0.76 * col / (o.gridColumns()-1.0);
            double pz = z + 0.12 + 0.76 * row / (o.gridRows()-1.0);
            out.add(new Dot(v(px,y+1+2*EPS,pz), 0.018, o.dotArgb(), "top-dot-grid"));
        }
    }

    private static void addGroundDiamond(List<Segment> out, double x, double y, double z, int color, float width) {
        Vec3 a=v(x+0.5,y+EPS,z-0.22), b=v(x+1.22,y+EPS,z+0.5),
             c=v(x+0.5,y+EPS,z+1.22), d=v(x-0.22,y+EPS,z+0.5);
        addLoop(out, new Vec3[]{a,b,c,d}, color, width, "ground-diamond");
    }

    private static void addSelectedFace(List<Segment> lines, List<Quad> quads, List<Dot> dots,
                                       double x, double y, double z, Face face, Options o) {
        Vec3 origin, u, w, normal;
        switch (face) {
            case UP -> { origin=v(x,y+1+3*EPS,z); u=v(1,0,0); w=v(0,0,1); normal=v(0,1,0); }
            case DOWN -> { origin=v(x,y-3*EPS,z+1); u=v(1,0,0); w=v(0,0,-1); normal=v(0,-1,0); }
            case NORTH -> { origin=v(x,y,z-3*EPS); u=v(1,0,0); w=v(0,1,0); normal=v(0,0,-1); }
            case SOUTH -> { origin=v(x+1,y,z+1+3*EPS); u=v(-1,0,0); w=v(0,1,0); normal=v(0,0,1); }
            case WEST -> { origin=v(x-3*EPS,y,z+1); u=v(0,0,-1); w=v(0,1,0); normal=v(-1,0,0); }
            case EAST -> { origin=v(x+1+3*EPS,y,z); u=v(0,0,1); w=v(0,1,0); normal=v(1,0,0); }
            default -> throw new IllegalStateException("Unhandled face " + face);
        }
        Vec3 p00=point(origin,u,w,0,0), p10=point(origin,u,w,1,0),
             p11=point(origin,u,w,1,1), p01=point(origin,u,w,0,1);
        quads.add(new Quad(p00,p10,p11,p01,0x42A64DFF,"selected-glass-face"));
        addLoop(lines,new Vec3[]{p00,p10,p11,p01},o.outlineArgb(),o.lineWidth()+0.8f,"selected-face-border");
        addCornerBrackets(lines, origin, u, w, o.outlineArgb(), o.lineWidth()+1.0f);
        Vec3 center=point(origin,u,w,0.5,0.5).add(normal.x*EPS,normal.y*EPS,normal.z*EPS);
        dots.add(new Dot(center,0.035,o.outlineArgb(),"center-dot"));
        if (o.centerArcs()) {
            addArcs(lines, center, u, w, 0.145, o.outlineArgb(), o.lineWidth());
            addArcs(lines, center, u, w, 0.235, o.arcArgb(), o.lineWidth());
        }
    }

    private static void addCornerBrackets(List<Segment> out, Vec3 origin, Vec3 u, Vec3 w, int color, float width) {
        double len=0.17;
        for (int a : new int[]{0,1}) for (int b : new int[]{0,1}) {
            Vec3 c=point(origin,u,w,a,b);
            double su=a==0?1:-1, sw=b==0?1:-1;
            out.add(new Segment(c, c.add(u.x*len*su,u.y*len*su,u.z*len*su), color,width,"corner-bracket"));
            out.add(new Segment(c, c.add(w.x*len*sw,w.y*len*sw,w.z*len*sw), color,width,"corner-bracket"));
        }
    }

    private static void addArcs(List<Segment> out, Vec3 center, Vec3 u, Vec3 w, double radius, int color, float width) {
        for (int arc=0; arc<3; arc++) {
            double start=Math.toRadians(arc*120.0+15.0), end=start+Math.toRadians(70.0);
            Vec3 previous=arcPoint(center,u,w,radius,start);
            for (int i=1;i<=18;i++) {
                double angle=start+(end-start)*i/18.0;
                Vec3 next=arcPoint(center,u,w,radius,angle);
                out.add(new Segment(previous,next,color,width,"center-arc")); previous=next;
            }
        }
    }
    private static Vec3 arcPoint(Vec3 c, Vec3 u, Vec3 w, double r, double a) {
        return c.add((u.x*Math.cos(a)+w.x*Math.sin(a))*r,
                (u.y*Math.cos(a)+w.y*Math.sin(a))*r,
                (u.z*Math.cos(a)+w.z*Math.sin(a))*r);
    }
    private static Vec3 point(Vec3 o, Vec3 u, Vec3 w, double a, double b) {
        return o.add(u.x*a+w.x*b,u.y*a+w.y*b,u.z*a+w.z*b);
    }
    private static void addLoop(List<Segment> out, Vec3[] p, int color, float width, String layer) {
        for(int i=0;i<p.length;i++) out.add(new Segment(p[i],p[(i+1)%p.length],color,width,layer));
    }
    private static Vec3 v(double x,double y,double z) { return new Vec3(x,y,z); }
}
