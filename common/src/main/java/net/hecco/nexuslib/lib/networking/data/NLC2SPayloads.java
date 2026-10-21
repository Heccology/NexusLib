package net.hecco.nexuslib.lib.networking.data;

import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.hecco.nexuslib.lib.networking.data.payloads.SetCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SyncCapePacket;
import net.hecco.nexuslib.platform.NLServices;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class NLC2SPayloads
{
    // Payloads
    public static final ResourceLocation SET_CAPE = NexusLib.id("set_cape");

    //////////////////////////////////////////////////////

    public static void setCape(ServerPlayer player, SetCapePacket payload) {
        String id = payload.id();

        NLCapeManager.sync(player.getUUID(), id);

        SyncCapePacket packet = new SyncCapePacket(player.getUUID(), NLCapeManager.toClientID(player.getUUID()));
        NLServices.NETWORK.sendToPlayer(player, packet);

        for (ServerPlayer other : player.serverLevel().players()) {
            if (other != player) NLServices.NETWORK.sendToPlayer(other, packet);
        }
    }
}
