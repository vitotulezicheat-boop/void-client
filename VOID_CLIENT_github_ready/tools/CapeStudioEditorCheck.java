import dev.ultimatelarp.client.cosmetics.*;
import java.util.List;

public final class CapeStudioEditorCheck {
    public static void main(String[] args) {
        var seq = CapeFrameSequence.fromTextures("test", List.of("void:cape/a", "void:cape/b"), 4, CapeFrameSequence.Playback.LOOP);
        var state = CapeStudioEditorModel.open(seq);
        state = CapeStudioEditorModel.add(state, new CapeFrameSequence.Frame("void:cape/c", 6, .2, .1));
        if (!state.dirty() || state.sequence().frames().size() != 3 || state.selectedFrame() != 2) throw new AssertionError("add");
        state = CapeStudioEditorModel.move(state, 2, 0);
        if (!state.sequence().frames().get(0).textureId().endsWith("/c") || state.selectedFrame() != 0) throw new AssertionError("reorder");
        state = CapeStudioEditorModel.replaceSelected(state, new CapeFrameSequence.Frame("void:cape/c2", 8, .4, -.2));
        if (!state.sequence().frames().get(0).textureId().endsWith("c2")) throw new AssertionError("replace");
        state = CapeStudioEditorModel.setPlayback(state, CapeFrameSequence.Playback.PING_PONG);
        if (CapeStudioEditorModel.preview(state, 100).frame() == null) throw new AssertionError("preview");
        state = CapeStudioEditorModel.removeSelected(state);
        if (state.sequence().frames().size() != 2) throw new AssertionError("remove");
        if (CapeStudioEditorModel.markSaved(state).dirty()) throw new AssertionError("save state");
        boolean rejected = false;
        try { CapeStudioEditorModel.removeSelected(CapeStudioEditorModel.open(CapeFrameSequence.fromTextures("one", List.of("void:cape/one"), 1, CapeFrameSequence.Playback.LOOP))); }
        catch (IllegalStateException expected) { rejected = true; }
        if (!rejected) throw new AssertionError("last frame guard");
        System.out.println("CapeStudioEditorCheck: PASS");
    }
}
