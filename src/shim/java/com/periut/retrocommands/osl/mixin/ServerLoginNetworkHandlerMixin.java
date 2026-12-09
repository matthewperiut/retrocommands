package com.periut.retrocommands.osl.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.periut.retrocommands.osl.impl.OslShim;
import com.periut.retrocommands.osl.impl.ShimServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.handshake.HandshakePacket;
import net.minecraft.network.packet.login.LoginHelloPacket;
import net.minecraft.server.network.ServerLoginNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** As OSL: remember whether the client announced OSL, and if so send it our channels once it has logged in. */
@Mixin(ServerLoginNetworkHandler.class)
public class ServerLoginNetworkHandlerMixin {
	@Unique
	private boolean retrocommands$osl;

	@Inject(method = "onHandshake", at = @At("HEAD"))
	private void retrocommands$checkOsl(HandshakePacket packet, CallbackInfo ci) {
		if (OslShim.HANDSHAKE_KEY.equals(packet.name)) {
			this.retrocommands$osl = true;
		}
	}

	@Inject(method = "accept", at = @At("TAIL"))
	private void retrocommands$sendHandshake(LoginHelloPacket packet, CallbackInfo ci, @Local ServerPlayerEntity player) {
		if (this.retrocommands$osl && player != null) {
			ShimServer.sendHandshake(player);
		}
	}
}
