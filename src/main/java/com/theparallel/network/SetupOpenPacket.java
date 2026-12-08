package com.theparallel.network;

import com.theparallel.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Opens the one-time, non-identifying creature preference screen. */
public record SetupOpenPacket() {
    public static void encode(SetupOpenPacket packet, FriendlyByteBuf buffer) { }
    public static SetupOpenPacket decode(FriendlyByteBuf buffer) { return new SetupOpenPacket(); }
    public static void handle(SetupOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> ClientHooks::showPlayerSetup));
        context.get().setPacketHandled(true);
    }
}
