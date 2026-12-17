package dev.ultimatelarp.client.fx;

/** Original VOID cosmetic geometry, generated procedurally so every part can be animated. */
public final class Models {
    private Models() {}

    public static final String[] WINGS = {"Off", "Seraph", "Dragon", "Crystal", "Void Blades"};
    public static final String[] HEADS = {"Off", "Halo", "Aether Crest", "Crystal Crown", "Horns"};
    public static final String[] TAILS = {"Off", "Fox", "Devil"};
    public static final String[] PETS = {"Off", "Void Drake", "Wisp", "Penguin"};
    public static final String[] ORBITS = {"Off", "Shards", "Stars", "Rings"};
    public static final String[] KNIVES = {"Off", "Karambit", "Butterfly", "M9 Bayonet"};

    private static final int WHITE = 0xFFF4F1FF, DARK = 0xFF17121F, STEEL = 0xFFB9BFD0, GOLD = 0xFFFFD36B;

    /** Everything attached to the upper body. Origin is the neck; the torso spans y 0..-12. */
    public static void body(Mesh m, String wings, String tail, String orbit, int accent, double t, double move) {
        if (!"Off".equals(wings)) wings(m, wings, accent, t, move);
        if ("Fox".equals(tail) || "Devil".equals(tail)) tail(m, tail, accent, t, move);
        if (!"Off".equals(orbit)) orbit(m, orbit, accent, t);
    }

    private static void wings(Mesh m, String style, int accent, double t, double move) {
        double speed = 2.2 + move * 5;
        double flap = Math.sin(t * speed) * (10 + move * 16);
        for (int side = 0; side < 2; side++) {
            m.push();
            if (side == 1) m.mirrorX();
            m.move(1.2, -3, 2.6).ry(-(24 + flap)).rz(Math.sin(t * speed - .8) * 4);
            switch (style) {
                case "Seraph" -> seraph(m, accent, t, speed);
                case "Dragon" -> dragon(m, accent, t, speed);
                case "Crystal" -> crystalWing(m, accent, t);
                case "Void Blades" -> bladeWing(m, accent, t);
                default -> { }
            }
            m.pop();
        }
    }

    private static void seraph(Mesh m, int accent, double t, double speed) {
        double[][] bone = {{0,0},{4,3.5},{9,6},{14,6.5},{19,5}};
        // three feather rows: long flight feathers, mid coverts and short down
        double[][] rows = {{15, 17, 2.3, 0}, {13, 9.5, 2.1, .35}, {11, 5, 2.0, .7}};
        for (int row = 0; row < rows.length; row++) {
            int count = (int) rows[row][0];
            for (int i = 0; i < count; i++) {
                double f = i / (double) (count - 1);
                double[] p = along(bone, f);
                double len = rows[row][1] * (.45 + .55 * Math.sin(Math.PI * (.12 + .72 * f)));
                int color = Mesh.mix(WHITE, accent, row == 0 ? f * f * .9 : row == 1 ? .12 : 0);
                m.push().move(p[0], p[1], rows[row][3]).rz(-4 + f * 62 + Math.sin(t * speed - f * 2.4) * 3.5);
                feather(m, len, rows[row][2], color, row == 0 && f > .7);
                m.pop();
            }
        }
        for (int i = 0; i + 1 < bone.length; i++) limb(m, bone[i], bone[i+1], 1.5, WHITE, false);
    }

    private static void feather(Mesh m, double len, double width, int color, boolean glow) {
        double w = width / 2;
        int tip = Mesh.shade(color, .86);
        m.quad(color, glow, 0,0,0, w,-len*.35,.1, 0,-len*.55,.1, -w,-len*.35,.1);
        m.quad(tip, glow, -w,-len*.35,.1, 0,-len*.55,.1, 0,-len,0, -w*.7,-len*.8,0);
        m.quad(color, glow, w,-len*.35,.1, 0,-len*.55,.1, 0,-len,0, w*.7,-len*.8,0);
        m.quad(Mesh.shade(color, .7), glow, -.12,0,.2, .12,0,.2, .05,-len*.9,.2, -.05,-len*.9,.2);
    }

