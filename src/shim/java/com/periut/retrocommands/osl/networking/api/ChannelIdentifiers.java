package com.periut.retrocommands.osl.networking.api;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;
import com.periut.retrocommands.osl.impl.Channel;

public final class ChannelIdentifiers {
	private ChannelIdentifiers() {}

	public static NamespacedIdentifier from(String namespace, String identifier) {
		return new Channel(namespace, identifier);
	}
}
