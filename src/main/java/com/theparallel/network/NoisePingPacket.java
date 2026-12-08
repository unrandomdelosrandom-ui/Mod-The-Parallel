package com.theparallel.network;

import com.theparallel.director.HauntRegistry;
import com.theparallel.entity.AnguishEntity;
import com.theparallel.entity.DespairCullerEntity;
import com.theparallel.entity.HauntEntity;
import com.theparallel.entity.StalkerEntity;
import com.theparallel.entity.TormentorEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Contains no audio data: it only tells the server that the local noise threshold was crossed.
 * Dispatch goes straight through the per-player haunt registry (a handful of entries at most)
 * instead of running a world AABB scan for every ping - this can fire fairly often while a
 * player is being noisy, so it's worth keeping cheap.
 */
public record NoisePingPacket() {
    private static final Map<UUID, Long> LAST_PING = new HashMap<>();

    public static void encode(NoisePingPacket packet, FriendlyByteBuf buffer) { }
    public static NoisePingPacket decode(FriendlyByteBuf buffer) { return new NoisePingPacket(); }

    public static void handle(NoisePingPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive()) return;
            long now = player.serverLevel().getGameTime();
            long last = LAST_PING.getOrDefault(player.getUUID(), Long.MIN_VALUE / 2);
            if (now - last < 20L) return;
            LAST_PING.put(player.getUUID(), now);

            UUID id = player.getUUID();
            notify(HauntRegistry.ofType(id, StalkerEntity.class), player);
            notify(HauntRegistry.ofType(id, TormentorEntity.class), player);
            notify(HauntRegistry.ofType(id, DespairCullerEntity.class), player);
            notify(HauntRegistry.ofType(id, AnguishEntity.class), player);
        });
        context.get().setPacketHandled(true);
    }

    private static void notify(List<? extends HauntEntity> haunts, ServerPlayer player) {
        for (HauntEntity entity : haunts) {
            // Hearing is only meaningful while the creature cannot currently see the player.
            if (!entity.hasLineOfSight(player)) entity.onNoiseHeard(player);
        }
    }
}
