package com.theparallel.director;

import com.theparallel.TheParallel;
import com.theparallel.entity.HauntEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * One small list of every living haunt per player, kept up to date as entities spawn and vanish,
 * instead of each haunt instance separately asking the world "is there a Stalker/Anguish near me"
 * every few ticks. A Virus checking for a nearby Stalker, or an Entity of Influence checking for a
 * nearby Anguish, used to each run their own {@code level().getEntitiesOfClass(...)} AABB query -
 * one world scan per haunt instance, per interval. With several haunts active on several players
 * that adds up; this turns each of those lookups into an O(1) map read instead.
 */
@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class HauntRegistry {
    private static final Map<UUID, List<HauntEntity>> BY_PLAYER = new HashMap<>();

    private HauntRegistry() {}

    public static void register(UUID player, HauntEntity entity) {
        if (player == null) return;
        BY_PLAYER.computeIfAbsent(player, k -> new ArrayList<>(4)).add(entity);
    }

    public static void unregister(UUID player, HauntEntity entity) {
        if (player == null) return;
        List<HauntEntity> list = BY_PLAYER.get(player);
        if (list == null) return;
        list.remove(entity);
        if (list.isEmpty()) BY_PLAYER.remove(player);
    }

    /** Every living haunt currently hunting this player, of any type. Usually 0-2 entries. */
    public static List<HauntEntity> all(UUID player) {
        List<HauntEntity> list = BY_PLAYER.get(player);
        if (list == null || list.isEmpty()) return List.of();
        List<HauntEntity> out = new ArrayList<>(list.size());
        for (HauntEntity h : list) {
            if (h.isAlive()) out.add(h);
        }
        return out;
    }

    /** Every living, currently-loaded haunt of the given type hunting this player. Usually 0 or 1 entries. */
    @SuppressWarnings("unchecked")
    public static <T extends HauntEntity> List<T> ofType(UUID player, Class<T> type) {
        List<HauntEntity> list = BY_PLAYER.get(player);
        if (list == null || list.isEmpty()) return List.of();
        List<T> out = null;
        for (HauntEntity h : list) {
            if (type.isInstance(h) && h.isAlive()) {
                if (out == null) out = new ArrayList<>(2);
                out.add((T) h);
            }
        }
        return out == null ? List.of() : out;
    }

    /** Server restarts or the registry otherwise drifting stale is harmless: entries are only ever read, never trusted blindly elsewhere. */
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        BY_PLAYER.remove(e.getEntity().getUUID());
    }
}
