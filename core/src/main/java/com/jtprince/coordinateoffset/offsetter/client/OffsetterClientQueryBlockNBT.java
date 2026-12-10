package com.jtprince.coordinateoffset.offsetter.client;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientQueryBlockNBT;
import com.jtprince.coordinateoffset.FixedOffset;
import com.jtprince.coordinateoffset.offsetter.PacketOffsetter;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class OffsetterClientQueryBlockNBT extends PacketOffsetter<WrapperPlayClientQueryBlockNBT> {
    public OffsetterClientQueryBlockNBT() {
        super(WrapperPlayClientQueryBlockNBT.class, PacketType.Play.Client.QUERY_BLOCK_NBT);
    }

    @Override
    public void offset(WrapperPlayClientQueryBlockNBT packet, FixedOffset offset, User user) {
        packet.setBlockPosition(unapply(packet.getBlockPosition(), offset));
    }
}
