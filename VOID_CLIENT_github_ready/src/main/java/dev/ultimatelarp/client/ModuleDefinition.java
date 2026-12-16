package dev.ultimatelarp.client;

public record ModuleDefinition(
        String id,
        String name,
        String collection,
        String category,
        String editions,
        String kind,
        String status,
        String notes) {

    public boolean isAvailableIn(Edition edition) {
        if ("BOTH".equalsIgnoreCase(editions)) return true;
        return edition == Edition.FULL && "FULL_ONLY".equalsIgnoreCase(editions);
    }
}
