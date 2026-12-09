package com.periut.retrocommands.osl.networking.api.client;

import com.periut.retrocommands.osl.networking.api.PacketBuffer;

import java.io.IOException;

/** Same shape as OSL's, so the compiled lambdas (SAM {@code handle(Context, Object)}) line up. */
public interface ClientPacketListener<T> {
	void handle(Context ctx, T data) throws IOException;

	@FunctionalInterface
	interface Buffer extends ClientPacketListener<PacketBuffer> {
	}

	interface Context {
		void ensureOnMainThread();
	}
}
