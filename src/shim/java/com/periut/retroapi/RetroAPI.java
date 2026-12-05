package com.periut.retroapi;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Stand-in: the command code only wants RetroAPI's logger. */
public final class RetroAPI {
	private RetroAPI() {}

	public static final Logger LOGGER = LogManager.getLogger("RetroCommands");
}
