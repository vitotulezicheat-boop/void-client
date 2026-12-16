package dev.ultimatelarp.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Shared baseline settings plus richer module-specific controls. */
public final class ModuleSettingsCatalog {
    private ModuleSettingsCatalog() {}

    public static List<ModuleSettingSpec> forModule(ModuleDefinition module) {
        String id = module.id().toLowerCase(Locale.ROOT);
        List<ModuleSettingSpec> specs = new ArrayList<>();
        add(specs, "preset", "Preset", "Default", "Custom", "Minimal", "Violet", "Cyber", "Gray");
        add(specs, "color", "Accent color", "Violet", "Purple", "Magenta", "Cyan", "White", "Custom HEX");
        add(specs, "opacity", "Opacity", "100%", "90%", "75%", "50%", "25%");
        add(specs, "scale", "Scale", "100%", "75%", "90%", "110%", "125%", "150%");
        add(specs, "glow", "Glow", "Off", "Low", "Medium", "High");
        add(specs, "animation_speed", "Animation speed", "1.0x", "0.5x", "0.75x", "1.25x", "1.5x", "2.0x");
        add(specs, "position", "Position", "Default", "Top left", "Top right", "Bottom left", "Bottom right", "Custom");
        if (id.contains("atmosphere")) {
            add(specs, "style", "Atmosphere style", "Violet Aurora", "Cyber", "Gray", "Custom");
            add(specs, "application", "Application area", "Around player", "Follow player", "World area", "Travel mode");
            add(specs, "radius", "Effect radius", "32 blocks", "16 blocks", "48 blocks", "64 blocks", "96 blocks", "128 blocks");
            add(specs, "fade", "Fade distance", "16 blocks", "0 blocks", "8 blocks", "24 blocks", "32 blocks");
            add(specs, "blend", "Transition blending", "Smooth", "Instant", "Linear", "Ease in/out");
            add(specs, "stars", "Star amount", "100%", "0%", "25%", "50%", "150%", "200%");
            add(specs, "bloom", "Bloom", "Medium", "Off", "Low", "High", "Ultra");
        }
        if (id.contains("cs2_knife") || module.name().equalsIgnoreCase("CS2 Knife")) {
            add(specs, "knife", "Knife model", "Butterfly", "Karambit", "M9 Bayonet", "Bayonet", "Flip Knife", "Talon", "Skeleton", "Kukri");
            add(specs, "finish", "Knife finish", "Default", "Doppler", "Fade", "Marble Fade", "Tiger Tooth", "Slaughter", "Vanilla", "Custom texture");
            add(specs, "inspect", "Inspect animation", "Classic", "Fast", "Slow", "Loop", "Disabled");
            add(specs, "viewmodel", "Viewmodel position", "Default", "Classic CS2", "Low", "Centered", "Custom");
        }
        if (id.contains("tails") || module.name().equalsIgnoreCase("Tails")) {
            add(specs, "tail_model", "Tail model", "Fox", "Cat", "Dragon", "Demon", "Fluffy", "Custom");
            add(specs, "tail_motion", "Tail motion", "Idle sway", "Walk", "Run", "Jump", "Fly", "Physics");
            add(specs, "tail_segments", "Segments", "5", "3", "4", "6", "8", "10");
            add(specs, "tail_length", "Length", "100%", "50%", "75%", "125%", "150%", "200%");
            add(specs, "tail_physics", "Physics strength", "Medium", "Off", "Low", "High");
        }
        if (id.contains("pet_studio") || module.name().equalsIgnoreCase("Pet Studio")) {
            add(specs, "pet_species", "Pet", "Penguin", "Parrot", "Baby dragon", "Cat", "Dog", "Fox", "Rabbit", "Custom");
            add(specs, "pet_location", "Attachment", "Left shoulder", "Right shoulder", "Follow on ground");
            add(specs, "pet_count", "Pet count", "1", "2", "3", "4", "5", "Custom");
            add(specs, "pet_formation", "Formation", "Line", "Triangle", "Circle", "Random");
            add(specs, "pet_animation", "Animation", "Idle", "Walk", "Run", "Jump", "Sleep", "Look around", "React");
            add(specs, "pet_outfit", "Outfit", "Default", "Christmas", "Easter", "Halloween", "Valentine", "Summer", "Winter", "Custom");
        }
        if (id.contains("animated_cape") || module.name().equalsIgnoreCase("Animated Cape Studio")) {
            add(specs, "cape_model", "Cape model", "Classic", "Short", "Layered", "Custom 3D");
            add(specs, "cape_animation", "Animation", "Idle", "Walk", "Run", "Flutter", "Wind");
            add(specs, "cape_source", "Frames", "Built-in", "Draw frame sequence", "Import assets");
            add(specs, "cape_fps", "Frame rate", "12 FPS", "6 FPS", "8 FPS", "16 FPS", "24 FPS", "30 FPS");
        }
        if (id.contains("cs2_knife") || module.name().equalsIgnoreCase("CS2 Knife")) {
            add(specs, "knife_animation_set", "3D animation set", "Per-knife", "Classic", "Fast", "Custom");
            add(specs, "knife_idle", "Idle animation", "Subtle", "Static", "Inspect-ready", "Custom");
            add(specs, "knife_return", "Return animation", "Smooth", "Fast", "Slow", "Disabled");
        }
        if (id.contains("armor_aura") || module.name().equalsIgnoreCase("Armor Aura")) {
            add(specs, "armor_style", "Armor aura style", "Cosmic", "Cyber", "Violet Flame", "Ice", "Custom");
            add(specs, "armor_slots", "Armor pieces", "All four", "Helmet only", "Chestplate only", "Leggings only", "Boots only", "Custom selection");
            add(specs, "armor_materials", "Armor materials", "All materials", "Vanilla only", "Include modded armor");
            add(specs, "armor_color", "Aura color", "Blue / Cyan", "Violet", "Magenta", "White", "Custom HEX");
            add(specs, "armor_glow", "Glow intensity", "Medium", "Off", "Low", "High", "Ultra");
            add(specs, "armor_particles", "Particles", "Cosmic sparks", "Off", "Stars", "Energy motes", "Violet embers", "Ice shards");
            add(specs, "armor_animation", "Animation", "Flowing", "Pulse", "Orbit", "Shimmer", "Static");
            add(specs, "armor_speed", "Animation speed", "1.0x", "0.5x", "0.75x", "1.25x", "1.5x", "2.0x");
            add(specs, "armor_opacity", "Aura opacity", "85%", "100%", "75%", "50%", "25%");
            add(specs, "armor_vanilla_glint", "Preserve vanilla enchantment glint", "On", "Off");
        }
        if (id.contains("spotify")) {
            add(specs, "display_mode", "Lyrics display", "World floating", "HUD", "Both", "Off");
            add(specs, "depth", "World text depth", "In front of blocks", "Depth tested", "Always on top");
            add(specs, "font", "Font", "Minecraft", "Sans", "Serif", "Monospace", "Pixel", "Custom");
            add(specs, "movement", "Movement", "Float", "Rise", "Fall", "Orbit", "Static");
            add(specs, "text_color", "Text color", "White", "Violet", "Cyan", "Rainbow", "Custom HEX");
        }
        return List.copyOf(specs);
    }

    private static void add(List<ModuleSettingSpec> list, String key, String label, String first, String... rest) {
        List<String> values = new ArrayList<>(); values.add(first); values.addAll(List.of(rest));
        list.add(new ModuleSettingSpec(key, label, values, first));
    }
}
