package com.example.targethealth;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved settings (config/targethealth.json). Colors are stored as 0xRRGGBB. */
public class TargetHealthConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static TargetHealthConfig instance;

	/** Horizontal offset from the center of the screen, in GUI pixels. */
	public int offsetX = 0;
	/** Vertical offset from the center of the screen, in GUI pixels. */
	public int offsetY = 12;
	public int normalColor = 0xFFFFFF;
	public int absorptionColor = 0xFFAA00;

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("targethealth.json");
	}

	public static TargetHealthConfig get() {
		if (instance == null) {
			load();
		}
		return instance;
	}

	public static void load() {
		TargetHealthConfig loaded = null;
		try {
			Path p = path();
			if (Files.exists(p)) {
				loaded = GSON.fromJson(Files.readString(p), TargetHealthConfig.class);
			}
		} catch (Exception ignored) {
			// bad or missing file -> fall back to defaults
		}
		instance = loaded != null ? loaded : new TargetHealthConfig();
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(get()));
		} catch (IOException ignored) {
			// not fatal: settings just won't persist
		}
	}

	public void resetToDefaults() {
		offsetX = 0;
		offsetY = 12;
		normalColor = 0xFFFFFF;
		absorptionColor = 0xFFAA00;
	}
}
