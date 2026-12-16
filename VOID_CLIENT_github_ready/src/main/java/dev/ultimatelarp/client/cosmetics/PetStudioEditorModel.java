package dev.ultimatelarp.client.cosmetics;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable editing operations for a future Pet Studio screen; contains no Minecraft UI dependencies. */
public final class PetStudioEditorModel {
    private PetStudioEditorModel() {}
    public record State(PetStudioProfileStore.Profile profile, String selectedPetId, boolean dirty) {
        public State { Objects.requireNonNull(profile); }
    }
    public static State open(PetStudioProfileStore.Profile profile) {
        Objects.requireNonNull(profile);
        return new State(profile, profile.pets().isEmpty()?null:profile.pets().get(0).id(), false);
    }
    public static State select(State state, String petId) {
        requirePet(state.profile(),petId);
        return new State(state.profile(),petId,state.dirty());
    }
    public static State add(State state, PetStudioProfileStore.PetEntry pet) {
        Objects.requireNonNull(pet);
        List<PetStudioProfileStore.PetEntry> pets=new ArrayList<>(state.profile().pets());
        if(pets.size()>=32) throw new IllegalStateException("Pet Studio limit is 32 companions");
        if(pets.stream().anyMatch(p->p.id().equals(pet.id()))) throw new IllegalArgumentException("Duplicate pet ID");
        pets.add(pet);
        return changed(state,pets,pet.id(),state.profile().formation(),state.profile().spacing(),state.profile().rotateWithPlayer());
    }
    public static State removeSelected(State state) {
        if(state.selectedPetId()==null) return state;
        List<PetStudioProfileStore.PetEntry> pets=new ArrayList<>(state.profile().pets());
        pets.removeIf(p->p.id().equals(state.selectedPetId()));
        String selected=pets.isEmpty()?null:pets.get(0).id();
        return changed(state,pets,selected,state.profile().formation(),state.profile().spacing(),state.profile().rotateWithPlayer());
    }
    public static State setFormation(State state, PetGroupController.Formation formation) {
        return changed(state,state.profile().pets(),state.selectedPetId(),Objects.requireNonNull(formation),state.profile().spacing(),state.profile().rotateWithPlayer());
    }
    public static State setSpacing(State state,double spacing) {
        if(!Double.isFinite(spacing)) throw new IllegalArgumentException("Spacing must be finite");
        return changed(state,state.profile().pets(),state.selectedPetId(),state.profile().formation(),spacing,state.profile().rotateWithPlayer());
    }
    public static State setRotateWithPlayer(State state,boolean rotate) {
        return changed(state,state.profile().pets(),state.selectedPetId(),state.profile().formation(),state.profile().spacing(),rotate);
    }
    /** Returns the current profile as a stable export payload. */
    public static String exportProfile(State state) { return PetStudioProfileStore.encode(state.profile()); }
    /** Marks the editor clean after the caller has successfully persisted the profile. */
    public static State markSaved(State state) { return new State(state.profile(),state.selectedPetId(),false); }
    private static State changed(State old,List<PetStudioProfileStore.PetEntry> pets,String selected,PetGroupController.Formation formation,double spacing,boolean rotate) {
        var p=old.profile();
        return new State(new PetStudioProfileStore.Profile(p.name(),formation,spacing,rotate,pets),selected,true);
    }
    private static void requirePet(PetStudioProfileStore.Profile profile,String id) {
        if(id==null||profile.pets().stream().noneMatch(p->p.id().equals(id))) throw new IllegalArgumentException("Unknown pet ID");
    }
}
