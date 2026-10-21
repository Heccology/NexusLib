package net.hecco.nexuslib;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.hecco.nexuslib.lib.compat.NLCompatAPI;
import net.hecco.nexuslib.lib.loader_agnostic.NLCommonCode;
import net.hecco.nexuslib.lib.networking.data.NLC2SPayloads;
import net.hecco.nexuslib.lib.networking.data.payloads.ClearCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SetCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SyncCapePacket;

public class NexusLibFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        NexusLib.init();

        networking();
        events();

        NLCompatAPI.onCommonSetup();
    }

    public static void networking() {
        // C2S
        PayloadTypeRegistry.playC2S().register(SetCapePacket.TYPE, SetCapePacket.STREAM_CODEC);
        // S2C
        PayloadTypeRegistry.playS2C().register(SyncCapePacket.TYPE, SyncCapePacket.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(ClearCapePacket.TYPE, ClearCapePacket.STREAM_CODEC);

        // Packets to Server
        ServerPlayNetworking.registerGlobalReceiver(SetCapePacket.TYPE, (packet, context) -> {
            NLC2SPayloads.setCape(context.player(), packet);
        });
    }

    public static void events() {

        ServerPlayConnectionEvents.JOIN.register((serverHandler, sender, server) -> NLCommonCode.serverLogin(serverHandler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((serverHandler, server) -> NLCommonCode.serverLogout(serverHandler.player));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> NLCommonCode.commands(dispatcher, registryAccess));
    }
}
