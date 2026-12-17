package dev.ultimatelarp.client.fx;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Tiny dependency-free quad mesh builder. Units are skin pixels, +Y up, +Z behind the player. */
public final class Mesh {
    /** xyz holds four corners (12 values); glow faces ignore world light; additive faces are light beams. */
    public record Quad(float[] xyz, int argb, boolean glow, boolean additive) {}

    public final List<Quad> quads = new ArrayList<>();
    private final Deque<float[]> stack = new ArrayDeque<>();
    private float[] m = {1,0,0,0, 0,1,0,0, 0,0,1,0};

    public Mesh push() { stack.push(m.clone()); return this; }
    public Mesh pop() { m = stack.pop(); return this; }

    public Mesh move(double x, double y, double z) { return mul(1,0,0,x, 0,1,0,y, 0,0,1,z); }
    public Mesh scale(double s) { return mul(s,0,0,0, 0,s,0,0, 0,0,s,0); }
    public Mesh mirrorX() { return mul(-1,0,0,0, 0,1,0,0, 0,0,1,0); }
    public Mesh rx(double deg) { double c = cos(deg), s = sin(deg); return mul(1,0,0,0, 0,c,-s,0, 0,s,c,0); }
    public Mesh ry(double deg) { double c = cos(deg), s = sin(deg); return mul(c,0,s,0, 0,1,0,0, -s,0,c,0); }
    public Mesh rz(double deg) { double c = cos(deg), s = sin(deg); return mul(c,-s,0,0, s,c,0,0, 0,0,1,0); }

    private static double cos(double d) { return Math.cos(Math.toRadians(d)); }
    private static double sin(double d) { return Math.sin(Math.toRadians(d)); }

    private Mesh mul(double... b) {
        float[] r = new float[12];
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                double v = m[row*4] * b[col] + m[row*4+1] * b[4+col] + m[row*4+2] * b[8+col];
                if (col == 3) v += m[row*4+3];
                r[row*4+col] = (float) v;
            }
        }
        m = r;
        return this;
    }

    private void put(float[] out, int i, double x, double y, double z) {
        out[i]   = (float) (m[0]*x + m[1]*y + m[2]*z + m[3]);
        out[i+1] = (float) (m[4]*x + m[5]*y + m[6]*z + m[7]);
        out[i+2] = (float) (m[8]*x + m[9]*y + m[10]*z + m[11]);
    }

    private void add(double[] p, int argb, boolean glow, boolean additive) {
        float[] out = new float[12];
        for (int i = 0; i < 4; i++) put(out, i*3, p[i*3], p[i*3+1], p[i*3+2]);
        quads.add(new Quad(out, argb, glow, additive));
    }

    public Mesh quad(int argb, boolean glow, double... p) { add(p, argb, glow, false); return this; }
    public Mesh beam(int argb, double... p) { add(p, argb, true, true); return this; }

    /** Extrudes a strip given as pairs of 2D points: {x0,yTop0,yBottom0}, ... into a solid with a bevel. */
    public Mesh blade(double[][] profile, double halfThick, int body, int edge) {
        for (int i = 0; i + 1 < profile.length; i++) {
            double[] a = profile[i], b = profile[i+1];
            double am = a[2] + (a[1]-a[2]) * .35, bm = b[2] + (b[1]-b[2]) * .35;
            for (int side = -1; side <= 1; side += 2) {
                double z = halfThick * side;
                quad(body, false, a[0],a[1],z, b[0],b[1],z, b[0],bm,z, a[0],am,z);
                // bevel down to the cutting edge
                quad(edge, false, a[0],am,z, b[0],bm,z, b[0],b[2],0, a[0],a[2],0);
            }
            quad(shade(body, .7), false, a[0],a[1],-halfThick, b[0],b[1],-halfThick, b[0],b[1],halfThick, a[0],a[1],halfThick);
        }
        return this;
    }

    public Mesh box(double cx, double cy, double cz, double w, double h, double d, int argb, boolean glow) {
        double x0 = cx-w/2, x1 = cx+w/2, y0 = cy-h/2, y1 = cy+h/2, z0 = cz-d/2, z1 = cz+d/2;
        quad(argb, glow, x0,y0,z0, x1,y0,z0, x1,y1,z0, x0,y1,z0);
        quad(argb, glow, x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1);
        quad(argb, glow, x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0);
        quad(argb, glow, x1,y0,z0, x1,y0,z1, x1,y1,z1, x1,y1,z0);
        quad(argb, glow, x0,y1,z0, x1,y1,z0, x1,y1,z1, x0,y1,z1);
        quad(argb, glow, x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1);
        return this;
    }

    /** Elongated six-sided crystal pointing up from its base. */
    public Mesh crystal(double radius, double height, int argb, boolean glow) {
        for (int i = 0; i < 6; i++) {
            double a = Math.PI*2*i/6, b = Math.PI*2*(i+1)/6;
            double ax = Math.cos(a)*radius, az = Math.sin(a)*radius, bx = Math.cos(b)*radius, bz = Math.sin(b)*radius;
            int c = shade(argb, .75 + .25 * (i % 3) / 2.0);
            quad(c, glow, 0,0,0, ax,height*.35,az, bx,height*.35,bz, 0,0,0);
            quad(shade(c, 1.2), glow, ax,height*.35,az, 0,height,0, 0,height,0, bx,height*.35,bz);
        }
        return this;
    }

    /** Ring in the XZ plane. */
    public Mesh torus(double radius, double tube, int segments, int argb, boolean glow) {
        for (int i = 0; i < segments; i++) {
            double a = Math.PI*2*i/segments, b = Math.PI*2*(i+1)/segments;
            for (int j = 0; j < 4; j++) {
                double u = Math.PI/2*j, v = Math.PI/2*(j+1);
                double r0 = radius + Math.cos(u)*tube, r1 = radius + Math.cos(v)*tube;
                double y0 = Math.sin(u)*tube, y1 = Math.sin(v)*tube;
                quad(argb, glow, Math.cos(a)*r0,y0,Math.sin(a)*r0, Math.cos(b)*r0,y0,Math.sin(b)*r0,
                        Math.cos(b)*r1,y1,Math.sin(b)*r1, Math.cos(a)*r1,y1,Math.sin(a)*r1);
            }
        }
        return this;
    }

    public static int shade(int argb, double f) {
        int r = (int) Math.min(255, ((argb >> 16) & 255) * f);
        int g = (int) Math.min(255, ((argb >> 8) & 255) * f);
        int b = (int) Math.min(255, (argb & 255) * f);
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    public static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
            out |= ((int) Math.round(x + (y - x) * t)) << shift;
        }
        return out;
    }

    public static int alpha(int argb, int a) { return (argb & 0xFFFFFF) | (a << 24); }

    public static int hsv(double h, double s, double v) {
        h = (h - Math.floor(h)) * 6;
        int i = (int) h;
        double f = h - i, p = v*(1-s), q = v*(1-s*f), t = v*(1-s*(1-f));
        double[] c = switch (i) { case 0 -> new double[]{v,t,p}; case 1 -> new double[]{q,v,p};
            case 2 -> new double[]{p,v,t}; case 3 -> new double[]{p,q,v}; case 4 -> new double[]{t,p,v};
            default -> new double[]{v,p,q}; };
        return 0xFF000000 | ((int)(c[0]*255) << 16) | ((int)(c[1]*255) << 8) | (int)(c[2]*255);
    }
}
