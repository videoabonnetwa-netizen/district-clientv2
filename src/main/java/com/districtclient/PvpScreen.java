package com.districtclient;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;

/** Shortcuts to vanilla settings that matter in PvP. */
public class PvpScreen extends TileScreen {
	private final Screen parent;

	public PvpScreen(Screen parent) {
		super("PVP SETTINGS");
		this.parent = parent;
	}

	@Override
	protected void build() {
		Options o = minecraft.options;
		int l = width / 2 - 154;
		int r = width / 2 + 4;
		int y = height / 2 - 76;
		flag(l, y, "View Bobbing", o.bobView());
		flag(r, y, "Raw Mouse Input", o.rawMouseInput());
		flag(l, y + 26, "Toggle Sprint", o.toggleSprint());
		flag(r, y + 26, "Toggle Sneak", o.toggleCrouch());
		flag(l, y + 52, "Auto Jump", o.autoJump());
		flag(r, y + 52, "Hide Lightning Flash", o.hideLightningFlash());
		amount(l, y + 78, "Damage Tilt", o.damageTiltStrength());
		amount(r, y + 78, "FOV Effects", o.fovEffectScale());
		amount(l, y + 104, "Screen Effects", o.screenEffectScale());
		amount(r, y + 104, "Full Brightness", o.gamma());
		tile(l, y + 130, 150, "Use PvP Preset", () -> {
			o.bobView().set(false);
			o.rawMouseInput().set(true);
			o.toggleSprint().set(true);
			o.autoJump().set(false);
			o.hideLightningFlash().set(true);
			o.damageTiltStrength().set(0.0);
			o.fovEffectScale().set(0.0);
			o.screenEffectScale().set(0.0);
			o.gamma().set(1.0);
			o.save();
		});
		tile(r, y + 130, 150, "Done", this::onClose);
	}

	private void flag(int x, int y, String name, OptionInstance<Boolean> option) {
		toggle(x, y, 150, name, option::get, () -> {
			option.set(!option.get());
			minecraft.options.save();
		});
	}

	/** Switches a 0-100% setting between off and full. */
	private void amount(int x, int y, String name, OptionInstance<Double> option) {
		toggle(x, y, 150, name, () -> option.get() > 0.5, () -> {
			option.set(option.get() > 0.5 ? 0.0 : 1.0);
			minecraft.options.save();
		});
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
