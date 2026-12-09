package com.periut.retrocommands.osl.impl;

import net.minecraft.network.NetworkHandler;
import net.minecraft.network.packet.Packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * OSL's custom payload packet (id 250), field for field: the channel as a vanilla packet string
 * (short length, UTF-16 chars), a short payload length, then the payload.
 */
public class PayloadPacket extends Packet {
	private String channel;
	private byte[] data;

	public PayloadPacket() {
	}

	PayloadPacket(String channel, byte[] data) {
		this.channel = channel;
		this.data = data;
	}

	@Override
	public void read(DataInputStream input) throws IOException {
		this.channel = readString(input, OslShim.MAX_CHANNEL_LENGTH);
		int size = input.readShort();
		this.data = new byte[0];
		if (size > 0 && size < Short.MAX_VALUE) {
			this.data = new byte[size];
			input.readFully(this.data);
		}
	}

	@Override
	public void write(DataOutputStream output) throws IOException {
		writeString(this.channel, output);
		output.writeShort(this.data.length);
		output.write(this.data);
	}

	@Override
	public void apply(NetworkHandler handler) {
		// Client and server halves live in their own classes so neither side loads the other's.
		if (handler.isServerSide()) {
			ShimServer.handle(handler, this.channel, this.data);
		} else {
			ShimClient.handle(this.channel, this.data);
		}
	}

	@Override
	public int size() {
		return 2 + this.channel.length() * 2 + 2 + this.data.length;
	}
}
