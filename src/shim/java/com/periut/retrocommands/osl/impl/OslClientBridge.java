package com.periut.retrocommands.osl.impl;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;
import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import net.ornithemc.osl.networking.api.client.ClientPacketListener;
import net.ornithemc.osl.networking.api.client.ClientPlayNetworking;

/** Client counterpart of {@link OslBridge}; separate so a dedicated server never loads OSL's client classes. */
public final class OslClientBridge {
	private OslClientBridge() {}

	public static void registerListener(NamespacedIdentifier channel,
	                                    com.periut.retrocommands.osl.networking.api.client.ClientPacketListener.Buffer listener) {
		ClientPlayNetworking.registerLegacyListener(OslBridge.real(channel), (ClientPacketListener.Bytes) (context, bytes) ->
			listener.handle(context::ensureOnMainThread, new PacketBuffer(bytes)));
	}

	public static boolean isPlayReady(NamespacedIdentifier channel) {
		return ClientPlayNetworking.isPlayReady(OslBridge.real(channel));
	}

	public static void send(NamespacedIdentifier channel, byte[] data) {
		ClientPlayNetworking.send(OslBridge.real(channel), data);
	}
}
