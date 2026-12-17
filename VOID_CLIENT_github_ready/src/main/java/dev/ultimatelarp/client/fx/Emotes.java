package dev.ultimatelarp.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;

/** Client-side emotes: only you see them; nothing is sent to the server. */
public final class Emotes {
    public static final String[] NAMES = {"Wave", "Dab", "Salute", "Cheer", "Clap", "Facepalm", "Spin", "Breakdance", "Bow"};
    private static final double SECONDS = 4;
    private static String current;
    private static long started;

    private Emotes() {}

    public static void play(String name) { current = name; started = System.nanoTime(); }
    public static void stop() { current = null; }

    private static double time() { return (System.nanoTime() - started) / 1e9; }

    public static String active() {
        if (current != null && time() > SECONDS) current = null;
        return current;
    }

    /** Walking, sneaking or attacking ends the emote. */
    public static void tick(Minecraft client) {
        if (current == null || client.player == null) return;
        var keys = client.options;
        if (keys.keyUp.isDown() || keys.keyDown.isDown() || keys.keyLeft.isDown() || keys.keyRight.isDown()
                || keys.keyJump.isDown() || keys.keyShift.isDown() || keys.keyAttack.isDown()) stop();
    }

    public static void pose(HumanoidModel<?> m) {
        String emote = active();
        if (emote == null) return;
        float t = (float) time();
        float swing = (float) Math.sin(t * 9);
        switch (emote) {
            case "Wave" -> arm(m.rightArm, -2.9f, 0, .35f + swing * .35f);
            case "Dab" -> {
                arm(m.rightArm, -1.6f, -.85f, 0);
                arm(m.leftArm, -2.1f, -.7f, -1.1f);
                m.head.xRot = .5f;
                m.head.yRot = -.6f;
            }
            case "Salute" -> arm(m.rightArm, -2.2f, -.75f, 0);
            case "Cheer" -> {
                arm(m.rightArm, -2.9f + swing * .25f, 0, .3f);
                arm(m.leftArm, -2.9f + swing * .25f, 0, -.3f);
            }
            case "Clap" -> {
                float open = .18f + Math.abs((float) Math.sin(t * 10)) * .4f;
                arm(m.rightArm, -1.35f, -open, 0);
                arm(m.leftArm, -1.35f, open, 0);
            }
            case "Facepalm" -> {
                arm(m.rightArm, -2.25f, -.55f, 0);
                m.head.xRot = .45f;
                m.head.zRot = swing * .03f;
            }
            case "Spin" -> {
                arm(m.rightArm, 0, 0, 1.57f);
                arm(m.leftArm, 0, 0, -1.57f);
            }
            case "Breakdance" -> {
                arm(m.rightArm, -3.0f, 0, .5f);
                arm(m.leftArm, -3.0f, 0, -.5f);
                m.rightLeg.zRot = .7f + swing * .3f;
                m.leftLeg.zRot = -.7f + swing * .3f;
                m.rightLeg.xRot = swing * .8f;
                m.leftLeg.xRot = -swing * .8f;
            }
            case "Bow" -> {
                float lean = (float) Math.sin(Math.min(1, t / 1.2) * Math.PI / 2) * .8f;
                m.body.xRot = lean;
                m.head.xRot = lean;
                // the neck moves forward and down as the torso tips
                m.head.z -= (float) Math.sin(lean) * 6;
                m.body.z -= (float) Math.sin(lean) * 6;
                arm(m.rightArm, lean, 0, 0);
                arm(m.leftArm, lean, 0, 0);
                m.rightArm.z -= (float) Math.sin(lean) * 5;
                m.leftArm.z -= (float) Math.sin(lean) * 5;
            }
            default -> { }
        }
    }

    private static void arm(net.minecraft.client.model.geom.ModelPart arm, float x, float y, float z) {
        arm.xRot = x;
        arm.yRot = y;
        arm.zRot = z;
    }

    /** Whole-body turn in degrees. */
    public static float spin() {
        String emote = active();
        if ("Spin".equals(emote)) return (float) (time() * 420 % 360);
        if ("Breakdance".equals(emote)) return (float) (time() * 540 % 360);
        return 0;
    }

    public static boolean upsideDown() { return "Breakdance".equals(active()); }
}
