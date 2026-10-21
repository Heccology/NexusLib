package net.hecco.nexuslib.lib.loader_agnostic;

import net.hecco.nexuslib.lib.capeManager.NLCapeClientManager;
import net.hecco.nexuslib.lib.networking.data.payloads.SetCapePacket;
import net.hecco.nexuslib.platform.NLServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

/**
 * Common client code across loaders.
 */
public class NLClientCommonCode {
    public static void onJoinServer(ClientPacketListener handler, Minecraft client) {
        NLServices.NETWORK.sendToServer(new SetCapePacket(NLCapeClientManager.capeID()));
    }
}
