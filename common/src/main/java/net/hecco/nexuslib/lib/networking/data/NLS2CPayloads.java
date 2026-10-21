package net.hecco.nexuslib.lib.networking.data;

import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.hecco.nexuslib.lib.networking.data.payloads.ClearCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SyncCapePacket;
import net.minecraft.resources.ResourceLocation;

public class NLS2CPayloads
{
    // Payloads
    public static final ResourceLocation CLEAR_CAPE = NexusLib.id("clear_cape");
    public static final ResourceLocation SYNC_CAPE = NexusLib.id("sync_cape");

    //////////////////////////////////////////////////////

    public static void clearCape(ClearCapePacket payload)
    {
        NLCapeManager.free(payload.player());
    }

    public static void syncCape(SyncCapePacket payload) { NLCapeManager.sync(payload.player(), payload.id()); }
}
