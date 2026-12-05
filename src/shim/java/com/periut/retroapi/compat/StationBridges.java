package com.periut.retroapi.compat;

/** Stand-in: hands out the StationAPI bridge. Only called when StationAPI is loaded. */
public final class StationBridges {
	private StationBridges() {}

	private static StationBridge instance;

	public static synchronized StationBridge get() {
		if (instance == null) {
			try {
				// By name, so nothing here links against StationAPI when it is absent.
				instance = (StationBridge) Class.forName("com.periut.retroapi.stationapi.StationBridgeImpl")
					.getDeclaredConstructor().newInstance();
			} catch (ReflectiveOperationException e) {
				throw new IllegalStateException("StationAPI bridge unavailable", e);
			}
		}
		return instance;
	}
}
