package dev.ultimatelarp.client.cosmetics;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable editing state and timeline operations for the future in-game Cape Studio screen. */
public final class CapeStudioEditorModel {
    private CapeStudioEditorModel() {}

    public record State(CapeFrameSequence.Sequence sequence, int selectedFrame, boolean dirty) {
        public State {
            Objects.requireNonNull(sequence, "sequence");
            if (selectedFrame < 0 || selectedFrame >= sequence.frames().size())
                throw new IllegalArgumentException("Selected frame is outside the timeline");
        }
    }

    public static State open(CapeFrameSequence.Sequence sequence) {
        Objects.requireNonNull(sequence);
        return new State(sequence, 0, false);
    }

    public static State select(State state, int index) {
        Objects.requireNonNull(state);
        return new State(state.sequence(), checkedIndex(state.sequence(), index), state.dirty());
    }

    public static State add(State state, CapeFrameSequence.Frame frame) {
        Objects.requireNonNull(state); Objects.requireNonNull(frame);
        List<CapeFrameSequence.Frame> frames = new ArrayList<>(state.sequence().frames());
        if (frames.size() >= 256) throw new IllegalStateException("Cape timeline limit is 256 frames");
        frames.add(frame);
        return changed(state, frames, frames.size() - 1, state.sequence().playback());
    }

    public static State replaceSelected(State state, CapeFrameSequence.Frame frame) {
        Objects.requireNonNull(state); Objects.requireNonNull(frame);
        List<CapeFrameSequence.Frame> frames = new ArrayList<>(state.sequence().frames());
        frames.set(state.selectedFrame(), frame);
        return changed(state, frames, state.selectedFrame(), state.sequence().playback());
    }

    public static State removeSelected(State state) {
        Objects.requireNonNull(state);
        if (state.sequence().frames().size() == 1) throw new IllegalStateException("A cape timeline must retain at least one frame");
        List<CapeFrameSequence.Frame> frames = new ArrayList<>(state.sequence().frames());
        frames.remove(state.selectedFrame());
        return changed(state, frames, Math.min(state.selectedFrame(), frames.size() - 1), state.sequence().playback());
    }

    public static State move(State state, int from, int to) {
        Objects.requireNonNull(state);
        List<CapeFrameSequence.Frame> frames = new ArrayList<>(state.sequence().frames());
        checkedIndex(state.sequence(), from); checkedIndex(state.sequence(), to);
        CapeFrameSequence.Frame frame = frames.remove(from);
        frames.add(to, frame);
        int selected = state.selectedFrame() == from ? to : state.selectedFrame();
        if (from < state.selectedFrame() && to >= state.selectedFrame()) selected--;
        else if (from > state.selectedFrame() && to <= state.selectedFrame()) selected++;
        return changed(state, frames, selected, state.sequence().playback());
    }

    public static State setPlayback(State state, CapeFrameSequence.Playback playback) {
        Objects.requireNonNull(state); Objects.requireNonNull(playback);
        return changed(state, state.sequence().frames(), state.selectedFrame(), playback);
    }

    public static CapeFrameSequence.Sample preview(State state, long elapsedTicks) {
        return state.sequence().sample(elapsedTicks);
    }

    public static State markSaved(State state) {
        return new State(state.sequence(), state.selectedFrame(), false);
    }

    private static State changed(State old, List<CapeFrameSequence.Frame> frames, int selected,
                                 CapeFrameSequence.Playback playback) {
        CapeFrameSequence.Sequence prior = old.sequence();
        CapeFrameSequence.Sequence next = new CapeFrameSequence.Sequence(prior.name(), playback, frames);
        return new State(next, selected, true);
    }

    private static int checkedIndex(CapeFrameSequence.Sequence sequence, int index) {
        if (index < 0 || index >= sequence.frames().size()) throw new IndexOutOfBoundsException("Frame index: " + index);
        return index;
    }
}
