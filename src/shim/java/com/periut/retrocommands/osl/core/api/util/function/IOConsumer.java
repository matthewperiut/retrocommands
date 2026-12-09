package com.periut.retrocommands.osl.core.api.util.function;

import java.io.IOException;

@FunctionalInterface
public interface IOConsumer<T> {
	void accept(T t) throws IOException;
}