    private static void dragon(Mesh m, int accent, double t, double speed) {
        double[] root = {0,0}, elbow = {7,8}, wrist = {13,7};
        limb(m, root, elbow, 1.6, DARK, false);
        limb(m, elbow, wrist, 1.2, DARK, false);
        double[][] tips = {{23,9},{22,-1},{17,-9},{9,-12},{2,-8}};
        for (int i = 0; i < tips.length; i++) {
            double sway = Math.sin(t * speed - i * .5) * .8;
            double[] tip = {tips[i][0], tips[i][1] + sway};
            limb(m, wrist, tip, .55, DARK, false);
            if (i + 1 < tips.length) {
                double[] next = {tips[i+1][0], tips[i+1][1] + sway};
                double mx = (tip[0] + next[0]) / 2 * .86 + wrist[0] * .14, my = (tip[1] + next[1]) / 2 * .86 + wrist[1] * .14;
                int skin = Mesh.mix(DARK, accent, .35 + i * .09);
                m.quad(skin, false, wrist[0],wrist[1],.2, tip[0],tip[1],.2, mx,my,.2, mx,my,.2);
                m.quad(Mesh.shade(skin,.85), false, wrist[0],wrist[1],.2, mx,my,.2, next[0],next[1],.2, next[0],next[1],.2);
            }
        }
        m.quad(Mesh.mix(DARK, accent, .7), false, 0,0,.2, elbow[0],elbow[1],.2, wrist[0],wrist[1],.2, 2,-8,.2);
        m.push().move(elbow[0], elbow[1], 0).rz(20).crystal(.6, 4, STEEL, false).pop();
    }

    private static void crystalWing(Mesh m, int accent, double t) {
        for (int i = 0; i < 9; i++) {
            double f = i / 8.0;
            m.push().move(3 + f * 13, 2 + Math.sin(f * Math.PI) * 5 + Math.sin(t * 2 + i * .7) * .6, 0)
                    .rz(-35 - f * 120);
            m.crystal(1.5 - f * .6, 11 - Math.abs(f - .4) * 8, Mesh.mix(accent, 0xFF9BF6FF, f), true);
            m.pop();
        }
    }

    private static void bladeWing(Mesh m, int accent, double t) {
        for (int i = 0; i < 6; i++) {
            double bob = Math.sin(t * 2.4 - i * .8) * .7;
            m.push().move(4 + i * 1.7, 7 - i * 3.1 + bob, i * .15).rz(32 - i * 15);
            double len = 19 - i * 2;
            m.blade(new double[][]{{0,.3,-.3},{3,1.5,-1.1},{len*.75,.9,-.7},{len,0,0}}, .35, DARK,
                    Mesh.mix(accent, WHITE, .25));
            m.box(len * .45, .25, 0, len * .6, .35, .85, accent, true);
            m.pop();
        }
        m.push().move(3, 2, 0).rx(90).torus(2.2, .35, 14, accent, true).pop();
    }

    private static void tail(Mesh m, String style, int accent, double t, double move) {
        m.push().move(0, -11.5, 2);
        boolean fox = style.equals("Fox");
        int segments = 11;
        for (int i = 0; i < segments; i++) {
            double f = i / (double) segments;
            m.ry(Math.sin(t * (2 + move * 4) - i * .55) * 7).rx(fox ? (i < 4 ? 14 : -11) : (i < 5 ? 12 : -16));
            double size = fox ? 1.4 + Math.sin(f * Math.PI) * 3 : 1.25 - f * .5;
            int color = fox ? (i >= segments - 3 ? WHITE : Mesh.mix(0xFFE8782E, accent, f * .25)) : Mesh.mix(DARK, accent, f * .5);
            m.box(0, 0, 1.1, size, size, 2.5, color, false);
            m.move(0, 0, 2.1);
        }
        if (!fox) m.rx(-90).crystal(1.8, 3.6, accent, true);
        m.pop();
    }

