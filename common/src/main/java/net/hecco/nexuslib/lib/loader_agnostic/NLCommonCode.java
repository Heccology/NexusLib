package net.hecco.nexuslib.lib.loader_agnostic;

import com.mojang.brigadier.CommandDispatcher;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.hecco.nexuslib.lib.loader_agnostic.commandRegistry.NLCommandRegistry;
import net.hecco.nexuslib.lib.networking.data.payloads.ClearCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SyncCapePacket;
import net.hecco.nexuslib.platform.NLServices;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Code used between loaders
 */
public class NLCommonCode {
    public static void serverLogin(ServerPlayer player) {
        NLCapeManager.directIDSet(player.getUUID(), -1);

        for (ServerPlayer other : player.serverLevel().players()) {
            NLServices.NETWORK.sendToPlayer(player, new SyncCapePacket(other.getUUID(), NLCapeManager.toClientID(other.getUUID())));

            if (other != player) {
                NLServices.NETWORK.sendToPlayer(other, new SyncCapePacket(player.getUUID(), NLCapeManager.toClientID(player.getUUID())));
            }
        }
    }

    public static void serverLogout(ServerPlayer player) {
        NLCapeManager.free(player.getUUID());

        for (ServerPlayer other : player.serverLevel().players()) {
            NLServices.NETWORK.sendToPlayer(other, new ClearCapePacket(player.getUUID()));
        }
    }

    public static void commands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx) {
        for (Consumer<CommandDispatcher<CommandSourceStack>> consumer : NLCommandRegistry.getValues()) {
            consumer.accept(dispatcher);
        }
        for (BiConsumer<CommandDispatcher<CommandSourceStack>, CommandBuildContext> consumer : NLCommandRegistry.getValues2()) {
            consumer.accept(dispatcher, ctx);
        }
    }
}
