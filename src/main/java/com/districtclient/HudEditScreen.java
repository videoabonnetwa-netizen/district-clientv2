package com.districtclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Click a HUD element to pick it up, click again to drop it. */
public class HudEditScreen extends Screen {
	private final Screen parent;
	private Config.Widget held;

	public HudEditScreen(Screen parent) {
		super(Component.literal("Move HUD"));
		this.parent = parent;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (held != null) {
			held.x = Math.max(0, Math.min(mouseX, width - 20));
			held.y = Math.max(0, Math.min(mouseY, height - 12));
		}
		g.fill(0, 0, width, height, 0x90000000);
		g.centeredText(font, "Click to pick up, click to drop. Esc to save.", width / 2, height / 2, Theme.TEXT);
		Hud.draw(g);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (held != null) {
			held = null;
			return true;
		}
		Config.Data c = Config.data;
		double x = event.x(), y = event.y();
		if (hit(c.fps, x, y, 50, 12)) held = c.fps;
		else if (hit(c.cps, x, y, 60, 12)) held = c.cps;
		else if (hit(c.ping, x, y, 40, 12)) held = c.ping;
		else if (hit(c.coords, x, y, 100, 12)) held = c.coords;
		else if (hit(c.keys, x, y, 62, 62)) held = c.keys;
		else if (hit(c.armor, x, y, 40, 68)) held = c.armor;
		return true;
	}

	private static boolean hit(Config.Widget w, double x, double y, int width, int height) {
		return w.on && x >= w.x && x < w.x + width && y >= w.y && y < w.y + height;
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.gui.setScreen(parent);
	}
}
