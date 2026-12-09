package com.periut.retrocommands.osl.networking.api.server;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;
import com.periut.retrocommands.osl.core.api.util.function.IOConsumer;
import com.periut.retrocommands.osl.impl.OslBridge;
import com.periut.retrocommands.osl.impl.OslShim;
import com.periut.retrocommands.osl.impl.ShimServer;
import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;

public final class ServerPlayNetworking {
	private ServerPlayNetworking() {}

	public static void registerListener(NamespacedIdentifier channel, ServerPacketListener.Buffer listener) {
		if (OslShim.REAL_OSL) {
			OslBridge.registerServerListener(channel, listener);
		} else {
			ShimServer.LISTENERS.put(channel.toString(), listener);
		}
	}

	public static boolean isPlayReady(ServerPlayerEntity player, NamespacedIdentifier channel) {
		return OslShim.REAL_OSL ? OslBridge.isPlayReady(player, channel) : ShimServer.isPlayReady(player, channel.toString());
	}

	public static void send(ServerPlayerEntity player, NamespacedIdentifier channel, IOConsumer<PacketBuffer> writer) {
		if (!isPlayReady(player, channel)) {
			return;
		}
		byte[] data = OslShim.write(channel, writer);
		if (data == null) {
			return;
		}
		if (OslShim.REAL_OSL) {
			OslBridge.send(player, channel, data);
		} else {
			ShimServer.send(player, channel.toString(), data);
		}
	}
}
