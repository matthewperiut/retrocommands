package com.periut.retrocommands.osl.networking.api.server;

import com.periut.retrocommands.osl.core.api.events.Event;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.util.function.Consumer;

public final class ServerConnectionEvents {
	private ServerConnectionEvents() {}

	/** A client finished the OSL handshake: from here on {@code isPlayReady} answers for its channels. */
	public static final Event<Consumer<PlayReadyContext>> PLAY_READY = Event.consumer();

	public interface PlayReadyContext {
		ServerPlayerEntity player();
	}
}
