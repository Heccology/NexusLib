package net.hecco.nexuslib;


import net.hecco.nexuslib.lib.capeManager.NLCapeClientManager;
import net.hecco.nexuslib.lib.compat.NLCompatAPI;
import net.hecco.nexuslib.lib.loader_agnostic.NLCommonCode;
import net.hecco.nexuslib.lib.networking.data.NLC2SPayloads;
import net.hecco.nexuslib.lib.networking.data.NLS2CPayloads;
import net.hecco.nexuslib.lib.networking.data.payloads.ClearCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SetCapePacket;
import net.hecco.nexuslib.lib.networking.data.payloads.SyncCapePacket;
import net.hecco.nexuslib.platform.NLServices;
import net.hecco.nexuslib.platform.NeoForgeRegistryHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(NexusLib.MOD_ID)
public class NexusLibNeoForge {

    public NexusLibNeoForge() {
        IEventBus modEventBus = ModLoadingContext.get().getActiveContainer().getEventBus();

        NLServices.REGISTRY = new NeoForgeRegistryHelper(modEventBus);
//        HLServices.CLIENT = new NeoForgeClientHelper(modEventBus);

        if (modEventBus != null) {
            modEventBus.addListener(this::onCommonSetup);
            modEventBus.addListener(this::onClientSetup);
            modEventBus.addListener(this::registerPayloads);
        }
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    @SubscribeEvent
    public void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(NexusLib.MOD_ID).versioned("1");

        // C2S
        registrar.playToServer(SetCapePacket.TYPE, SetCapePacket.STREAM_CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> NLC2SPayloads.setCape((ServerPlayer)ctx.player(), payload)));
        // S2C
        registrar.playToClient(SyncCapePacket.TYPE, SyncCapePacket.STREAM_CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> NLS2CPayloads.syncCape(payload)));
        registrar.playToClient(ClearCapePacket.TYPE, ClearCapePacket.STREAM_CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> NLS2CPayloads.clearCape(payload)));
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) { NLCommonCode.commands(event.getDispatcher(), event.getBuildContext()); }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        NexusLib.init();
        NLCompatAPI.onCommonSetup();
    }

    private void onClientSetup(final FMLClientSetupEvent event) { NLCapeClientManager.initialize(); }
}