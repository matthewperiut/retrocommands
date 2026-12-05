/**
 * The API of the old standalone Retro Commands mod (up to 0.7.x), kept so mods written against it keep
 * working now that commands live in RetroAPI ({@code com.periut.retroapi.commands}). RetroAPI also
 * {@code provides} the {@code retrocommands} mod id, so {@code isModLoaded("retrocommands")} checks pass.
 *
 * <p>Deprecated: new code registers Brigadier commands through
 * {@link com.periut.retroapi.commands.api.CommandRegistrationCallback}.
 */
package com.periut.retrocommands;