    private static void orbit(Mesh m, String style, int accent, double t) {
        if (style.equals("Rings")) {
            for (int i = 0; i < 3; i++) {
                m.push().move(0, -7 - i * 4 + Math.sin(t * 2 + i) * 2.5, 0).rz(Math.sin(t + i) * 8);
                m.torus(9 + i, .22, 30, Mesh.mix(accent, 0xFF7DE8FF, i / 2.0), true);
                m.pop();
            }
            return;
        }
        for (int i = 0; i < 6; i++) {
            double a = t * 70 + i * 60;
            m.push().ry(a).move(12, -6 + Math.sin(t * 2.3 + i * 1.3) * 3, 0).ry(t * 140);
            if (style.equals("Shards")) {
                m.rz(14).move(0, -2, 0).crystal(.9, 4, Mesh.mix(accent, WHITE, (i % 3) * .2), true);
            } else {
                m.rz(t * 90);
                for (int k = 0; k < 4; k++) m.push().rz(k * 90).quad(GOLD, true, -.45,0,0, 0,2,0, 0,2,0, .45,0,0).pop();
            }
            m.pop();
        }
    }

    /** Head pieces. Origin is the neck; the head spans x/z -4..4 and y 0..8. */
    public static void head(Mesh m, String style, int accent, double t) {
        switch (style) {
            case "Halo" -> {
                m.push().move(0, 11.5 + Math.sin(t * 2) * .5, 0).rx(-6);
                m.torus(4.6, .6, 28, GOLD, true).torus(5.8, .18, 28, Mesh.mix(GOLD, WHITE, .6), true);
                m.pop();
            }
            case "Aether Crest" -> {
                // swept side fins with a gem band
                for (int side = 0; side < 2; side++) {
                    m.push();
                    if (side == 1) m.mirrorX();
                    for (int i = 0; i < 4; i++) {
                        m.push().move(4.3, 4.6 + i * .9, 1 - i * .2).ry(-12).rz(24 + i * 14 + Math.sin(t * 2 + i) * 2);
                        double len = 9 - i * 1.3;
                        m.blade(new double[][]{{0,.8,-.8},{len*.35,1.2,-.5},{len,.5,.4}}, .25,
                                Mesh.mix(WHITE, accent, i * .2), Mesh.mix(accent, WHITE, .2));
                        m.pop();
                    }
                    m.push().move(4.5, 4.4, -.5).rz(-90).crystal(1.2, 1.8, accent, true).pop();
                    m.pop();
                }
                m.box(0, 6.6, -4.25, 8.4, .7, .4, GOLD, false);
                m.push().move(0, 6.2, -4.6).crystal(.7, 2.2, accent, true).pop();
            }
            case "Crystal Crown" -> {
                m.push().move(0, 8.3, 0).torus(3.9, .45, 20, DARK, false).pop();
                for (int i = 0; i < 8; i++) {
                    m.push().ry(i * 45).move(0, 8.4, -3.9).rx(-10);
                    m.crystal(.75, i % 2 == 0 ? 4.6 : 2.8, Mesh.mix(accent, WHITE, i % 2 * .35), true);
                    m.pop();
                }
            }
            case "Horns" -> {
                for (int side = -1; side <= 1; side += 2) {
                    m.push().move(side * 3, 7.6, -1).rz(-side * 30);
                    for (int i = 0; i < 6; i++) {
                        double s = 2.1 - i * .3;
                        m.box(0, .8, 0, s, 1.8, s, Mesh.mix(DARK, accent, i / 6.0), i == 5);
                        m.move(0, 1.4, 0).rz(side * 9).rx(5);
                    }
                    m.pop();
                }
            }
            default -> { }
        }
    }

