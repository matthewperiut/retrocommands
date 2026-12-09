package com.periut.retrocommands.osl.networking.api.server;

import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.io.IOException;

/** Same shape as OSL's, so the compiled lambdas (SAM {@code handle(Context, Object)}) line up. */
public interface ServerPacketListener<T> {
	void handle(Context ctx, T data) throws IOException;

	@FunctionalInterface
	interface Buffer extends ServerPacketListener<PacketBuffer> {
	}

	interface Context {
		ServerPlayerEntity player();

		void ensureOnMainThread();
	}
}
