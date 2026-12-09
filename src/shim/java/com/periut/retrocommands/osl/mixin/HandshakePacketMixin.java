package com.periut.retrocommands.osl.mixin;

import com.periut.retrocommands.osl.impl.OslShim;
import net.minecraft.network.packet.handshake.HandshakePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** As OSL: the client's handshake carries OSL's marker instead of the username (the login packet still has it). */
@Mixin(HandshakePacket.class)
public class HandshakePacketMixin {
	@Shadow
	public String name;

	@Inject(method = "<init>(Ljava/lang/String;)V", at = @At("TAIL"))
	private void retrocommands$markOsl(String name, CallbackInfo ci) {
		this.name = OslShim.HANDSHAKE_KEY;
	}
}
