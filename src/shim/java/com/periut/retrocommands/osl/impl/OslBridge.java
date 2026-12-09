package com.periut.retrocommands.osl.impl;

import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.networking.api.ChannelIdentifiers;
import net.ornithemc.osl.networking.api.ChannelRegistry;
import net.ornithemc.osl.networking.api.server.ServerConnectionEvents;
import net.ornithemc.osl.networking.api.server.ServerPacketListener;
import net.ornithemc.osl.networking.api.server.ServerPlayNetworking;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Forwards the stand-in API to real OSL when it is installed. The only class besides
 * {@link OslClientBridge} that touches real OSL, and only loaded when {@link OslShim#REAL_OSL}.
 * The build's relocation skips this package, so these imports stay real OSL.
 */
public final class OslBridge {
	private static final Map<String, NamespacedIdentifier> IDS = new ConcurrentHashMap<>();

	private OslBridge() {}

	static NamespacedIdentifier real(com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier channel) {
		return IDS.computeIfAbsent(channel.toString(), s -> ChannelIdentifiers.from(channel.namespace(), channel.identifier()));
	}

	static void init() {
		ServerConnectionEvents.PLAY_READY.register(context ->
			com.periut.retrocommands.osl.networking.api.server.ServerConnectionEvents.PLAY_READY.invoker().accept(context::player));
	}

	public static void register(com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier channel, boolean clientbound, boolean serverbound) {
		ChannelRegistry.register(real(channel), clientbound, serverbound);
	}

	public static void registerServerListener(com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier channel,
	                                          com.periut.retrocommands.osl.networking.api.server.ServerPacketListener.Buffer listener) {
		ServerPlayNetworking.registerLegacyListener(real(channel), (ServerPacketListener.Bytes) (context, bytes) ->
			listener.handle(new com.periut.retrocommands.osl.networking.api.server.ServerPacketListener.Context() {
				@Override
				public ServerPlayerEntity player() {
					return context.player();
				}

				@Override
				public void ensureOnMainThread() {
					context.ensureOnMainThread(); // OSL's own exception, so OSL re-queues the packet
				}
			}, new PacketBuffer(bytes)));
	}

	public static boolean isPlayReady(ServerPlayerEntity player, com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier channel) {
		return ServerPlayNetworking.isPlayReady(player, real(channel));
	}

	public static void send(ServerPlayerEntity player, com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier channel, byte[] data) {
		ServerPlayNetworking.send(player, real(channel), data);
	}
}
