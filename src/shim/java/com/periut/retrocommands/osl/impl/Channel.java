package com.periut.retrocommands.osl.impl;

import com.periut.retrocommands.osl.core.api.util.NamespacedIdentifier;

public final class Channel implements NamespacedIdentifier {
	private final String namespace;
	private final String identifier;
	private final String string;

	public Channel(String namespace, String identifier) {
		this.namespace = namespace;
		this.identifier = identifier;
		this.string = namespace + ':' + identifier;
	}

	@Override
	public String namespace() {
		return this.namespace;
	}

	@Override
	public String identifier() {
		return this.identifier;
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof Channel c && c.string.equals(this.string);
	}

	@Override
	public int hashCode() {
		return this.string.hashCode();
	}

	@Override
	public String toString() {
		return this.string;
	}
}
