package com.chunkvision.advchunkvis.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Handles persistence of {@link ModConfig} to
 * {@code config/advchunkvis.json}, with atomic writes (write to a
 * temp file, then move) and a one-file backup kept so a crash mid
 * write never destroys both copies.
 */
public final class ConfigManager {

	private static final Logger LOGGER = LoggerFactory.getLogger("advchunkvis/config");
	private static final Gson GSON = new GsonBuilder()
			.setPrettyPrinting()
			.disableHtmlEscaping()
			.create();

	private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir();
	private static final Path CONFIG_FILE = CONFIG_DIR.resolve("advchunkvis.json");
	private static final Path CONFIG_BACKUP = CONFIG_DIR.resolve("advchunkvis.json.bak");
	private static final Path WAYPOINTS_FILE = CONFIG_DIR.resolve("advchunkvis_waypoints.json");

	private static ModConfig instance;

	private ConfigManager() {
	}

	public static synchronized ModConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	public static Path waypointsFile() {
		return WAYPOINTS_FILE;
	}

	public static synchronized ModConfig load() {
		if (!Files.exists(CONFIG_FILE)) {
			ModConfig fresh = new ModConfig();
			instance = fresh;
			save();
			return fresh;
		}

		try {
			String json = Files.readString(CONFIG_FILE, StandardCharsets.UTF_8);
			ModConfig loaded = GSON.fromJson(json, ModConfig.class);
			if (loaded == null) {
				throw new JsonSyntaxException("Config file deserialized to null");
			}
			// Fill in anything missing due to version migration (e.g. a
			// new field added by a mod update that an old config file
			// predates) by merging onto a fresh default instance.
			ModConfig merged = mergeWithDefaults(loaded);
			instance = merged;
			return merged;
		} catch (IOException | JsonSyntaxException e) {
			LOGGER.warn("Failed to read advchunkvis.json, attempting backup recovery", e);
			return recoverFromBackup();
		}
	}

	private static ModConfig recoverFromBackup() {
		if (Files.exists(CONFIG_BACKUP)) {
			try {
				String json = Files.readString(CONFIG_BACKUP, StandardCharsets.UTF_8);
				ModConfig loaded = GSON.fromJson(json, ModConfig.class);
				if (loaded != null) {
					LOGGER.info("Recovered advchunkvis config from backup");
					instance = mergeWithDefaults(loaded);
					save();
					return instance;
				}
			} catch (IOException | JsonSyntaxException e) {
				LOGGER.error("Backup config was also unreadable, falling back to defaults", e);
			}
		}
		ModConfig fresh = new ModConfig();
		instance = fresh;
		save();
		return fresh;
	}

	private static ModConfig mergeWithDefaults(ModConfig loaded) {
		// Gson leaves fields absent from the JSON at whatever the no-arg
		// constructor set them to, which is already the default value,
		// so a straight field-for-field object is already "merged" as
		// long as the no-arg constructor ran - which fromJson guarantees
		// for a class with a default constructor. Nothing further to do,
		// this method exists as the explicit seam for future migrations.
		return loaded;
	}

	public static synchronized void save() {
		if (instance == null) {
			return;
		}
		try {
			Files.createDirectories(CONFIG_DIR);

			if (Files.exists(CONFIG_FILE)) {
				Files.copy(CONFIG_FILE, CONFIG_BACKUP, StandardCopyOption.REPLACE_EXISTING);
			}

			Path tmp = CONFIG_DIR.resolve("advchunkvis.json.tmp");
			String json = GSON.toJson(instance);
			Files.writeString(tmp, json, StandardCharsets.UTF_8);
			Files.move(tmp, CONFIG_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			LOGGER.error("Failed to save advchunkvis.json", e);
		}
	}

	public static Gson gson() {
		return GSON;
	}
}
