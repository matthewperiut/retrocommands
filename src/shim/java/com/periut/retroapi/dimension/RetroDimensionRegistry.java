package com.periut.retroapi.dimension;

import java.util.List;

/** Stand-in: without RetroAPI nobody can register a dimension, so only vanilla's ids exist. */
public final class RetroDimensionRegistry {
	private RetroDimensionRegistry() {}

	public static final int OVERWORLD_ID = 0;
	public static final int NETHER_ID = -1;
	public static final int SKYLANDS_ID = 1;

	public static List<DimensionRegistration> getAll() {
		return List.of();
	}

	public static DimensionRegistration getBySerialId(int serialId) {
		return null;
	}
}
