package com.periut.retroapi.commands.optionaldep.cryonicconfig;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Cryonic Config accessed purely by reflection, so there is no compile-time or published
 * dependency on it. If it is absent, or a version whose API no longer matches,
 * {@link #isAvailable()} reports false and {@link #reload} does nothing instead of throwing.
 */
public final class CryonicConfigCompat {
	/** {@code void UtilityCryonicConfig.init(String dir)}; null when absent or incompatible. */
	private static final MethodHandle INIT;

	static {
		MethodHandle init = null;
		try {
			Class<?> utility = Class.forName("com.periut.cryonicconfig.UtilityCryonicConfig", false,
				CryonicConfigCompat.class.getClassLoader());
			init = MethodHandles.publicLookup().findStatic(utility, "init",
				MethodType.methodType(void.class, String.class));
		} catch (Throwable ignored) {
			// Not installed, or an incompatible version - isAvailable() stays false.
		}
		INIT = init;
	}

	private CryonicConfigCompat() {
	}

	/** True only if Cryonic Config is present <em>and</em> the method we use resolved. */
	public static boolean isAvailable() {
		return INIT != null;
	}

	/** Re-reads the config files under {@code dir}. Returns false if the reload did not happen. */
	public static boolean reload(String dir) {
		if (!isAvailable()) {
			return false;
		}

		try {
			INIT.invoke(dir);
			return true;
		} catch (Throwable ignored) {
			return false;
		}
	}
}
