package net.hecco.nexuslib;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.AtlasSourceTypeRegistry;
import net.hecco.nexuslib.lib.capeManager.NLCapeClientManager;
import net.hecco.nexuslib.lib.loader_agnostic.NLClientCommonCode;
import net.hecco.nexuslib.lib.networking.data.NLS2CPayloads;
import net.hecco.nexuslib.lib.networking.data.payloads.ClearCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SyncCapePacket;
import net.hecco.nexuslib.lib.paletteTemplateMatrixSpriteSource.NLSpriteSources;

public class NexusLibFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // NLCapeman
        NLCapeClientManager.initialize();

        // Client receivers
        ClientPlayNetworking.registerGlobalReceiver(SyncCapePacket.TYPE, (payload, context) ->
                NLS2CPayloads.syncCape(payload));
        ClientPlayNetworking.registerGlobalReceiver(ClearCapePacket.TYPE, (payload, context) ->
                NLS2CPayloads.clearCape(payload));

        // Client events
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                NLClientCommonCode.onJoinServer(handler, client));

        // Atlases
        AtlasSourceTypeRegistry.register(
                NexusLib.id("palette_template_matrix"),
                NLSpriteSources.PALETTE_TEMPLATE_MATRIX
        );
    }
}