    /** Floating companion, drawn beside the left shoulder. */
    public static void pet(Mesh m, String style, int accent, double t) {
        if ("Off".equals(style)) return;
        m.push().move(-12, 2 + Math.sin(t * 2.6) * 1.2, 2).ry(Math.sin(t * .9) * 12);
        switch (style) {
            case "Void Drake" -> {
                int skin = Mesh.mix(DARK, accent, .45);
                m.box(0,0,0, 3.6,3.2,5, skin, false).box(0,-1,-.2, 2.6,1.4,4.4, Mesh.mix(accent, WHITE, .5), false);
                m.box(0,2.6,-2.8, 3.6,3.2,3.2, skin, false).box(0,2,-5, 2.4,1.6,1.8, skin, false);
                for (int s = -1; s <= 1; s += 2) {
                    m.box(s*1.1,3.1,-4.45, .7,.9,.2, 0xFF7DFFEA, true);
                    m.push().move(s*1.2,4.2,-2).rz(-s*20).rx(30).crystal(.45,2.4, WHITE, false).pop();
                    m.push().move(s*1.8,1,0).rz(s * (20 + Math.sin(t * 9) * 35));
                    m.quad(accent, false, 0,0,-1, s*6,2,-1, s*4.5,-.5,1, 0,0,2);
                    m.quad(Mesh.shade(accent,.7), false, s*4.5,-.5,1, s*5,-2,2.5, s*2,-.8,2.2, 0,0,2);
                    m.pop();
                    m.box(s*1.1,-2.2,-1, 1,1.4,1.2, skin, false);
                }
                for (int i = 0; i < 5; i++) {
                    double s = 2 - i * .3;
                    m.box(Math.sin(t*3 - i*.8) * i * .35, -.4 - i*.15, 3.1 + i*1.3, s, s, 1.6, skin, false);
                }
            }
            case "Wisp" -> {
                m.push().move(0,-2.2,0).ry(t*80).crystal(1.9,4.4, Mesh.mix(accent, WHITE, .6), true).pop();
                for (int i = 0; i < 3; i++) m.push().rx(i*60 + t*50).rz(i*40 + t*35).torus(3.2 + i*.7, .14, 22, accent, true).pop();
            }
            case "Penguin" -> {
                m.box(0,0,0, 4.4,5.4,3.6, DARK, false).box(0,-.4,-1.85, 3,4.2,.2, WHITE, false);
                m.box(0,4,0, 3.8,3,3.4, DARK, false).box(0,3.5,-2.2, 1.6,.8,1.2, 0xFFFFA733, false);
                for (int s = -1; s <= 1; s += 2) {
                    m.box(s*.9,4.5,-1.75, .6,.6,.2, WHITE, true);
                    m.push().move(s*2.3,1.5,0).rz(s*(25 + Math.sin(t*5)*18)).box(0,-1.8,0, .6,3.8,2, DARK, false).pop();
                    m.box(s*1.1,-3,-.6, 1.6,.6,2.4, 0xFFFFA733, false);
                }
                m.box(0,2.6,0, 4.6,.9,3.9, accent, false);
            }
            default -> { }
        }
        m.pop();
    }

