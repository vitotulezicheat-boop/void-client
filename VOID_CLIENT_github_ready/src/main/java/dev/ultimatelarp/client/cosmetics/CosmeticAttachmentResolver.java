package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.Vec3;

/** Converts player-relative cosmetic attachment offsets into renderer-neutral world anchors. */
public final class CosmeticAttachmentResolver {
    private CosmeticAttachmentResolver() {}
    public record PlayerFrame(Vec3 position, double yawRadians, double bodyHeight, double scale) {
        public PlayerFrame {
            Objects.requireNonNull(position);
            if (!Double.isFinite(yawRadians)) yawRadians=0;
            if (!Double.isFinite(bodyHeight) || bodyHeight<=0) bodyHeight=1.8;
            if (!Double.isFinite(scale) || scale<=0) scale=1;
        }
    }

    /** Returns stable anchors for all supported attachment slots, including both shoulders. */
    public static Map<CosmeticRenderBridge.Attachment,CosmeticRenderBridge.Anchor> resolve(PlayerFrame frame) {
        Objects.requireNonNull(frame);
        double h=frame.bodyHeight()*frame.scale(), sc=frame.scale(), yaw=frame.yawRadians();
        EnumMap<CosmeticRenderBridge.Attachment,CosmeticRenderBridge.Anchor> out =
            new EnumMap<>(CosmeticRenderBridge.Attachment.class);
        put(out,CosmeticRenderBridge.Attachment.FIRST_PERSON_HAND,frame,new Vec3(.32,h*.72,-.34*sc),yaw);
        put(out,CosmeticRenderBridge.Attachment.THIRD_PERSON_HAND,frame,new Vec3(.34,h*.68,-.08*sc),yaw);
        put(out,CosmeticRenderBridge.Attachment.BACK,frame,new Vec3(0,h*.68,.16*sc),yaw);
        put(out,CosmeticRenderBridge.Attachment.LEFT_SHOULDER,frame,new Vec3(-.29*sc,h*.83,0),yaw);
        put(out,CosmeticRenderBridge.Attachment.RIGHT_SHOULDER,frame,new Vec3(.29*sc,h*.83,0),yaw);
        put(out,CosmeticRenderBridge.Attachment.WAIST,frame,new Vec3(0,h*.42,.02*sc),yaw);
        put(out,CosmeticRenderBridge.Attachment.HEAD,frame,new Vec3(0,h+.08*sc,0),yaw);
        put(out,CosmeticRenderBridge.Attachment.WORLD_FOLLOW,frame,new Vec3(0,.15*sc,.65*sc),yaw);
        return Collections.unmodifiableMap(out);
    }

    private static void put(Map<CosmeticRenderBridge.Attachment,CosmeticRenderBridge.Anchor> out,
                            CosmeticRenderBridge.Attachment slot,PlayerFrame frame,Vec3 local,double yaw) {
        double c=Math.cos(yaw),s=Math.sin(yaw);
        Vec3 rotated=new Vec3(local.x()*c+local.z()*s,local.y(),-local.x()*s+local.z()*c);
        Vec3 world=frame.position().add(rotated);
        out.put(slot,new CosmeticRenderBridge.Anchor(world,new Vec3(0,yaw,0)));
    }
}
