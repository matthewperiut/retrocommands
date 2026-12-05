package com.periut.retroapi.gamemode;

import net.minecraft.entity.player.PlayerEntity;

/** Stand-in: flight and noclip belong to RetroAPI's game modes, so here nobody ever flies. */
public final class RetroFlight {
	private RetroFlight() {}

	public static boolean isFlying(PlayerEntity player) {
		return false;
	}

	public static boolean ignoresBlocks(PlayerEntity player) {
		return false;
	}

	public static boolean ignoresBlocks(String name) {
		return false;
	}

	public static double speed(String name) {
		return 1.0;
	}
}
