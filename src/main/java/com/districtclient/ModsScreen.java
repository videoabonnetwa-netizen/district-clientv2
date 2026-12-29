package com.districtclient;

import net.minecraft.client.gui.screens.Screen;

public class ModsScreen extends TileScreen {
	private final Screen parent;

	public ModsScreen(Screen parent) {
		super("CLIENT MODS");
		this.parent = parent;
	}

	@Override
	protected void build() {
		Config.Data c = Config.data;
		int l = width / 2 - 154;
		int r = width / 2 + 4;
		int y = height / 2 - 76;
		widget(l, y, "FPS Counter", c.fps);
		widget(r, y, "CPS Counter", c.cps);
		widget(l, y + 26, "Ping", c.ping);
		widget(r, y + 26, "Coordinates", c.coords);
		widget(l, y + 52, "Keystrokes", c.keys);
		widget(r, y + 52, "Armor Status", c.armor);
		toggle(l, y + 78, 150, "Zoom (C)", () -> c.zoom, () -> {
			c.zoom = !c.zoom;
			Config.save();
		});
		toggle(r, y + 78, 150, "Toggle Sprint", () -> minecraft.options.toggleSprint().get(), () -> {
			minecraft.options.toggleSprint().set(!minecraft.options.toggleSprint().get());
			minecraft.options.save();
		});
		toggle(l, y + 104, 150, "FPS Boost", () -> Config.data.beforeBoost != null, FpsBoost::toggle);
		tile(r, y + 104, 150, "PvP Settings", () -> minecraft.gui.setScreen(new PvpScreen(this)));
		tile(l, y + 130, 150, "Move HUD", () -> minecraft.gui.setScreen(new HudEditScreen(this)));
		tile(r, y + 130, 150, "Done", this::onClose);
	}

	private void widget(int x, int y, String name, Config.Widget w) {
		toggle(x, y, 150, name, () -> w.on, () -> {
			w.on = !w.on;
			Config.save();
		});
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
