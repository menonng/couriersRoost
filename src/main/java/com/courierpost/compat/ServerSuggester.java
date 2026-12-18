package com.courierpost.compat;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.server.MinecraftServer;

import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface ServerSuggester {
    CompletableFuture<Suggestions> suggest(MinecraftServer server, SuggestionsBuilder builder);
}
