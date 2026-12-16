package dev.ultimatelarp.client.cosmetics;

import java.util.*;

/** User-authored cape animation timeline. Frames reference texture resource IDs; rendering is separate. */
public final class CapeFrameSequence {
    private CapeFrameSequence() {}
    public enum Playback { LOOP, ONCE, PING_PONG }
    public record Frame(String textureId, int durationTicks, double sway, double twist) {
        public Frame {
            if(textureId==null||textureId.isBlank()) throw new IllegalArgumentException("Texture resource id is required");
            durationTicks=Math.max(1,Math.min(1200,durationTicks));
            sway=clamp(sway,-1,1); twist=clamp(twist,-1,1);
        }
    }
    public record Sample(int frameIndex, Frame frame, double progress, boolean finished) {}
    public record Sequence(String name, Playback playback, List<Frame> frames) {
        public Sequence {
            if(name==null||name.isBlank()) throw new IllegalArgumentException("Sequence name is required");
            Objects.requireNonNull(playback); frames=List.copyOf(frames);
            if(frames.isEmpty()||frames.size()>256) throw new IllegalArgumentException("Sequence must contain 1–256 frames");
        }
        public int totalTicks(){return frames.stream().mapToInt(Frame::durationTicks).sum();}
        public Sample sample(long elapsedTicks) {
            long t=Math.max(0,elapsedTicks), total=totalTicks(); boolean finished=playback==Playback.ONCE&&t>=total;
            if(playback==Playback.ONCE) t=Math.min(t,total-1);
            else if(playback==Playback.LOOP) t%=total;
            else { long cycle=Math.max(1,total*2L-2); t%=cycle; if(t>=total)t=cycle-t; }
            int index=0; long start=0;
            for(;index<frames.size()-1;index++){long end=start+frames.get(index).durationTicks();if(t<end)break;start=end;}
            Frame f=frames.get(index); double progress=Math.max(0,Math.min(1,(double)(t-start)/f.durationTicks()));
            return new Sample(index,f,progress,finished);
        }
    }
    /** Builds a timeline from a user-selected ordered list of texture resource identifiers. */
    public static Sequence fromTextures(String name,List<String> textureIds,int frameDurationTicks,Playback playback) {
        Objects.requireNonNull(textureIds); List<Frame> frames=new ArrayList<>();
        for(String id:textureIds) frames.add(new Frame(id,frameDurationTicks,0,0));
        return new Sequence(name,playback,frames);
    }
    private static double clamp(double v,double min,double max){return Double.isFinite(v)?Math.max(min,Math.min(max,v)):0;}
}
