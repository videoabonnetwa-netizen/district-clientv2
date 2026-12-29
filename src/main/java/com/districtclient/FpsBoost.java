package com.districtclient;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

/** One-click low settings. Your old values are saved and restored when switched off. */
public class FpsBoost {
	public static class Saved {
		int render, simulation, biomeBlend, maxFps;
		double entityDistance;
		boolean entityShadows, vsync;
		ParticleStatus particles;
		CloudStatus clouds;
	}

	public static void toggle() {
		Options o = Minecraft.getInstance().options;
		Saved s = Config.data.beforeBoost;
		if (s == null) {
			s = new Saved();
			s.render = o.renderDistance().get();
			s.simulation = o.simulationDistance().get();
			s.biomeBlend = o.biomeBlendRadius().get();
			s.maxFps = o.framerateLimit().get();
			s.entityDistance = o.entityDistanceScaling().get();
			s.entityShadows = o.entityShadows().get();
			s.vsync = o.enableVsync().get();
			s.particles = o.particles().get();
			s.clouds = o.cloudStatus().get();
			Config.data.beforeBoost = s;

			o.renderDistance().set(Math.min(s.render, 8));
			o.simulationDistance().set(5);
			o.biomeBlendRadius().set(0);
			o.framerateLimit().set(260); // 260 = unlimited
			o.entityDistanceScaling().set(0.75);
			o.entityShadows().set(false);
			o.enableVsync().set(false);
			o.particles().set(ParticleStatus.DECREASED);
			o.cloudStatus().set(CloudStatus.OFF);
		} else {
			o.renderDistance().set(s.render);
			o.simulationDistance().set(s.simulation);
			o.biomeBlendRadius().set(s.biomeBlend);
			o.framerateLimit().set(s.maxFps);
			o.entityDistanceScaling().set(s.entityDistance);
			o.entityShadows().set(s.entityShadows);
			o.enableVsync().set(s.vsync);
			o.particles().set(s.particles);
			o.cloudStatus().set(s.clouds);
			Config.data.beforeBoost = null;
		}
		o.save();
		Config.save();
	}
}
