package com.periut.retrocommands.osl.core.api.util;

/** Stand-in for OSL's NamespacedIdentifier. {@link #toString()} is the wire form, {@code namespace:identifier}. */
public interface NamespacedIdentifier {
	String namespace();

	String identifier();
}
