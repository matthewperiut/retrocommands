package com.periut.retrocommands.util;

import com.periut.retroapi.commands.RetroCommands;
import com.periut.retroapi.commands.argument.ItemIds;

import java.util.HashSet;
import java.util.Set;

/** Old Retro Commands suggestion helpers. Like every old suggestion, they answer with the rest of the word. */
public class ParameterSuggestUtil {
    /** The namespace first ({@code "craft:"} for {@code "mine"}), then the path once a colon is typed. */
    public static String[] suggestItemIdentifier(String currentInput) {
        int colon = currentInput.indexOf(':');
        Set<String> outputs = new HashSet<>();
        for (String id : ItemIds.allIdentifiers()) {
            int sep = id.indexOf(':');
            if (sep < 0) continue;
            if (colon < 0) {
                if (id.startsWith(currentInput)) outputs.add(id.substring(currentInput.length(), sep + 1));
            } else if (sep == colon && id.startsWith(currentInput)) {
                outputs.add(id.substring(currentInput.length()));
            }
        }
        return outputs.toArray(new String[0]);
    }

    public static String[] suggestPlayerName(String currentInput) {
        return suggestPlayerName(currentInput, "");
    }

    public static String[] suggestPlayerName(String currentInput, String remove) {
        String[] names = RetroCommands.player_names;
        if (names == null) return new String[0];
        Set<String> outputs = new HashSet<>();
        for (String name : names) {
            if (!name.equals(remove) && name.startsWith(currentInput)) outputs.add(name.substring(currentInput.length()));
        }
        return outputs.toArray(new String[0]);
    }
}
