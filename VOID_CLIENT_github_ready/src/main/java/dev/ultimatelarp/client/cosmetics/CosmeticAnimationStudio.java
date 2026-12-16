package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.*;

/** Deterministic, renderer-neutral animation layer for pets, tails and capes. */
public final class CosmeticAnimationStudio {
    private CosmeticAnimationStudio() {}
    public enum PetBehavior { IDLE, FOLLOW_WALK, FOLLOW_RUN, SLEEP, LOOK_AT_PLAYER, PLAY }
    public enum Motion { IDLE, WALK, RUN, JUMP, FALL, GLIDE }

    /** Samples species-aware pet animation using the actual named parts in a variant rig. */
    public static PoseSample samplePet(CosmeticVariantLibrary.Model model, PetBehavior behavior,
                                       double elapsedSeconds, double gaitPhase) {
        if (model.type() != Type.PET) throw new IllegalArgumentException("Expected a pet model");
        double t = finiteTime(elapsedSeconds), gait = finiteTime(gaitPhase);
        double speed = behavior == PetBehavior.FOLLOW_RUN ? 12.0 : 7.0;
        double phase = t * speed + gait;
        Map<String, Transform> pose = bindPose(model.rig());
        double stride = behavior == PetBehavior.FOLLOW_RUN ? .78 : .42;
        if (behavior == PetBehavior.FOLLOW_WALK || behavior == PetBehavior.FOLLOW_RUN) {
            rotate(pose,"leg_front_left",Math.sin(phase)*stride,0,0);
            rotate(pose,"leg_back_right",Math.sin(phase)*stride,0,0);
            rotate(pose,"leg_front_right",Math.sin(phase+Math.PI)*stride,0,0);
            rotate(pose,"leg_back_left",Math.sin(phase+Math.PI)*stride,0,0);
            rotate(pose,"leg_fl",Math.sin(phase)*stride,0,0);
            rotate(pose,"leg_br",Math.sin(phase)*stride,0,0);
            rotate(pose,"leg_fr",Math.sin(phase+Math.PI)*stride,0,0);
            rotate(pose,"leg_bl",Math.sin(phase+Math.PI)*stride,0,0);
            translate(pose,"body",0,Math.abs(Math.sin(phase*2))*.035,0);
        }
        if (behavior == PetBehavior.IDLE || behavior == PetBehavior.LOOK_AT_PLAYER) {
            translate(pose,"body",0,Math.sin(t*2.4)*.012,0);
            rotate(pose,"head",Math.sin(t*1.35)*.10,Math.sin(t*.8)*.16,0);
        }
        if (behavior == PetBehavior.LOOK_AT_PLAYER) rotate(pose,"head",-.12,.28,0);
        if (behavior == PetBehavior.SLEEP) {
            rotate(pose,"body",0,0,Math.PI*.42);
            rotate(pose,"head",0,0,-.22);
            translate(pose,"body",0,Math.sin(t*2.0)*.018,0);
        }
        if (behavior == PetBehavior.PLAY) {
            rotate(pose,"head",Math.sin(t*4.2)*.28,Math.sin(t*2.1)*.22,0);
            translate(pose,"body",0,Math.abs(Math.sin(t*3.1))*.07,0);
        }
        String id = model.id();
        if (id.equals("cat") || id.equals("dog") || id.equals("fox"))
            rotate(pose,"tail",0,0,Math.sin(t*(behavior==PetBehavior.PLAY?8:3.2))*(behavior==PetBehavior.PLAY?.65:.28));
        if (id.equals("rabbit")) {
            rotate(pose,"ear_left",Math.sin(t*2.8)*.12,0,-.08);
            rotate(pose,"ear_right",Math.sin(t*2.8+1.1)*.12,0,.08);
        }
        if (id.equals("parrot") || id.equals("baby_dragon") || id.equals("penguin")) {
            double flap = behavior == PetBehavior.PLAY ? Math.sin(t*13)*.75 : Math.sin(t*2.6)*.08;
            rotate(pose,"wing_left",0,0,flap);
            rotate(pose,"wing_right",0,0,-flap);
        }
        return new PoseSample(pose);
    }

    /** Adds bounded wind response to the three-panel cape chain. */
    public static PoseSample sampleCape(Rig rig, Motion motion, double elapsedSeconds,
                                        double windX, double windZ) {
        if (rig.type()!=Type.CAPE) throw new IllegalArgumentException("Expected a cape rig");
        double t=finiteTime(elapsedSeconds), wind=Math.max(-1,Math.min(1,windX*.7+windZ*.3));
        double amp=switch(motion){case IDLE->.08;case WALK->.20;case RUN->.38;case JUMP->.55;case FALL->.68;case GLIDE->.82;};
        Map<String,Transform> pose=bindPose(rig);
        String[] parts={"cape_root","cape_mid","cape_tip"};
        for(int i=0;i<parts.length;i++) {
            double phase=t*(motion==Motion.RUN?9:5)-i*.65;
            double swing=Math.sin(phase)*amp + wind*(.16+i*.08);
            rotate(pose,parts[i],swing,wind*.08*(i+1),Math.sin(phase*.5)*.045);
        }
        return new PoseSample(pose);
    }

    /** Applies a damped, phase-offset wave to the articulated five-segment tail. */
    public static PoseSample sampleTail(Rig rig, Motion motion, double elapsedSeconds,
                                        double turnRadians, double verticalImpulse) {
        if (rig.type()!=Type.TAIL) throw new IllegalArgumentException("Expected a tail rig");
        double t=finiteTime(elapsedSeconds), amp=switch(motion){case IDLE->.07;case WALK->.17;case RUN->.31;case JUMP->.42;case FALL->.48;case GLIDE->.24;};
        Map<String,Transform> pose=bindPose(rig);
        String[] names={"base","segment_1","segment_2","segment_3","tip"};
        for(int i=0;i<names.length;i++) {
            double damping=1.0-i*.13, phase=t*(motion==Motion.RUN?11:4.2)-i*.58;
            rotate(pose,names[i],Math.sin(phase)*amp*damping+verticalImpulse*.12*damping,
                turnRadians*damping*.45,Math.cos(phase*.7)*amp*.25*damping);
        }
        return new PoseSample(pose);
    }

    private static Map<String,Transform> bindPose(Rig rig) {
        Map<String,Transform> out=new LinkedHashMap<>();
        for(Part p:rig.parts()) out.put(p.name(),p.bindPose());
        return out;
    }
    private static void rotate(Map<String,Transform> p,String key,double x,double y,double z) {
        Transform a=p.get(key); if(a==null)return;
        p.put(key,new Transform(a.translation(),new Vec3(a.rotation().x()+x,a.rotation().y()+y,a.rotation().z()+z),a.scale()));
    }
    private static void translate(Map<String,Transform> p,String key,double x,double y,double z) {
        Transform a=p.get(key); if(a==null)return;
        p.put(key,new Transform(a.translation().add(new Vec3(x,y,z)),a.rotation(),a.scale()));
    }
    private static double finiteTime(double value) { return Double.isFinite(value)?Math.max(0,value):0; }
}
