package com.theparallel.network;

import com.theparallel.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SanityPacket(float value) {
    public static void encode(SanityPacket p, FriendlyByteBuf buf) {
        buf.writeFloat(p.value);
    }

    public static SanityPacket decode(FriendlyByteBuf buf) {
        return new SanityPacket(buf.readFloat());
    }

    public static void handle(SanityPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.setSanity(p.value)));
        ctx.get().setPacketHandled(true);
    }
}
