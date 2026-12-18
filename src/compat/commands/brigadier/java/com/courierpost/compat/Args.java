package com.courierpost.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public final class Args {
    private Args() {
    }

    public static ArgumentType<String> word() {
        return StringArgumentType.word();
    }

    public static ArgumentType<String> greedy() {
        return StringArgumentType.greedyString();
    }

    public static String getString(CommandContext<CommandSourceStack> context, String name) {
        return StringArgumentType.getString(context, name);
    }

    public static SuggestionProvider<CommandSourceStack> literals(Collection<String> values) {
        return (context, builder) -> SharedSuggestionProvider.suggest(values, builder);
    }

    public static SuggestionProvider<CommandSourceStack> server(ServerSuggester suggester) {
        return (context, builder) -> suggester.suggest(context.getSource().getServer(), builder);
    }

    public static CompletableFuture<Suggestions> suggest(Iterable<String> values, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(values, builder);
    }
}
