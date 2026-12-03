package com.theparallel.network;

import com.theparallel.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record QteStartPacket(String type, String sequence, int durationTicks) {
    public static void encode(QteStartPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.type);
        buffer.writeUtf(packet.sequence);
        buffer.writeVarInt(packet.durationTicks);
    }

    public static QteStartPacket decode(FriendlyByteBuf buffer) {
        return new QteStartPacket(buffer.readUtf(32), buffer.readUtf(32), buffer.readVarInt());
    }

    public static void handle(QteStartPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHooks.startQte(packet.type, packet.sequence, packet.durationTicks)));
        context.get().setPacketHandled(true);
    }
}
