package net.hecco.nexuslib;

import net.hecco.nexuslib.lib.loader_agnostic.NLCommonCode;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = NexusLib.MOD_ID)
public class NexusLibEventsNeoForge {
    @SubscribeEvent
    public static void onJoinEvent(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) NLCommonCode.serverLogin(player);
    }

    @SubscribeEvent
    public static void onLeaveEvent(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) NLCommonCode.serverLogout(player);
    }
}
