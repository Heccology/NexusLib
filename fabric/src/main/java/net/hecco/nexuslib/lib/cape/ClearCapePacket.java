package net.hecco.nexuslib.lib.cape;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record ClearCapePacket(UUID player) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<ClearCapePacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NexusLib.MOD_ID, "clear_cape"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClearCapePacket> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, packet) -> {
                        buffer.writeUUID(packet.player());
                    },
                    (buffer) -> new ClearCapePacket(buffer.readUUID()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClearCapePacket packet, ClientPlayNetworking.Context ctx) {
        ctx.client().execute(() -> {
            NLCapeManager.free(packet.player());
        });
    }
}
