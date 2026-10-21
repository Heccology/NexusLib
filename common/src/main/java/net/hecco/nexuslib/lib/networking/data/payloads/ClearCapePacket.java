package net.hecco.nexuslib.lib.networking.data.payloads;

import net.hecco.nexuslib.lib.networking.data.NLS2CPayloads;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record ClearCapePacket(UUID player) implements CustomPacketPayload
{
    public static final Type<ClearCapePacket> TYPE = new Type<>(NLS2CPayloads.CLEAR_CAPE);

    public static final StreamCodec<RegistryFriendlyByteBuf, ClearCapePacket> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, packet) -> {
                        buffer.writeUUID(packet.player());
                    },
                    (buffer) -> new ClearCapePacket(buffer.readUUID()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
