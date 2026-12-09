package com.periut.retrocommands.osl.impl;

import com.periut.retrocommands.osl.mixin.ServerPlayNetworkHandlerAccessor;
import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import com.periut.retrocommands.osl.networking.api.server.ServerConnectionEvents;
import com.periut.retrocommands.osl.networking.api.server.ServerPacketListener;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.NetworkHandler;
import net.minecraft.server.network.ServerPlayNetworkHandler;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Server half of the stand-in, used only when real OSL is absent. */
public final class ShimServer {
	public static final Map<String, ServerPacketListener.Buffer> LISTENERS = Collections.synchronizedMap(new LinkedHashMap<>());
	/** The channels each OSL client listens on, from its handshake. No entry = not play-ready. */
	private static final Map<ServerPlayNetworkHandler, Set<String>> CLIENT_CHANNELS = Collections.synchronizedMap(new WeakHashMap<>());

	private ShimServer() {}

	public static boolean isPlayReady(ServerPlayerEntity player, String channel) {
		Set<String> channels = player.networkHandler == null ? null : CLIENT_CHANNELS.get(player.networkHandler);
		return channels != null && channels.contains(channel);
	}

	public static void send(ServerPlayerEntity player, String channel, byte[] data) {
		player.networkHandler.sendPacket(new PayloadPacket(channel, data));
	}

	/** Sent right after login to a client that announced OSL in its handshake, as OSL's server does. */
	public static void sendHandshake(ServerPlayerEntity player) {
		send(player, OslShim.HANDSHAKE_CHANNEL, OslShim.writeHandshake(LISTENERS.keySet()));
	}

	static void handle(NetworkHandler networkHandler, String channel, byte[] data) {
		if (!(networkHandler instanceof ServerPlayNetworkHandler handler)) {
			return;
		}
		ServerPlayerEntity player = ((ServerPlayNetworkHandlerAccessor) handler).retrocommands$getPlayer();
		try {
			if (OslShim.HANDSHAKE_CHANNEL.equals(channel)) {
				CLIENT_CHANNELS.put(handler, OslShim.readHandshake(data));
				ServerConnectionEvents.PLAY_READY.invoker().accept(() -> player);
				return;
			}
			ServerPacketListener.Buffer listener = LISTENERS.get(channel);
			if (listener != null) {
				listener.handle(new ServerPacketListener.Context() {
					@Override
					public ServerPlayerEntity player() {
						return player;
					}

					@Override
					public void ensureOnMainThread() {
						// vanilla b1.7.3 applies packets on the main thread already
					}
				}, new PacketBuffer(data));
			}
		} catch (Exception e) {
			OslShim.LOGGER.warn("error handling custom payload on channel '" + channel + "'", e);
		}
	}
}
