package com.theparallel.network;

import com.theparallel.player.PlayerSetupData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The client sends only a gameplay preference, never an age, ID number or photograph. */
public record SetupChoicePacket(String stalkerStyle) {
    public static void encode(SetupChoicePacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.stalkerStyle, 16);
    }
    public static SetupChoicePacket decode(FriendlyByteBuf buffer) {
        return new SetupChoicePacket(buffer.readUtf(16));
    }
    public static void handle(SetupChoicePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null) PlayerSetupData.complete(player, packet.stalkerStyle);
        });
        context.get().setPacketHandled(true);
    }
}
