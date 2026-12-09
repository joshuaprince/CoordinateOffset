package com.jtprince.coordinateoffset.offsetter.server;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSystemChatMessage;
import com.jtprince.coordinateoffset.FixedOffset;
import com.jtprince.coordinateoffset.offsetter.PacketOffsetter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import org.jspecify.annotations.NullMarked;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@NullMarked
public class OffsetterServerSystemChatMessage extends PacketOffsetter<WrapperPlayServerSystemChatMessage> {
    // BlockPos.toShortString() formats the coordinate argument this way.
    private static final Pattern BLOCK_POSITION = Pattern.compile("(-?\\d+), (-?\\d+), (-?\\d+)");

    public OffsetterServerSystemChatMessage() {
        super(WrapperPlayServerSystemChatMessage.class, PacketType.Play.Server.SYSTEM_CHAT_MESSAGE);
    }

    @Override
    public void offset(WrapperPlayServerSystemChatMessage packet, FixedOffset offset, User user) {
        // "<coordinate> is under spawn protection" message to non-operators in Vanilla, 26.1+
        if (packet.isOverlay() && packet.getMessage() instanceof TranslatableComponent message
                && message.key().equals("build.spawn_protection")) {
            packet.setMessage(message.arguments(Component.text(offsetPosition(message, offset))));
        }
    }

    private static String offsetPosition(TranslatableComponent message, FixedOffset offset) {
        // Keep the warning if the server changes the argument format, but omit the real coordinates.
        if (message.arguments().size() != 1
                || !(message.arguments().getFirst().value() instanceof TextComponent argument)
                || !argument.children().isEmpty()) {
            return "?";
        }
        Matcher matcher = BLOCK_POSITION.matcher(argument.content());
        if (!matcher.matches()) return "?";

        try {
            Vector3i position = new Vector3i(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)));
            Vector3i shifted = apply(position, offset);
            return shifted.x + ", " + shifted.y + ", " + shifted.z;
        } catch (NumberFormatException e) {
            return "?";
        }
    }
}
