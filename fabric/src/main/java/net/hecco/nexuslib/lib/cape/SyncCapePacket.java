package net.hecco.nexuslib.lib.cape;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SyncCapePacket(UUID player, String id) implements CustomPacketPayload {
    public static final Type<SyncCapePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(NexusLib.MOD_ID, "sync_cape"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncCapePacket> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, packet) -> {
                        buffer.writeUUID(packet.player());
                        buffer.writeUtf(packet.id(), 128);
                        },
                    (buffer) -> new SyncCapePacket(buffer.readUUID(), buffer.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncCapePacket packet, ClientPlayNetworking.Context ctx) {
        ctx.client().execute(() -> {
            NLCapeManager.sync(packet.player(), packet.id());
        });
    }
}