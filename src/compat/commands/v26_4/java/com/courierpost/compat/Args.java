package com.courierpost.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public final class Args {
    private Args() {
    }

    public static ArgumentType<String> word() {
        return StringArgument.word();
    }

    public static ArgumentType<String> greedy() {
        return StringArgument.greedyString();
    }

    public static String getString(CommandContext<CommandSourceStack> context, String name) {
        return StringArgument.getString(context, name);
    }

    public static SuggestionProvider<CommandSourceStack> literals(Collection<String> values) {
        return SuggestLiteralString.suggestLiteral(values.toArray(new String[0]));
    }

    public static SuggestionProvider<CommandSourceStack> server(ServerSuggester suggester) {
        return SuggestionProviders.serverOnly((server, context, builder) -> suggester.suggest(server, builder));
    }

    public static CompletableFuture<Suggestions> suggest(Iterable<String> values, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(values, builder);
    }
}
