package com.periut.retrocommands.osl.networking.api;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;
import com.periut.retrocommands.osl.impl.OslBridge;
import com.periut.retrocommands.osl.impl.OslShim;

public final class ChannelRegistry {
	private ChannelRegistry() {}

	public static NamespacedIdentifier register(NamespacedIdentifier channel, boolean clientbound, boolean serverbound) {
		if (OslShim.REAL_OSL) {
			OslBridge.register(channel, clientbound, serverbound);
		}
		return channel;
	}
}
