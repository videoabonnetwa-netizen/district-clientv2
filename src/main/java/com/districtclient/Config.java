package com.districtclient;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
	public static class Widget {
		public boolean on = true;
		public int x;
		public int y;

		public Widget() { }

		Widget(int x, int y) {
			this.x = x;
			this.y = y;
		}
	}

	public static class Data {
		public Widget fps = new Widget(4, 4);
		public Widget cps = new Widget(4, 18);
		public Widget ping = new Widget(4, 32);
		public Widget coords = new Widget(4, 46);
		public Widget keys = new Widget(4, 62);
		public Widget armor = new Widget(4, 130);
		public boolean zoom = true;
		public FpsBoost.Saved beforeBoost; // null = boost off
	}

	public static Data data = new Data();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("district-client.json");
	}

	public static void load() {
		try {
			if (Files.exists(file())) {
				Data loaded = new Gson().fromJson(Files.readString(file()), Data.class);
				if (loaded != null) data = loaded;
			}
		} catch (Exception e) {
			System.err.println("[District] Could not load config: " + e);
		}
	}

	public static void save() {
		try {
			Files.writeString(file(), new Gson().toJson(data));
		} catch (Exception e) {
			System.err.println("[District] Could not save config: " + e);
		}
	}
}
