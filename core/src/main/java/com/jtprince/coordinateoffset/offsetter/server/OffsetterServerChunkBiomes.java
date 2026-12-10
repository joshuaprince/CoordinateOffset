package com.jtprince.coordinateoffset.offsetter.server;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.util.Vector2i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChunkBiomes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChunkBiomes.ChunkBiomeData;
import com.jtprince.coordinateoffset.FixedOffset;
import com.jtprince.coordinateoffset.offsetter.PacketOffsetter;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.Map;

@NullMarked
public class OffsetterServerChunkBiomes extends PacketOffsetter<WrapperPlayServerChunkBiomes> {
    public OffsetterServerChunkBiomes() {
        super(WrapperPlayServerChunkBiomes.class, PacketType.Play.Server.CHUNK_BIOMES);
    }

    @Override
    public void offset(WrapperPlayServerChunkBiomes packet, FixedOffset offset, User user) {
        Map<Vector2i, ChunkBiomeData> originalChunks = packet.getChunks();
        Map<Vector2i, ChunkBiomeData> shiftedChunks = HashMap.newHashMap(originalChunks.size());

        originalChunks.forEach((position, biomes) ->
                shiftedChunks.put(applyChunk(position, offset), biomes));

        // The wrapper has no setter. Copy the new map into the existing outgoing wrapper.
        packet.copy(new WrapperPlayServerChunkBiomes(shiftedChunks));
    }
}
