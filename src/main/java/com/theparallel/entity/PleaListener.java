package com.theparallel.entity;

import com.theparallel.TheParallel;
import com.theparallel.director.HauntRegistry;
import com.theparallel.director.VoiceLines;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Lets a player talk their way out, literally: while a Tormentor is in the middle of its slow
 * execution sequence, anything the player types in chat counts as pleading with it. There's a
 * small, flat chance per message that it actually lets go; otherwise it sometimes answers back
 * with a short, dismissive line, and most of the time just says nothing at all. The message
 * itself is never touched or hidden - this only listens, it doesn't censor chat.
 */
@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class PleaListener {
    /** Flat chance per chat message that the Tormentor actually lets the player go. */
    private static final float RELEASE_CHANCE = 0.05F;
    /** Of the messages that don't free the player, how often it bothers to answer back at all. */
    private static final float TAUNT_CHANCE = 0.30F;

    private PleaListener() {}

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null) return;

        List<TormentorEntity> tormentors = HauntRegistry.ofType(player.getUUID(), TormentorEntity.class);
        for (TormentorEntity tormentor : tormentors) {
            if (!tormentor.isExecuting()) continue;
            if (player.getRandom().nextFloat() < RELEASE_CHANCE) {
                tormentor.releaseFromExecution(player);
            } else if (player.getRandom().nextFloat() < TAUNT_CHANCE) {
                VoiceLines.say(player, "tormentor_plea_denied", null, 0.0F);
            }
            // Only one Tormentor can realistically be executing a given player at once.
            break;
        }
    }
}
