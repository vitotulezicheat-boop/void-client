import dev.ultimatelarp.client.armor.ArmorAuraPlanner;
import java.util.List;

public final class ArmorAuraPlannerCheck {
    public static void main(String[] args) {
        var cfg = new ArmorAuraPlanner.Config(true, ArmorAuraPlanner.Style.COSMIC,
                new ArmorAuraPlanner.Rgb(10, 20, 30), .85f, 1.2f, .8f, 1f,
                true, true, true, true, true, true);
        var equipped = List.of(
                new ArmorAuraPlanner.EquippedPiece(ArmorAuraPlanner.Slot.HELMET, "minecraft:leather", "minecraft:leather_helmet", false),
                new ArmorAuraPlanner.EquippedPiece(ArmorAuraPlanner.Slot.CHESTPLATE, "minecraft:iron", "minecraft:iron_chestplate", true),
                new ArmorAuraPlanner.EquippedPiece(ArmorAuraPlanner.Slot.LEGGINGS, "minecraft:diamond", "minecraft:diamond_leggings", false),
                new ArmorAuraPlanner.EquippedPiece(ArmorAuraPlanner.Slot.BOOTS, "modded:starlight", "modded:starlight_boots", false));
        var frame = ArmorAuraPlanner.plan(cfg, equipped, 120, .5f);
        require(frame.passes().size() == 4, "all four slots planned");
        require(frame.passes().get(0).materialId().equals("minecraft:leather"), "leather armor supported");
        require(frame.passes().get(3).materialId().equals("modded:starlight"), "modded material supported");
        require(frame.passes().get(1).preserveVanillaGlint(), "enchantment glint preserved when requested");
        var partial = new ArmorAuraPlanner.Config(true, ArmorAuraPlanner.Style.CYBER, null, 1, 1, 1, 1,
                false, true, false, false, true, true);
        var one = ArmorAuraPlanner.plan(partial, equipped, 0, 0);
        require(one.passes().size() == 1 && one.passes().get(0).slot() == ArmorAuraPlanner.Slot.CHESTPLATE,
                "individual armor slot toggles");
        require(one.skippedDisabledSlots() == 3, "disabled slots counted");
        require(ArmorAuraPlanner.plan(new ArmorAuraPlanner.Config(false, null, null, 1, 1, 1, 1,
                true,true,true,true,true,true), equipped, 0, 0).passes().isEmpty(), "disabled module safe");
        System.out.println("ArmorAuraPlannerCheck: PASS");
    }
    private static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }
}
