package com.periut.retrocommands.osl.networking.api;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Stand-in for OSL's PacketBuffer, on plain streams instead of netty: the same encoding (big-endian
 * numbers, VarInts, VarInt-length-prefixed UTF-8 strings) for exactly the methods the command system
 * calls. The writes return {@code PacketBuffer} where OSL's return netty's {@code ByteBuf}; the build
 * relocates that type to this one, and every caller discards the result anyway.
 */
public final class PacketBuffer {
	private final ByteArrayOutputStream bytes;
	private final DataOutputStream out;
	private final DataInputStream in;

	/** A buffer to write into. */
	public PacketBuffer() {
		this.bytes = new ByteArrayOutputStream();
		this.out = new DataOutputStream(this.bytes);
		this.in = null;
	}

	/** A buffer reading {@code data}. */
	public PacketBuffer(byte[] data) {
		this.bytes = null;
		this.out = null;
		this.in = new DataInputStream(new ByteArrayInputStream(data == null ? new byte[0] : data));
	}

	public byte[] toByteArray() {
		return this.bytes.toByteArray();
	}

	public int readVarInt() {
		int value = 0;
		int count = 0;
		byte b;
		do {
			b = this.readByte();
			value |= (b & 0x7F) << count++ * 7;
			if (count > 5) {
				throw new RuntimeException("VarInt too big");
			}
		} while ((b & 0x80) == 0x80);
		return value;
	}

	public PacketBuffer writeVarInt(int value) {
		while ((value & -128) != 0) {
			this.writeByte(value & 0x7F | 0x80);
			value >>>= 7;
		}
		return this.writeByte(value);
	}

	public String readString() {
		return this.readString(Short.MAX_VALUE);
	}

	public String readString(int maxLength) {
		int length = this.readVarInt();
		if (length > maxLength * 4) {
			throw new RuntimeException("The received encoded string buffer length is longer than maximum allowed (" + length + " > " + maxLength * 4 + ")");
		}
		if (length < 0) {
			throw new RuntimeException("The received encoded string buffer length is less than zero! Weird string!");
		}
		byte[] data = new byte[length];
		try {
			this.in.readFully(data);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		String s = new String(data, StandardCharsets.UTF_8);
		if (s.length() > maxLength) {
			throw new RuntimeException("The received string length is longer than maximum allowed (" + length + " > " + maxLength + ")");
		}
		return s;
	}

	public PacketBuffer writeString(String s) {
		byte[] data = s.getBytes(StandardCharsets.UTF_8);
		if (data.length > Short.MAX_VALUE) {
			throw new RuntimeException("String too big (was " + data.length + " bytes encoded, max " + Short.MAX_VALUE + ")");
		}
		this.writeVarInt(data.length);
		return this.io(() -> this.out.write(data));
	}

	public boolean readBoolean() { return this.readByte() != 0; }
	public byte readByte() { try { return this.in.readByte(); } catch (IOException e) { throw new UncheckedIOException(e); } }
	public int readInt() { try { return this.in.readInt(); } catch (IOException e) { throw new UncheckedIOException(e); } }
	public long readLong() { try { return this.in.readLong(); } catch (IOException e) { throw new UncheckedIOException(e); } }
	public float readFloat() { return Float.intBitsToFloat(this.readInt()); }
	public double readDouble() { return Double.longBitsToDouble(this.readLong()); }

	public PacketBuffer writeBoolean(boolean value) { return this.writeByte(value ? 1 : 0); }
	public PacketBuffer writeByte(int value) { return this.io(() -> this.out.writeByte(value)); }
	public PacketBuffer writeInt(int value) { return this.io(() -> this.out.writeInt(value)); }
	public PacketBuffer writeLong(long value) { return this.io(() -> this.out.writeLong(value)); }
	// raw bits, as netty writes them (DataOutputStream.writeFloat would canonicalise NaNs)
	public PacketBuffer writeFloat(float value) { return this.writeInt(Float.floatToRawIntBits(value)); }
	public PacketBuffer writeDouble(double value) { return this.writeLong(Double.doubleToRawLongBits(value)); }

	private interface IORunnable {
		void run() throws IOException;
	}

	private PacketBuffer io(IORunnable write) {
		try {
			write.run();
		} catch (IOException e) {
			throw new UncheckedIOException(e); // ByteArrayOutputStream never throws
		}
		return this;
	}
}
