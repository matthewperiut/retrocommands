package com.periut.retroapi.commands.network;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import java.util.Collection;
import java.util.List;

/**
 * What the client parses an argument with when it does not know the real type.
 *
 * <p>It eats one whitespace-delimited token, whatever is in it. Brigadier's own {@code word()} stops
 * at {@code ':'}, so it would take {@code minecraft} out of {@code minecraft:diamond_block}, leave the
 * rest as trailing data, and make the client report a syntax error for a command the server accepts.
 * An unknown type may cost colour and completions, never correctness.
 */
public final class UnknownArgumentType implements ArgumentType<String> {

	public static final UnknownArgumentType INSTANCE = new UnknownArgumentType();

	private UnknownArgumentType() {
	}

	@Override
	public String parse(final StringReader reader) throws CommandSyntaxException {
		final int start = reader.getCursor();
		while (reader.canRead() && reader.peek() != ' ') {
			reader.skip();
		}
		return reader.getString().substring(start, reader.getCursor());
	}

	@Override
	public Collection<String> getExamples() {
		return List.of();
	}
}
