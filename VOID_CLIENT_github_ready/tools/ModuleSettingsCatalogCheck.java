import dev.ultimatelarp.client.ModuleDefinition;
import dev.ultimatelarp.client.ModuleSettingSpec;
import dev.ultimatelarp.client.ModuleSettingsCatalog;

public final class ModuleSettingsCatalogCheck {
    public static void main(String[] args) {
        var atmosphere = new ModuleDefinition("void_atmosphere", "Atmosphere", "VOID_CLIENT", "Visuals", "BOTH", "visual", "specified", "");
        var knife = new ModuleDefinition("void_cs2_knife", "CS2 Knife", "VOID_CLIENT", "Visuals", "BOTH", "cosmetic", "specified", "");
        var armor = new ModuleDefinition("void_armor_aura", "Armor Aura", "VOID_CLIENT", "Cosmetics", "BOTH", "visual", "specified", "");
        var tails = new ModuleDefinition("void_tails", "Tails", "VOID_CLIENT", "Cosmetics", "BOTH", "cosmetic", "specified", "");
        var pets = new ModuleDefinition("void_pet_studio", "Pet Studio", "VOID_CLIENT", "Cosmetics", "BOTH", "cosmetic", "specified", "");
        var cape = new ModuleDefinition("void_animated_cape_studio", "Animated Cape Studio", "VOID_CLIENT", "Cosmetics", "BOTH", "cosmetic", "specified", "");
        var atmosphereSettings = ModuleSettingsCatalog.forModule(atmosphere);
        var knifeSettings = ModuleSettingsCatalog.forModule(knife);
        var armorSettings = ModuleSettingsCatalog.forModule(armor);
        var tailSettings = ModuleSettingsCatalog.forModule(tails);
        var petSettings = ModuleSettingsCatalog.forModule(pets);
        var capeSettings = ModuleSettingsCatalog.forModule(cape);
        require(atmosphereSettings.stream().anyMatch(s -> s.key().equals("style") && s.choices().contains("Cyber") && s.choices().contains("Gray")), "Atmosphere styles missing");
        require(atmosphereSettings.stream().anyMatch(s -> s.key().equals("application") && s.choices().contains("Travel mode")), "Spatial application settings missing");
        require(knifeSettings.stream().anyMatch(s -> s.key().equals("knife") && s.choices().contains("Butterfly")), "Knife selector missing");
        require(knifeSettings.stream().anyMatch(s -> s.key().equals("inspect")), "Inspect settings missing");
        require(armorSettings.stream().anyMatch(s -> s.key().equals("armor_slots") && s.choices().contains("All four")), "All-piece armor selection missing");
        require(armorSettings.stream().anyMatch(s -> s.key().equals("armor_materials") && s.choices().contains("Include modded armor")), "Modded armor support setting missing");
        require(tailSettings.stream().anyMatch(s -> s.key().equals("tail_segments") && s.choices().contains("10")), "Tail segment settings missing");
        require(petSettings.stream().anyMatch(s -> s.key().equals("pet_formation") && s.choices().contains("Triangle")), "Pet formation settings missing");
        require(capeSettings.stream().anyMatch(s -> s.key().equals("cape_source") && s.choices().contains("Draw frame sequence")), "Cape frame editor/import settings missing");
        System.out.println("Module settings catalogue checks: PASS");
    }
    private static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}
