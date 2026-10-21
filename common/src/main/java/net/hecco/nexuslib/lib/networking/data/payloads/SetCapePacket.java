package net.hecco.nexuslib.lib.networking.data.payloads;

import net.hecco.nexuslib.lib.networking.data.NLC2SPayloads;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetCapePacket(String id) implements CustomPacketPayload {
    public static final Type<SetCapePacket> TYPE = new Type<>(NLC2SPayloads.SET_CAPE);

    public static final StreamCodec<RegistryFriendlyByteBuf, SetCapePacket> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> buffer.writeUtf(packet.id(), 128),
            (buffer) -> new SetCapePacket(buffer.readUtf()));

    @Override public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}