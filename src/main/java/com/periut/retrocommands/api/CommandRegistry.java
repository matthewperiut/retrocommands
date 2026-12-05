package com.periut.retrocommands.api;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.periut.retroapi.commands.RegistrationEnvironment;
import com.periut.retroapi.commands.RetroCommandManager;
import com.periut.retroapi.commands.RetroCommandSource;
import com.periut.retroapi.commands.api.CommandRegistrationCallback;
import com.periut.retrocommands.util.SharedCommandSource;

import java.util.ArrayList;
import java.util.List;

/** Old Retro Commands entry point: each {@link Command} becomes {@code /name [args...]} in RetroAPI's tree. */
public class CommandRegistry {
    private static final List<Command> COMMANDS = new ArrayList<>();

    static {
        CommandRegistrationCallback.register((dispatcher, environment) -> {
            for (Command command : COMMANDS) register(dispatcher, environment, command);
        });
    }

    public static void add(Command command) {
        COMMANDS.add(command);
        // A dedicated server builds its tree during RetroAPI's init, which may be before the caller's.
        RetroCommandManager manager = RetroCommandManager.getInstance();
        if (manager != null) register(manager.getDispatcher(), manager.getEnvironment(), command);
    }

    private static void register(CommandDispatcher<RetroCommandSource> dispatcher, RegistrationEnvironment environment,
                                 Command command) {
        if (command.name() == null || (command.disableInSingleplayer() && environment.isIntegrated())) return;
        dispatcher.register(LiteralArgumentBuilder.<RetroCommandSource>literal(command.name())
            .requires(source -> !command.needsPermissions() || source.hasPermissionLevel(RetroCommandSource.LEVEL_MODERATOR))
            .executes(context -> run(command, context))
            .then(RequiredArgumentBuilder.<RetroCommandSource, String>argument("args", StringArgumentType.greedyString())
                .suggests((context, builder) -> {
                    // Old signature: (source, index of the word being typed, that word, the whole line).
                    String typed = builder.getRemaining();
                    int lastSpace = typed.lastIndexOf(' ');
                    String word = typed.substring(lastSpace + 1);
                    int index = typed.split(" ", -1).length;
                    var words = builder.createOffset(builder.getStart() + lastSpace + 1);
                    String[] options = command.suggestion(new SharedCommandSource(context.getSource()), index, word,
                        "/" + command.name() + " " + typed);
                    if (options != null) {
                        for (String option : options) {
                            // Old commands answered with the rest of the word, not the whole word.
                            if (option != null) words.suggest(word + option);
                        }
                    }
                    return words.buildFuture();
                })
                .executes(context -> run(command, context))));
    }

    /** {@code /help <name>}: an old command explains itself. False if the name is not one of ours to explain. */
    public static boolean manual(RetroCommandSource source, String name) {
        for (Command command : COMMANDS) {
            if (name.equals(command.name())
                && (!command.needsPermissions() || source.hasPermissionLevel(RetroCommandSource.LEVEL_MODERATOR))) {
                command.manual(new SharedCommandSource(source));
                return true;
            }
        }
        return false;
    }

    private static int run(Command command, CommandContext<RetroCommandSource> context) {
        SharedCommandSource source = new SharedCommandSource(context.getSource());
        try {
            // Old commands were handed the whole line split on spaces, name first.
            command.command(source, context.getInput().replaceFirst("^/", "").split(" "));
            return 1;
        } catch (Exception e) {
            source.sendFeedback("Error: " + e.getMessage());
            return 0;
        }
    }
}
