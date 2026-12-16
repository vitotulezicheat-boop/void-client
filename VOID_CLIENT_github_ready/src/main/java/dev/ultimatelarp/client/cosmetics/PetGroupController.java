package dev.ultimatelarp.client.cosmetics;

import java.util.*;
import static dev.ultimatelarp.client.cosmetics.CosmeticRig3D.Vec3;

/** Deterministic local pet-follow formations. It computes cosmetic positions only; it never moves entities. */
public final class PetGroupController {
    private PetGroupController() {}
    public enum Formation { LINE, TRIANGLE, CIRCLE, RANDOM }
    public record Pet(String id, String species, int order) {
        public Pet {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Pet id is required");
            if (species == null || species.isBlank()) throw new IllegalArgumentException("Pet species is required");
            if (order < 0) throw new IllegalArgumentException("Pet order cannot be negative");
        }
    }
    public record PlayerPose(Vec3 position, double yawRadians) {
        public PlayerPose { Objects.requireNonNull(position); if (!Double.isFinite(yawRadians)) yawRadians = 0; }
    }
    public record PetPose(String id, String species, Vec3 position, double facingYaw, double bobOffset) {}

    /** Supports the requested 1-5 presets and custom groups up to 32 pets. */
    public static List<Pet> createGroup(List<String> species, int count) {
        Objects.requireNonNull(species);
        if (count < 1 || count > 32) throw new IllegalArgumentException("Pet count must be between 1 and 32");
        if (species.isEmpty()) throw new IllegalArgumentException("At least one species is required");
        List<Pet> pets = new ArrayList<>(count);
        for (int i=0;i<count;i++) pets.add(new Pet("pet_"+(i+1), species.get(i % species.size()), i));
        return List.copyOf(pets);
    }

    /** Positions pets behind the player. RANDOM is stable per pet id, not regenerated every frame. */
    public static List<PetPose> layout(List<Pet> pets, Formation formation, PlayerPose player,
                                       double spacing, double elapsedSeconds) {
        Objects.requireNonNull(pets); Objects.requireNonNull(formation); Objects.requireNonNull(player);
        if (pets.size() > 32) throw new IllegalArgumentException("A group may contain at most 32 pets");
        double gap = Double.isFinite(spacing) ? Math.max(.45, Math.min(4.0, spacing)) : 1.25;
        double t = Double.isFinite(elapsedSeconds) ? Math.max(0, elapsedSeconds) : 0;
        List<PetPose> result = new ArrayList<>(pets.size());
        Set<String> ids = new HashSet<>();
        for (Pet pet : pets) {
            if (!ids.add(pet.id())) throw new IllegalArgumentException("Duplicate pet id: " + pet.id());
            double[] local = offset(pet.order(), pets.size(), formation, gap, pet.id());
            double c=Math.cos(player.yawRadians()), s=Math.sin(player.yawRadians());
            double x=local[0]*c + local[1]*s;
            double z=-local[0]*s + local[1]*c;
            double bob=Math.sin(t*3.1 + pet.order()*.83)*.035;
            result.add(new PetPose(pet.id(),pet.species(),new Vec3(player.position().x()+x,
                player.position().y()+bob,player.position().z()+z),player.yawRadians()+Math.PI,bob));
        }
        return List.copyOf(result);
    }

    private static double[] offset(int i,int count,Formation f,double d,String id) {
        return switch (f) {
            case LINE -> new double[]{0, d*(i+1)};
            case TRIANGLE -> {
                int row=0, remaining=i;
                while (remaining >= row+1) { remaining-=row+1; row++; }
                double x=(remaining-row*.5)*d;
                yield new double[]{x,d*(row+1)};
            }
            case CIRCLE -> {
                double a=(Math.PI*2*i/Math.max(1,count))-Math.PI/2;
                double r=Math.max(d, count*d/(2*Math.PI));
                yield new double[]{Math.cos(a)*r, d+Math.sin(a)*r};
            }
            case RANDOM -> {
                long h= Integer.toUnsignedLong(id.hashCode());
                double a=((h % 1000003L)/1000003.0)*Math.PI*2;
                double r=d*(1.0+(h%3)*.35);
                yield new double[]{Math.cos(a)*r,d+Math.sin(a)*r};
            }
        };
    }
}
