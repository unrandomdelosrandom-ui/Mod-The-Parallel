package com.theparallel.network;

import com.theparallel.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record QteUpdatePacket(int progress, int total, int ticksLeft, boolean finished, boolean success) {
    public static void encode(QteUpdatePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.progress);
        buffer.writeVarInt(packet.total);
        buffer.writeVarInt(packet.ticksLeft);
        buffer.writeBoolean(packet.finished);
        buffer.writeBoolean(packet.success);
    }

    public static QteUpdatePacket decode(FriendlyByteBuf buffer) {
        return new QteUpdatePacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readBoolean(), buffer.readBoolean());
    }

    public static void handle(QteUpdatePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHooks.updateQte(packet.progress, packet.total,
                        packet.ticksLeft, packet.finished, packet.success)));
        context.get().setPacketHandled(true);
    }
}
