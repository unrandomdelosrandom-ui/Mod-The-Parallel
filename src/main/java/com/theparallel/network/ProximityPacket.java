package com.theparallel.network;

import com.theparallel.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** How close the nearest haunt hunting this player is, 0 (none/far) to 1 (right on top of you). */
public record ProximityPacket(float value) {
    public static void encode(ProximityPacket p, FriendlyByteBuf buf) {
        buf.writeFloat(p.value);
    }

    public static ProximityPacket decode(FriendlyByteBuf buf) {
        return new ProximityPacket(buf.readFloat());
    }

    public static void handle(ProximityPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.setProximity(p.value)));
        ctx.get().setPacketHandled(true);
    }
}
