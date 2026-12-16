import dev.ultimatelarp.client.cosmetics.*;
import java.util.*;
public final class PetStudioAndCapeTimelineCheck {
 public static void main(String[] args){
  var presets=PetStudioProfileStore.presets(); require(presets.size()>=3,"built-in Pet Studio presets");
  for(var p:presets){var decoded=PetStudioProfileStore.decode(PetStudioProfileStore.encode(p));require(decoded.equals(p),"profile round-trip: "+p.name());}
  var custom=new PetStudioProfileStore.Profile("My <Pets>",PetGroupController.Formation.TRIANGLE,2.1,true,List.of(
   new PetStudioProfileStore.PetEntry("p1","penguin",PetStudioProfileStore.Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.FOLLOW_RUN,1.2,true),
   new PetStudioProfileStore.PetEntry("p2","cat",PetStudioProfileStore.Slot.LEFT_SHOULDER,CosmeticAnimationStudio.PetBehavior.SLEEP,.75,false)));
  require(PetStudioProfileStore.decode(PetStudioProfileStore.encode(custom)).equals(custom),"custom profile encoding");
  var seq=CapeFrameSequence.fromTextures("Aurora",List.of("void:cap/aurora_0","void:cap/aurora_1","void:cap/aurora_2"),4,CapeFrameSequence.Playback.LOOP);
  require(seq.sample(0).frameIndex()==0 && seq.sample(4).frameIndex()==1 && seq.sample(8).frameIndex()==2,"cape timeline frame selection");
  var once=new CapeFrameSequence.Sequence("One Shot",CapeFrameSequence.Playback.ONCE,seq.frames());
  require(once.sample(999).finished()&&once.sample(999).frameIndex()==2,"one-shot completion");
  var ping=new CapeFrameSequence.Sequence("Ping",CapeFrameSequence.Playback.PING_PONG,seq.frames());
  require(ping.sample(8).frameIndex()==2&&ping.sample(16).frameIndex()==1,"ping-pong playback");
  System.out.println("PetStudioAndCapeTimelineCheck: PASS (3 presets, profile round-trip, 3 playback modes)");
 }
 private static void require(boolean v,String m){if(!v)throw new AssertionError(m);}
}
