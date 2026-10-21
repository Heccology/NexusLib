package net.hecco.nexuslib.lib.networking.data.payloads;

import net.hecco.nexuslib.lib.networking.data.NLS2CPayloads;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record SyncCapePacket(UUID player, String id) implements CustomPacketPayload {
    public static final Type<SyncCapePacket> TYPE = new Type<>(NLS2CPayloads.SYNC_CAPE);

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
}