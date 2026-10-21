package net.hecco.nexuslib.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public interface NLNetworkingHelper {
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
    void sendToServer(CustomPacketPayload payload);
    default void sendToPlayer(ServerPlayer player, Packet<?> packet) { player.connection.send(packet); }

    default void sendToAllInChunk(ServerLevel level, BlockPos pos, CustomPacketPayload payload) {
        for (ServerPlayer player : getAllTrackingChunk(level, pos,false)) {
            sendToPlayer(player, payload);
        }
    }

    default void sendToEveryone(ServerLevel level, CustomPacketPayload payload) {
        for (ServerPlayer player : level.players()) {
            sendToPlayer(player, payload);
        }
    }

    default List<ServerPlayer> getAllTrackingChunk(ServerLevel level, BlockPos pos, boolean bounds) {
        return level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), bounds);
    }

    default void sendToPlayersTrackingChunk(ServerLevel level, BlockPos pos, CustomPacketPayload payload) {
        for (ServerPlayer targeter : level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false)) {
            sendToPlayer(targeter, payload);
        }
    }
}
