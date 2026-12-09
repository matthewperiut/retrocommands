package com.periut.retrocommands.osl.impl;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;
import com.periut.retrocommands.osl.core.api.util.function.IOConsumer;
import com.periut.retrocommands.osl.mixin.PacketAccessor;
import com.periut.retrocommands.osl.networking.api.PacketBuffer;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** OSL's wire constants and the bits both sides share. */
public final class OslShim {
	public static final Logger LOGGER = LogManager.getLogger("Retro Commands|OSL stand-in");

	/** Real OSL networking is installed: forward everything to it and keep this out of the way. */
	public static final boolean REAL_OSL = FabricLoader.getInstance().isModLoaded("osl-networking");

	// Copied from OSL's networking Constants / StringChannelIdentifierParser.
	static final int CUSTOM_PAYLOAD_PACKET_ID = 250;
	public static final String HANDSHAKE_KEY = "\0OrnitheMC";
	static final byte HANDSHAKE_PROTOCOL = 1;
	static final String HANDSHAKE_CHANNEL = "osl:handshake";
	static final int MAX_CHANNEL_LENGTH = 127 + 1 + 127;

	private OslShim() {}

	/**
	 * Whether a client's handshake name announces OSL. Not an exact match like OSL's own: other
	 * mods tack their own flags on (Glass Networking appends {@code ";glassnetworking;"}), so the
	 * name is read as a {@code ;}-separated list, the way Glass Networking reads it.
	 */
	public static boolean announcesOsl(String handshakeName) {
		return handshakeName != null && java.util.Arrays.asList(handshakeName.split(";")).contains(HANDSHAKE_KEY);
	}

	/** Called once from the mod's main entrypoint, before anything registers a channel. */
	public static void init() {
		if (REAL_OSL) {
			LOGGER.info("OSL networking is installed; Retro Commands uses it");
			OslBridge.init();
		} else {
			PacketAccessor.retrocommands$register(CUSTOM_PAYLOAD_PACKET_ID, true, true, PayloadPacket.class);
		}
	}

	/** Runs {@code writer} into a fresh buffer; null (and a warning) if it fails or is too big for one packet. */
	public static byte[] write(NamespacedIdentifier channel, IOConsumer<PacketBuffer> writer) {
		PacketBuffer buffer = new PacketBuffer();
		try {
			writer.accept(buffer);
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("error writing buffer to channel '" + channel + "'", e);
			return null;
		}
		byte[] data = buffer.toByteArray();
		if (data.length > Short.MAX_VALUE) {
			LOGGER.warn("payload on channel '" + channel + "' is " + data.length + " bytes, larger than the 32k a packet can carry");
			return null;
		}
		return data;
	}

	/** OSL's HandshakePayload: protocol byte, channel count, channel names. Always lists the handshake channel first, as OSL does. */
	static byte[] writeHandshake(Collection<String> listening) {
		Set<String> channels = new LinkedHashSet<>();
		channels.add(HANDSHAKE_CHANNEL);
		channels.addAll(listening);
		PacketBuffer buffer = new PacketBuffer();
		buffer.writeByte(HANDSHAKE_PROTOCOL);
		buffer.writeInt(channels.size());
		for (String channel : channels) {
			buffer.writeString(channel);
		}
		return buffer.toByteArray();
	}

	static Set<String> readHandshake(byte[] data) {
		PacketBuffer buffer = new PacketBuffer(data);
		buffer.readByte(); // protocol; OSL itself does not check it either
		int count = buffer.readInt();
		Set<String> channels = new LinkedHashSet<>();
		for (int i = 0; i < count; i++) {
			channels.add(buffer.readString());
		}
		return channels;
	}
}
