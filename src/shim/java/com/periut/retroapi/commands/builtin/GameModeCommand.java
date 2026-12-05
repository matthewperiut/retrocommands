package com.periut.retroapi.commands.builtin;

import com.mojang.brigadier.CommandDispatcher;
import com.periut.retroapi.commands.RegistrationEnvironment;
import com.periut.retroapi.commands.RetroCommandSource;

/** Stand-in: this command drives a RetroAPI system that Retro Commands does not carry, so it registers nothing. */
public final class GameModeCommand {
	private GameModeCommand() {}

	public static void register(CommandDispatcher<RetroCommandSource> dispatcher, RegistrationEnvironment environment) {
	}
}
