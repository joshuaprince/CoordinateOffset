package com.jtprince.coordinateoffset.offsetter.server;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDamageEvent;
import com.jtprince.coordinateoffset.FixedOffset;
import com.jtprince.coordinateoffset.offsetter.PacketOffsetter;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class OffsetterServerDamageEvent extends PacketOffsetter<WrapperPlayServerDamageEvent> {
    public OffsetterServerDamageEvent() {
        super(WrapperPlayServerDamageEvent.class, PacketType.Play.Server.DAMAGE_EVENT);
    }

    @Override
    public void offset(WrapperPlayServerDamageEvent packet, FixedOffset offset, User user) {
        Vector3d sourcePosition = packet.getSourcePosition();
        if (sourcePosition != null) {
            packet.setSourcePosition(apply(sourcePosition, offset));
        }
    }
}
