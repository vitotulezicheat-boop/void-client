import dev.ultimatelarp.client.BlockOutlineGeometry;

public final class BlockOutlineGeometryCheck {
    public static void main(String[] args) {
        var defaults = BlockOutlineGeometry.Options.defaults();
        var g = BlockOutlineGeometry.build(12, 64, -7, BlockOutlineGeometry.Face.NORTH, defaults);
        long cubeEdges = g.segments().stream().filter(s -> s.layer().equals("cube-edge")).count();
        long gridDots = g.dots().stream().filter(d -> d.layer().equals("top-dot-grid")).count();
        long brackets = g.segments().stream().filter(s -> s.layer().equals("corner-bracket")).count();
        long arcs = g.segments().stream().filter(s -> s.layer().equals("center-arc")).count();
        if (cubeEdges != 12 || gridDots != 25 || brackets != 8 || arcs != 108)
            throw new AssertionError("Unexpected geometry counts: edges="+cubeEdges+", grid="+gridDots+", brackets="+brackets+", arcs="+arcs);
        if (g.quads().stream().noneMatch(q -> q.layer().equals("top-face-tint")) ||
            g.quads().stream().noneMatch(q -> q.layer().equals("selected-glass-face")))
            throw new AssertionError("Expected face quads are missing");
        var off = new BlockOutlineGeometry.Options(false,false,false,false,false,false,
                0,0,0,0,1,5,5);
        var empty = BlockOutlineGeometry.build(0,0,0,null,off);
        if (!empty.segments().isEmpty() || !empty.quads().isEmpty() || !empty.dots().isEmpty())
            throw new AssertionError("Disabled layers emitted geometry");
        System.out.println("PASS: 12 cube edges, 25 top-grid dots, face brackets/108 arc segments, face quads, and disabled-layer behavior.");
    }
}