    /**
     * Knife held upright along +Y with the grip at the origin, side profile in the XY plane.
     * inspect runs 0..1 while the inspect animation plays and is 0 at rest.
     */
    public static void knife(Mesh m, String style, int blade, int accent, double inspect) {
        int edge = Mesh.mix(blade, WHITE, .55);
        double wave = Math.sin(Math.PI * inspect);
        switch (style) {
            case "Karambit" -> {
                // spins around the finger ring during inspect
                m.push().move(0, -5, 0).rz(ease(inspect) * 720).move(0, 5, 0);
                m.push().move(0, -5, 0).rx(90).torus(1.5, .42, 18, DARK, false).torus(1.5, .5, 18, accent, inspect > 0).pop();
                for (int i = 0; i < 5; i++) {
                    m.box(-i*i*.05, -3 + i*1.25, 0, 1.7, 1.3, .9, DARK, false);
                    m.box(-i*i*.05, -3 + i*1.25, 0, 1.75, .3, 1, accent, true);
                }
                m.push().move(-.9, 2.8, 0).rz(90);
                // hooked claw: a curved strip
                m.blade(new double[][]{{0,1.1,-1.1},{2.5,1.6,-1},{5,1.5,-.2},{7,.6,.5},{8.4,-.8,.3},{9.2,-2.6,-2.6}}, .28, blade, edge);
                m.pop().pop();
            }
            case "Butterfly" -> {
                double open = inspect == 0 ? 0 : Math.abs(Math.sin(inspect * Math.PI * 3));
                m.push().rz(inspect > 0 ? Math.sin(inspect * Math.PI * 4) * 35 : 0);
                m.push().move(0, 2.5, 0).rz(-open * 180).move(0, -2.5, 0);
                m.push().rz(90);
                m.blade(new double[][]{{2.5,.8,-.8},{5,1,-1},{9,.9,-.9},{11.5,0,0}}, .25, blade, edge);
                m.pop().pop();
                for (int s = -1; s <= 1; s += 2) {
                    // two handles that fan open around the pivot
                    double swing = s * (s > 0 ? open * 160 : open * 55);
                    m.push().move(s*.35, 2.5, 0).rz(swing).move(0, -2.5, 0);
                    m.box(s*.45, -1.4, 0, .85, 7.8, .8, DARK, false);
                    for (int k = 0; k < 4; k++) m.box(s*.45, -3.8 + k*1.6, 0, .9, .55, .9, accent, true);
                    m.pop();
                }
                m.box(0, 2.5, 0, 1.6, .7, 1.1, STEEL, false);
                m.pop();
            }
            case "M9 Bayonet" -> {
                m.push().rz(wave * 25).ry(ease(inspect) * 360);
                for (int i = 0; i < 6; i++) m.box(0, -3.6 + i*1.1, 0, 1.6, .9, 1.2, i % 2 == 0 ? DARK : 0xFF2C2438, false);
                m.box(0, -4.5, 0, 1.9, 1, 1.4, STEEL, false);
                m.box(.3, 2.9, 0, 4, .8, 1.3, DARK, false);
                m.box(0, 2.9, 0, .8, .9, 1.4, accent, true);
                m.push().move(0, 3.3, 0).rz(90);
                m.blade(new double[][]{{0,1.2,-1.2},{6.5,1.2,-1.3},{8,.7,-1.4},{9.5,.9,-1.1},{11.5,.5,.1}}, .35, blade, edge);
                for (int i = 0; i < 5; i++) m.quad(edge, false, 1.2+i*.9,1.2,0, 1.7+i*.9,1.8,0, 1.9+i*.9,1.2,0, 1.9+i*.9,1.2,0);
                m.box(3.6, .25, 0, 5.4, .28, .8, accent, true);
                m.pop().pop();
            }
            default -> { }
        }
    }

    private static double ease(double x) { return x * x * (3 - 2 * x); }

    private static double[] along(double[][] line, double f) {
        double s = f * (line.length - 1);
        int i = Math.min(line.length - 2, (int) s);
        double k = s - i;
        return new double[]{line[i][0] + (line[i+1][0] - line[i][0]) * k, line[i][1] + (line[i+1][1] - line[i][1]) * k};
    }

    private static void limb(Mesh m, double[] a, double[] b, double thick, int color, boolean glow) {
        double dx = b[0]-a[0], dy = b[1]-a[1];
        double len = Math.hypot(dx, dy);
        m.push().move(a[0], a[1], 0).rz(Math.toDegrees(Math.atan2(dy, dx)));
        m.box(len/2, 0, 0, len, thick, thick, color, glow);
        m.pop();
    }
}
