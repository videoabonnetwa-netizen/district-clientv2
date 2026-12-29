package com.districtclient;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class Hud {
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
	private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
	private static boolean wasLeft, wasRight;
	private static final EquipmentSlot[] ARMOR = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	public static void render(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;

		// Count clicks once per frame.
		long now = System.currentTimeMillis();
		boolean left = mc.options.keyAttack.isDown();
		boolean right = mc.options.keyUse.isDown();
		if (left && !wasLeft) LEFT.add(now);
		if (right && !wasRight) RIGHT.add(now);
		wasLeft = left;
		wasRight = right;
		while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
		while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();

		draw(g);
	}

	/** Also used by the HUD editor, where there may be no player. */
	public static void draw(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		Config.Data c = Config.data;

		if (c.fps.on) label(g, c.fps, mc.getFps() + " FPS");
		if (c.cps.on) label(g, c.cps, LEFT.size() + " | " + RIGHT.size() + " CPS");
		if (c.ping.on) {
			PlayerInfo info = mc.player == null || mc.getConnection() == null ? null
					: mc.getConnection().getPlayerInfo(mc.player.getUUID());
			label(g, c.ping, (info == null ? 0 : info.getLatency()) + " ms");
		}
		if (c.coords.on) {
			label(g, c.coords, mc.player == null ? "XYZ 0 0 0" : String.format("XYZ %d %d %d  %s",
					(int) Math.floor(mc.player.getX()), (int) Math.floor(mc.player.getY()),
					(int) Math.floor(mc.player.getZ()), mc.player.getDirection().getName()));
		}
		if (c.keys.on) {
			int x = c.keys.x, y = c.keys.y;
			key(g, "W", x + 21, y, 20, mc.options.keyUp.isDown());
			key(g, "A", x, y + 21, 20, mc.options.keyLeft.isDown());
			key(g, "S", x + 21, y + 21, 20, mc.options.keyDown.isDown());
			key(g, "D", x + 42, y + 21, 20, mc.options.keyRight.isDown());
			key(g, "SPACE", x, y + 42, 62, mc.options.keyJump.isDown());
		}
		if (c.armor.on) {
			int y = c.armor.y;
			for (EquipmentSlot slot : ARMOR) {
				if (mc.player != null) {
					ItemStack stack = mc.player.getItemBySlot(slot);
					if (!stack.isEmpty()) {
						g.item(stack, c.armor.x, y);
						if (stack.isDamageableItem()) {
							String left = String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
							g.text(mc.font, left, c.armor.x + 20, y + 4, Theme.TEXT, true);
						}
					}
				} else {
					g.fill(c.armor.x, y, c.armor.x + 16, y + 16, Theme.PANEL);
				}
				y += 17;
			}
		}
	}

	private static void label(GuiGraphicsExtractor g, Config.Widget w, String text) {
		Minecraft mc = Minecraft.getInstance();
		g.fill(w.x, w.y, w.x + mc.font.width(text) + 8, w.y + 12, Theme.PANEL);
		g.text(mc.font, text, w.x + 4, w.y + 2, Theme.TEXT, true);
	}

	private static void key(GuiGraphicsExtractor g, String name, int x, int y, int width, boolean down) {
		g.fill(x, y, x + width, y + 20, down ? Theme.ACCENT : Theme.PANEL);
		g.centeredText(Minecraft.getInstance().font, name, x + width / 2, y + 6, Theme.TEXT);
	}
}
