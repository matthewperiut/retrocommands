package com.periut.retrocommands.osl.networking.api.client;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;
import com.periut.retrocommands.osl.core.api.util.function.IOConsumer;
import com.periut.retrocommands.osl.impl.OslClientBridge;
import com.periut.retrocommands.osl.impl.OslShim;
import com.periut.retrocommands.osl.impl.ShimClient;
import com.periut.retrocommands.osl.networking.api.PacketBuffer;

public final class ClientPlayNetworking {
	private ClientPlayNetworking() {}

	public static void registerListener(NamespacedIdentifier channel, ClientPacketListener.Buffer listener) {
		if (OslShim.REAL_OSL) {
			OslClientBridge.registerListener(channel, listener);
		} else {
			ShimClient.LISTENERS.put(channel.toString(), listener);
		}
	}

	public static boolean isPlayReady(NamespacedIdentifier channel) {
		return OslShim.REAL_OSL ? OslClientBridge.isPlayReady(channel) : ShimClient.isPlayReady(channel.toString());
	}

	public static void send(NamespacedIdentifier channel, IOConsumer<PacketBuffer> writer) {
		if (!isPlayReady(channel)) {
			return;
		}
		byte[] data = OslShim.write(channel, writer);
		if (data == null) {
			return;
		}
		if (OslShim.REAL_OSL) {
			OslClientBridge.send(channel, data);
		} else {
			ShimClient.send(channel.toString(), data);
		}
	}
}
