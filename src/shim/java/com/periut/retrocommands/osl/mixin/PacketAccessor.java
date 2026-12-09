package com.periut.retrocommands.osl.mixin;

import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Packet.class)
public interface PacketAccessor {
	@Invoker("register")
	static void retrocommands$register(int id, boolean clientbound, boolean serverbound, Class<?> type) {
		throw new AssertionError();
	}
}
