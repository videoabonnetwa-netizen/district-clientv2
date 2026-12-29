package com.districtclient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Base class for our flat-style menus. */
public abstract class TileScreen extends Screen {
	protected record Tile(int x, int y, int w, String label, BooleanSupplier on, Runnable action) {
		boolean has(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + 22;
		}
	}

	protected final List<Tile> tiles = new ArrayList<>();

	protected TileScreen(String title) {
		super(Component.literal(title));
	}

	@Override
	protected void init() {
		tiles.clear();
		build();
	}

	protected abstract void build();

	protected void tile(int x, int y, int w, String label, Runnable action) {
		tiles.add(new Tile(x, y, w, label, null, action));
	}

	protected void toggle(int x, int y, int w, String label, BooleanSupplier on, Runnable action) {
		tiles.add(new Tile(x, y, w, label, on, action));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fillGradient(0, 0, width, height, 0xFF12141C, 0xFF2A0E16);
		g.centeredText(font, getTitle().getString(), width / 2, Math.max(8, height / 2 - 96), Theme.ACCENT);
		for (Tile t : tiles) {
			boolean hover = t.has(mouseX, mouseY);
			g.fill(t.x, t.y, t.x + t.w, t.y + 22, hover ? Theme.HOVER : Theme.PANEL);
			if (hover) g.fill(t.x, t.y, t.x + 2, t.y + 22, Theme.ACCENT);
			boolean off = t.on != null && !t.on.getAsBoolean();
			String text = t.on == null ? t.label : t.label + (off ? ": OFF" : ": ON");
			g.centeredText(font, text, t.x + t.w / 2, t.y + 7, off ? Theme.MUTED : Theme.TEXT);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			for (Tile t : tiles) {
				if (t.has(event.x(), event.y())) {
					t.action.run();
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}
}
