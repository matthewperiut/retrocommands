/**
 * A small stand-in for the parts of OSL (OrnitheMC Standard Libraries, Apache-2.0) that the
 * command system uses, so Retro Commands needs no nested OSL on either loader.
 *
 * <p>The build relocates every {@code net/ornithemc/osl/**} reference in the compiled mod (and
 * {@code io/netty/buffer/ByteBuf}, the return type of OSL's buffer writes) to the same path under
 * this package, so the RetroAPI code synced into src/main/java stays byte for byte RetroAPI's.
 *
 * <p>When real OSL networking is installed, every call is forwarded to it ({@code impl.OslBridge})
 * and this package's mixins are switched off, so there is only ever one OSL on the wire. Without
 * it, {@code impl} speaks OSL's protocol itself, byte for byte: packet 250, the {@code "\0OrnitheMC"}
 * handshake marker and the {@code osl:handshake} channel list. Either way a client and a server talk
 * to each other whether each side runs real OSL or this.
 */
package com.periut.retrocommands.osl;
