package net.hecco.nexuslib.lib.cape;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record SetCapePacket(String id) implements CustomPacketPayload {
    public static final Type<SetCapePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(NexusLib.MOD_ID, "set_cape"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SetCapePacket> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> buffer.writeUtf(packet.id(), 128),
            (buffer) -> new SetCapePacket(buffer.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetCapePacket packet, ServerPlayNetworking.Context ctx) {
        ServerPlayer player = ctx.player();
        ctx.server().execute(() -> {
            NLCapeManager.sync(player.getUUID(), packet.id());
            CapePayloadHandler.syncCape(player);
        });
    }
}