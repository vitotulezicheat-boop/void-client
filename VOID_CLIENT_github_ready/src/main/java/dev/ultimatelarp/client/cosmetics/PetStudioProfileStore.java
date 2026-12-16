package dev.ultimatelarp.client.cosmetics;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.Base64;

/** Immutable Pet Studio presets with a dependency-free, versioned text codec. */
public final class PetStudioProfileStore {
    private PetStudioProfileStore() {}
    public static final int FORMAT_VERSION = 1;
    public enum Slot { LEFT_SHOULDER, RIGHT_SHOULDER, GROUND_FOLLOW }
    public record PetEntry(String id, String species, Slot slot,
                           CosmeticAnimationStudio.PetBehavior behavior,
                           double scale, boolean seasonalOutfit) {
        public PetEntry {
            requireText(id,"id"); requireText(species,"species");
            Objects.requireNonNull(slot); Objects.requireNonNull(behavior);
            if (!Double.isFinite(scale)) scale=1;
            scale=Math.max(.35,Math.min(2.5,scale));
        }
    }
    public record Profile(String name, PetGroupController.Formation formation,
                          double spacing, boolean rotateWithPlayer, List<PetEntry> pets) {
        public Profile {
            requireText(name,"name"); Objects.requireNonNull(formation);
            if (!Double.isFinite(spacing)) spacing=1.25;
            spacing=Math.max(.45,Math.min(4,spacing));
            pets=List.copyOf(Objects.requireNonNull(pets));
            if (pets.size()>32) throw new IllegalArgumentException("At most 32 pets per profile");
            Set<String> ids=new HashSet<>();
            for(PetEntry pet:pets) if(!ids.add(pet.id())) throw new IllegalArgumentException("Duplicate pet id: "+pet.id());
        }
    }
    public static List<Profile> presets() {
        return List.of(
            new Profile("Penguin Parade",PetGroupController.Formation.LINE,1.15,true,
                List.of(new PetEntry("penguin_1","penguin",Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.FOLLOW_WALK,1,true),
                        new PetEntry("penguin_2","penguin",Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.FOLLOW_WALK,1,true),
                        new PetEntry("penguin_3","penguin",Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.FOLLOW_WALK,1,true))),
            new Profile("Shoulder Companions",PetGroupController.Formation.LINE,1.25,true,
                List.of(new PetEntry("left_parrot","parrot",Slot.LEFT_SHOULDER,CosmeticAnimationStudio.PetBehavior.IDLE,.8,false),
                        new PetEntry("right_baby_dragon","baby_dragon",Slot.RIGHT_SHOULDER,CosmeticAnimationStudio.PetBehavior.LOOK_AT_PLAYER,.8,false))),
            new Profile("Fox Circle",PetGroupController.Formation.CIRCLE,1.4,true,
                List.of(new PetEntry("fox_1","fox",Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.PLAY,1,false),
                        new PetEntry("fox_2","fox",Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.PLAY,1,false),
                        new PetEntry("fox_3","fox",Slot.GROUND_FOLLOW,CosmeticAnimationStudio.PetBehavior.PLAY,1,false)))
        );
    }
    /** Base64 fields make names/species safe without requiring a JSON dependency. */
    public static String encode(Profile p) {
        Objects.requireNonNull(p);
        StringBuilder out=new StringBuilder("VOID-PET-STUDIO\t").append(FORMAT_VERSION).append('\n');
        out.append("P\t").append(b64(p.name())).append('\t').append(p.formation()).append('\t')
            .append(p.spacing()).append('\t').append(p.rotateWithPlayer()).append('\t').append(p.pets().size()).append('\n');
        for(PetEntry e:p.pets()) out.append("E\t").append(b64(e.id())).append('\t').append(b64(e.species())).append('\t')
            .append(e.slot()).append('\t').append(e.behavior()).append('\t').append(e.scale()).append('\t').append(e.seasonalOutfit()).append('\n');
        return out.toString();
    }
    public static Profile decode(String data) {
        Objects.requireNonNull(data); String[] lines=data.split("\\R");
        if(lines.length<2 || !lines[0].equals("VOID-PET-STUDIO\t"+FORMAT_VERSION)) throw new IllegalArgumentException("Unsupported Pet Studio format");
        String[] p=lines[1].split("\\t",-1); if(p.length!=6 || !p[0].equals("P")) throw new IllegalArgumentException("Invalid profile header");
        int count=Integer.parseInt(p[5]); if(count<0||count>32||lines.length!=count+2) throw new IllegalArgumentException("Invalid pet count");
        List<PetEntry> pets=new ArrayList<>();
        for(int i=0;i<count;i++) { String[] e=lines[i+2].split("\\t",-1); if(e.length!=7||!e[0].equals("E")) throw new IllegalArgumentException("Invalid pet entry");
            pets.add(new PetEntry(unb64(e[1]),unb64(e[2]),Slot.valueOf(e[3]),CosmeticAnimationStudio.PetBehavior.valueOf(e[4]),Double.parseDouble(e[5]),Boolean.parseBoolean(e[6]))); }
        return new Profile(unb64(p[1]),PetGroupController.Formation.valueOf(p[2]),Double.parseDouble(p[3]),Boolean.parseBoolean(p[4]),pets);
    }
    private static String b64(String s){return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
    private static String unb64(String s){return new String(Base64.getUrlDecoder().decode(s),StandardCharsets.UTF_8);}
    private static void requireText(String s,String field){if(s==null||s.isBlank())throw new IllegalArgumentException(field+" is required");}
}
