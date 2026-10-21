package net.hecco.nexuslib;

import net.hecco.nexuslib.lib.loader_agnostic.NLClientCommonCode;
import net.hecco.nexuslib.lib.paletteTemplateMatrixSpriteSource.NLSpriteSources;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

@EventBusSubscriber(modid = NexusLib.MOD_ID, value = Dist.CLIENT)
public class NexusLibClientNeoForge {
    @SubscribeEvent
    public static void onJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        NLClientCommonCode.onJoinServer(event.getPlayer().connection, Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onRegisterSpriteSources(RegisterSpriteSourceTypesEvent event) {
        event.register(NexusLib.id("palette_template_matrix"), NLSpriteSources.PALETTE_TEMPLATE_MATRIX);
    }
}