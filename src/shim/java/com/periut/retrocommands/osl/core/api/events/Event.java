package com.periut.retrocommands.osl.core.api.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Stand-in for OSL's Event; only the consumer flavour is needed. */
public class Event<T> {
	private final List<T> listeners = new CopyOnWriteArrayList<>();
	private final T invoker;

	private Event(java.util.function.Function<List<T>, T> invokerFactory) {
		this.invoker = invokerFactory.apply(this.listeners);
	}

	public static <T> Event<Consumer<T>> consumer() {
		return new Event<>(listeners -> t -> listeners.forEach(l -> l.accept(t)));
	}

	public void register(T listener) {
		this.listeners.add(listener);
	}

	public T invoker() {
		return this.invoker;
	}
}
