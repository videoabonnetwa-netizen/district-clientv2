package com.districtclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class DistrictClient implements ClientModInitializer {
	public static final String MOD_ID = "district-client";
	private static KeyMapping menuKey;
	private static KeyMapping zoomKey;
	private static Integer fovBeforeZoom;

	@Override
	public void onInitializeClient() {
		Config.load();
		KeyMapping.Category category = KeyMapping.Category.register(id("keys"));
		menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.district-client.menu",
				InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.district-client.zoom",
				InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

		HudElementRegistry.addLast(id("hud"), (graphics, delta) -> Hud.render(graphics));
		ClientTickEvents.END_CLIENT_TICK.register(DistrictClient::tick);

		// Restyle the in-game menu. Vanilla buttons stay, so Disconnect keeps working.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof PauseScreen)) return;
			ScreenEvents.afterBackground(screen).register((s, graphics, mouseX, mouseY, delta) -> {
				graphics.fill(width / 2 - 114, 0, width / 2 + 114, height, 0xB00E1016);
				graphics.fill(width / 2 - 114, 0, width / 2 - 112, height, Theme.ACCENT);
				graphics.fill(width / 2 + 112, 0, width / 2 + 114, height, Theme.ACCENT);
				graphics.text(client.font, "DISTRICT CLIENT", 6, 6, Theme.ACCENT, true);
			});
			Screens.getWidgets(screen).add(Button.builder(Component.literal("Client Mods"),
					b -> client.gui.setScreen(new ModsScreen(screen)))
					.bounds(6, height - 26, 90, 20).build());
		});
	}

	private static void tick(Minecraft client) {
		// Swap the vanilla main menu for ours.
		if (client.gui.screen() != null && client.gui.screen().getClass() == TitleScreen.class) {
			client.gui.setScreen(new MainMenuScreen());
		}
		while (menuKey.consumeClick()) {
			if (client.gui.screen() == null) client.gui.setScreen(new ModsScreen(null));
		}
		// Zoom: lowers the normal FOV option while the key is held, then puts it back.
		boolean zoom = Config.data.zoom && zoomKey.isDown() && client.gui.screen() == null;
		if (zoom && fovBeforeZoom == null) {
			fovBeforeZoom = client.options.fov().get();
			client.options.fov().set(30);
		} else if (!zoom && fovBeforeZoom != null) {
			client.options.fov().set(fovBeforeZoom);
			fovBeforeZoom = null;
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
