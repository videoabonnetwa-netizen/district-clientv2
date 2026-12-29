package com.districtclient;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class MainMenuScreen extends TileScreen {
	public MainMenuScreen() {
		super("D I S T R I C T   C L I E N T");
	}

	@Override
	protected void build() {
		int x = width / 2 - 90;
		int y = height / 2 - 70;
		tile(x, y, 180, "Singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
		tile(x, y + 26, 180, "Multiplayer", () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
		tile(x, y + 52, 180, "Client Mods", () -> minecraft.gui.setScreen(new ModsScreen(this)));
		tile(x, y + 78, 180, "Options", () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false)));
		tile(x, y + 104, 180, "Quit", () -> minecraft.stop());
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
