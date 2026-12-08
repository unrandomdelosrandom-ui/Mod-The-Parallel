package com.theparallel.network;

import com.theparallel.qte.QteManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** One key pressed by the client during an active QTE. */
public record QteInputPacket(char key) {
    public static void encode(QteInputPacket packet, FriendlyByteBuf buffer) {
        buffer.writeChar(packet.key);
    }

    public static QteInputPacket decode(FriendlyByteBuf buffer) {
        return new QteInputPacket(buffer.readChar());
    }

    public static void handle(QteInputPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null) QteManager.input(player, packet.key);
        });
        context.get().setPacketHandled(true);
    }
}
