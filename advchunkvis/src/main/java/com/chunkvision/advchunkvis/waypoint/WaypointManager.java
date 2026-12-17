package com.chunkvision.advchunkvis.waypoint;

import com.chunkvision.advchunkvis.config.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Owns the full waypoint collection: creation, lookup, deletion,
 * category bookkeeping and JSON persistence. One instance lives for
 * the whole client session; {@link com.chunkvision.advchunkvis.AdvChunkVisClient}
 * exposes it as a singleton.
 */
public class WaypointManager {

	private static final Logger LOGGER = LoggerFactory.getLogger("advchunkvis/waypoints");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type LIST_TYPE = new TypeToken<ArrayList<Waypoint>>() {
	}.getType();

	private final List<Waypoint> waypoints = new ArrayList<>();
	private final Path storageFile;

	public WaypointManager() {
		this(ConfigManager.waypointsFile());
	}

	public WaypointManager(Path storageFile) {
		this.storageFile = storageFile;
		load();
	}

	public synchronized List<Waypoint> all() {
		return new ArrayList<>(waypoints);
	}

	public synchronized List<Waypoint> inDimension(String dimensionId) {
		List<Waypoint> result = new ArrayList<>();
		for (Waypoint w : waypoints) {
			if (dimensionId.equals(w.dimension)) {
				result.add(w);
			}
		}
		return result;
	}

	public synchronized List<Waypoint> inCategory(String category) {
		List<Waypoint> result = new ArrayList<>();
		for (Waypoint w : waypoints) {
			if (w.category.equalsIgnoreCase(category)) {
				result.add(w);
			}
		}
		return result;
	}

	public synchronized Set<String> categories() {
		Set<String> set = new TreeSet<>();
		for (Waypoint w : waypoints) {
			set.add(w.category);
		}
		set.add("General");
		return set;
	}

	public synchronized Optional<Waypoint> byId(String id) {
		return waypoints.stream().filter(w -> w.id.equals(id)).findFirst();
	}

	public synchronized Waypoint add(Waypoint waypoint) {
		waypoints.add(waypoint);
		save();
		return waypoint;
	}

	public synchronized boolean remove(String id) {
		boolean removed = waypoints.removeIf(w -> w.id.equals(id));
		if (removed) {
			save();
		}
		return removed;
	}

	public synchronized void update(Waypoint updated) {
		for (int i = 0; i < waypoints.size(); i++) {
			if (waypoints.get(i).id.equals(updated.id)) {
				waypoints.set(i, updated);
				save();
				return;
			}
		}
	}

	public synchronized List<Waypoint> nearest(double x, double y, double z, String dimensionId, int limit) {
		List<Waypoint> candidates = inDimension(dimensionId);
		candidates.sort(Comparator.comparingDouble(w -> w.distanceSquaredTo(x, y, z)));
		if (candidates.size() > limit) {
			return new ArrayList<>(candidates.subList(0, limit));
		}
		return candidates;
	}

	public synchronized int count() {
		return waypoints.size();
	}

	private synchronized void load() {
		if (!Files.exists(storageFile)) {
			save();
			return;
		}
		try {
			String json = Files.readString(storageFile, StandardCharsets.UTF_8);
			List<Waypoint> loaded = GSON.fromJson(json, LIST_TYPE);
			waypoints.clear();
			if (loaded != null) {
				waypoints.addAll(loaded);
			}
		} catch (IOException e) {
			LOGGER.error("Failed to load waypoints, starting with an empty collection", e);
		}
	}

	public synchronized void save() {
		try {
			Files.createDirectories(storageFile.getParent());
			Path tmp = storageFile.resolveSibling(storageFile.getFileName() + ".tmp");
			Files.writeString(tmp, GSON.toJson(waypoints), StandardCharsets.UTF_8);
			Files.move(tmp, storageFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			LOGGER.error("Failed to save waypoints", e);
		}
	}

	/** Imports a waypoint "collection" file (same JSON shape), merging by id. */
	public synchronized int importCollection(Path file) throws IOException {
		String json = Files.readString(file, StandardCharsets.UTF_8);
		List<Waypoint> imported = GSON.fromJson(json, LIST_TYPE);
		if (imported == null) {
			return 0;
		}
		Set<String> existingIds = new LinkedHashSet<>();
		for (Waypoint w : waypoints) {
			existingIds.add(w.id);
		}
		int added = 0;
		for (Waypoint w : imported) {
			if (!existingIds.contains(w.id)) {
				waypoints.add(w);
				added++;
			}
		}
		if (added > 0) {
			save();
		}
		return added;
	}

	/** Exports the full collection (or just one category, if given) to a file. */
	public synchronized void exportCollection(Path file, String categoryOrNull) throws IOException {
		List<Waypoint> toExport = categoryOrNull == null ? waypoints : inCategory(categoryOrNull);
		Files.createDirectories(file.getParent());
		Files.writeString(file, GSON.toJson(toExport), StandardCharsets.UTF_8);
	}
}
