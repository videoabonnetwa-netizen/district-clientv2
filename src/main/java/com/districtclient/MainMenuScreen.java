package com.districtclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class MainMenuScreen extends TileScreen {
	private static final Identifier BACKGROUND = DistrictClient.id("textures/gui/background.png");
	private static final Identifier LOGO = DistrictClient.id("textures/gui/logo.png");
	private final float[] hover = new float[5];
	private long last = System.currentTimeMillis();

	public MainMenuScreen() {
		super("District Client");
	}

	@Override
	protected void build() {
		int y = Math.max(70, height / 2 - 50);
		tile(18, y, 154, "Singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
		tile(18, y + 26, 154, "Multiplayer", () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
		tile(18, y + 52, 154, "Client Mods", () -> minecraft.gui.setScreen(new ModsScreen(this)));
		tile(18, y + 78, 154, "Options", () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false)));
		tile(18, y + 104, 154, "Quit", () -> minecraft.stop());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		long now = System.currentTimeMillis();
		float step = Math.min(1f, (now - last) / 120f);
		last = now;

		// Background art, scaled to cover the whole window.
		float scale = Math.max(width / 960f, height / 540f);
		int w = (int) Math.ceil(960 * scale);
		int h = (int) Math.ceil(540 * scale);
		g.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, (width - w) / 2, (height - h) / 2, 0, 0, w, h, w, h);

		// Rising embers.
		for (int i = 0; i < 40; i++) {
			int x = (i * 97 + (int) (Math.sin(now / 900.0 + i) * 8) + width) % width;
			int y = height - (int) ((now / (30 + i % 5 * 9) + i * 53) % height);
			g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x90FF8C69);
		}

		g.fill(0, 0, 190, height, 0xC00A0B12);
		g.fill(190, 0, 191, height, Theme.ACCENT);
		g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 18, 20, 0, 0, 160, 40, 160, 40);

		for (int i = 0; i < tiles.size(); i++) {
			Tile t = tiles.get(i);
			boolean over = mouseX >= t.x() && mouseX < t.x() + t.w() && mouseY >= t.y() && mouseY < t.y() + 22;
			hover[i] += ((over ? 1f : 0f) - hover[i]) * step;
			int x = t.x() + Math.round(hover[i] * 6);
			g.fill(x, t.y(), x + t.w(), t.y() + 22, over ? 0xF0301C2A : 0xC0161922);
			g.fill(x, t.y(), x + 2 + Math.round(hover[i] * 2), t.y() + 22, Theme.ACCENT);
			g.text(font, t.label(), x + 14, t.y() + 7, Theme.TEXT, true);
		}
		g.text(font, "Minecraft 26.2", width - font.width("Minecraft 26.2") - 6, height - 12, Theme.TEXT, true);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
