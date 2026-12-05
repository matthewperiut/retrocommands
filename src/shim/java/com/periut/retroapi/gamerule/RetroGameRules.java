package com.periut.retroapi.gamerule;

/** Stand-in: game rules are RetroAPI's; commands only read the /fill limit, fixed here at its default. */
public final class RetroGameRules {
	private RetroGameRules() {}

	public static final RetroGameRule MAX_BLOCK_MODIFICATIONS = null;

	public static int getInt(RetroGameRule rule) {
		return 32768;
	}

	public static void clearRemote() {
	}
}
