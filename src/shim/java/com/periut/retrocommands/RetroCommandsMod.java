package com.periut.retrocommands;

import com.periut.retrocommands.osl.impl.OslShim;
import com.periut.retroapi.commands.RetroCommands;
import com.periut.retroapi.commands.network.ServerCommandNetworking;
import com.periut.retroapi.commands.util.NetworkingUtil;
import net.ornithemc.osl.networking.api.server.ServerConnectionEvents;

/**
 * Entrypoints of standalone Retro Commands: the three calls RetroAPI makes to start its command
 * system. Fabric Loader does not load this mod at all when RetroAPI is installed (RetroAPI provides
 * the {@code retrocommands} id), so the two never run side by side.
 */
public final class RetroCommandsMod {
	private RetroCommandsMod() {}

	public static void init() {
		OslShim.init(); // before anything below registers a channel
		RetroCommands.init();
	}

	public static void initClient() {
		NetworkingUtil.registerClient();
	}

	public static void initServer() {
		ServerConnectionEvents.PLAY_READY.register(context -> ServerCommandNetworking.sendTree(context.player()));
	}
}
