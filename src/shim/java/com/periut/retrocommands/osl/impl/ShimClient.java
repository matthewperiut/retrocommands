package com.periut.retrocommands.osl.impl;

import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import com.periut.retrocommands.osl.networking.api.client.ClientPacketListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.ClientNetworkHandler;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Client half of the stand-in, used only when real OSL is absent. */
public final class ShimClient {
	public static final Map<String, ClientPacketListener.Buffer> LISTENERS = Collections.synchronizedMap(new LinkedHashMap<>());
	private static final ClientPacketListener.Context CONTEXT = () -> {
		// vanilla b1.7.3 applies packets on the main thread already
	};

	/** The server's channels, from its handshake, and the connection they belong to. */
	private static volatile ClientNetworkHandler handshakeHandler;
	private static volatile Set<String> serverChannels;

	private ShimClient() {}

	private static ClientNetworkHandler networkHandler() {
		return ((Minecraft) FabricLoader.getInstance().getGameInstance()).getNetworkHandler();
	}

	public static boolean isPlayReady(String channel) {
		ClientNetworkHandler handler = networkHandler();
		return handler != null && handler == handshakeHandler && serverChannels.contains(channel);
	}

	public static void send(String channel, byte[] data) {
		ClientNetworkHandler handler = networkHandler();
		if (handler != null) {
			handler.sendPacket(new PayloadPacket(channel, data));
		}
	}

	static void handle(String channel, byte[] data) {
		try {
			if (OslShim.HANDSHAKE_CHANNEL.equals(channel)) {
				// as OSL's client: answer with our channels, then take the server's
				send(OslShim.HANDSHAKE_CHANNEL, OslShim.writeHandshake(LISTENERS.keySet()));
				serverChannels = OslShim.readHandshake(data);
				handshakeHandler = networkHandler();
				return;
			}
			ClientPacketListener.Buffer listener = LISTENERS.get(channel);
			if (listener != null) {
				listener.handle(CONTEXT, new PacketBuffer(data));
			}
		} catch (Exception e) {
			OslShim.LOGGER.warn("error handling custom payload on channel '" + channel + "'", e);
		}
	}
}
