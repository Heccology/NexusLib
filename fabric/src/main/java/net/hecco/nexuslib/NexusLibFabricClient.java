package net.hecco.nexuslib;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.AtlasSourceTypeRegistry;
import net.hecco.nexuslib.lib.cape.ClearCapePacket;
import net.hecco.nexuslib.lib.cape.SetCapePacket;
import net.hecco.nexuslib.lib.cape.SyncCapePacket;
import net.hecco.nexuslib.lib.capeManager.NLCapeClientManager;
import net.hecco.nexuslib.lib.paletteTemplateMatrixSpriteSource.NLSpriteSources;

public class NexusLibFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NLCapeClientManager.initialize();

        ClientPlayNetworking.registerGlobalReceiver(SyncCapePacket.TYPE, SyncCapePacket::handle);
        ClientPlayNetworking.registerGlobalReceiver(ClearCapePacket.TYPE, ClearCapePacket::handle);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            if (client.player == null) return;
            ClientPlayNetworking.send(new SetCapePacket(NLCapeClientManager.capeID()));
        }));

        AtlasSourceTypeRegistry.register(
                NexusLib.id("palette_template_matrix"),
                NLSpriteSources.PALETTE_TEMPLATE_MATRIX
        );
    }
}
