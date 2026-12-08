package com.theparallel.qte;

import com.theparallel.TheParallel;
import com.theparallel.block.BarricadeBlockEntity;
import com.theparallel.entity.HauntEntity;
import com.theparallel.network.ModNetwork;
import com.theparallel.network.QteUpdatePacket;
import com.theparallel.registry.ModBlocks;
import com.theparallel.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative quick-time events. The client only reports which key was pressed. */
@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class QteManager {
    private static final char[] KEYS = {'A', 'D', 'W', 'S'};
    private static final Map<UUID, Session> ACTIVE = new HashMap<>();

    private enum Type {
        DEFEND("defend"), ESCAPE("escape"), BARRICADE("barricade");
        final String id;
        Type(String id) { this.id = id; }
    }

    private static final class Session {
        final Type type;
        final String sequence;
        final HauntEntity entity;
        final float damage;
        final float sanityLoss;
        final BlockPos doorPos;
        final BlockState lowerDoor;
        final BlockState upperDoor;
        final InteractionHand hand;
        int progress;
        int ticksLeft;

        Session(Type type, String sequence, int ticksLeft, HauntEntity entity,
                float damage, float sanityLoss, BlockPos doorPos, BlockState lowerDoor,
                BlockState upperDoor, InteractionHand hand) {
            this.type = type;
            this.sequence = sequence;
            this.ticksLeft = ticksLeft;
            this.entity = entity;
            this.damage = damage;
            this.sanityLoss = sanityLoss;
            this.doorPos = doorPos;
            this.lowerDoor = lowerDoor;
            this.upperDoor = upperDoor;
            this.hand = hand;
        }
    }

    private QteManager() {}

    public static boolean isBusy(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    public static boolean startHomeDefense(HauntEntity entity, ServerPlayer player) {
        return start(Type.DEFEND, player, entity, 0.0F, 0.0F, null, null, null, null);
    }

    public static boolean startEscape(HauntEntity entity, ServerPlayer player, float damage, float sanityLoss) {
        return start(Type.ESCAPE, player, entity, damage, sanityLoss, null, null, null, null);
    }

    public static boolean startBarricade(ServerPlayer player, BlockPos pos, BlockState lower,
                                         BlockState upper, InteractionHand hand) {
        return start(Type.BARRICADE, player, null, 0.0F, 0.0F, pos, lower, upper, hand);
    }

    private static boolean start(Type type, ServerPlayer player, HauntEntity entity,
                                 float damage, float sanityLoss, BlockPos doorPos,
                                 BlockState lower, BlockState upper, InteractionHand hand) {
        if (ACTIVE.containsKey(player.getUUID())) return false;

        boolean cold = ColdBiomeHelper.isColdBiome(player.serverLevel(), player.blockPosition());
        int length = cold ? 3 : 5;
        int duration = cold ? 240 : 120;
        StringBuilder sequence = new StringBuilder(length);
        char previous = 0;
        for (int i = 0; i < length; i++) {
            char next;
            do {
                next = KEYS[player.getRandom().nextInt(KEYS.length)];
            } while (next == previous);
            sequence.append(next);
            previous = next;
        }

        Session session = new Session(type, sequence.toString(), duration, entity,
                damage, sanityLoss, doorPos, lower, upper, hand);
        ACTIVE.put(player.getUUID(), session);
        ModNetwork.sendQteStart(player, type.id, session.sequence, duration);
        return true;
    }

    /** Called only by the server packet handler. */
    public static void input(ServerPlayer player, char pressed) {
        if (player == null) return;
        Session session = ACTIVE.get(player.getUUID());
        if (session == null) return;

        char key = Character.toUpperCase(pressed);
        if (key != 'A' && key != 'D' && key != 'W' && key != 'S') return;

        if (session.sequence.charAt(session.progress) == key) {
            session.progress++;
            if (session.progress >= session.sequence.length()) {
                finish(player, session, true);
                return;
            }
        } else {
            boolean cold = ColdBiomeHelper.isColdBiome(player.serverLevel(), player.blockPosition());
            session.ticksLeft -= cold ? 4 : 12;
            if (session.ticksLeft <= 0) {
                finish(player, session, false);
                return;
            }
        }
        sendUpdate(player, session, false, false);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE.isEmpty()) return;
        MinecraftServer server = event.getServer();
        for (UUID id : ACTIVE.keySet().toArray(new UUID[0])) {
            Session session = ACTIVE.get(id);
            if (session == null) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) {
                ACTIVE.remove(id);
                continue;
            }
            session.ticksLeft--;
            if (session.ticksLeft <= 0) {
                finish(player, session, false);
            } else if (session.ticksLeft % 5 == 0) {
                sendUpdate(player, session, false, false);
            }
        }
    }

    private static void sendUpdate(ServerPlayer player, Session session, boolean finished, boolean success) {
        ModNetwork.sendQteUpdate(player, new QteUpdatePacket(
                session.progress, session.sequence.length(), session.ticksLeft, finished, success));
    }

    private static void finish(ServerPlayer player, Session session, boolean success) {
        if (ACTIVE.remove(player.getUUID()) != session) return;
        sendUpdate(player, session, true, success);

        switch (session.type) {
            case DEFEND -> {
                if (session.entity != null) session.entity.onHomeDefenseResult(success, player);
            }
            case ESCAPE -> {
                if (session.entity != null) {
                    session.entity.onEscapeResult(success, player, session.damage, session.sanityLoss);
                }
            }
            case BARRICADE -> finishBarricade(player, session, success);
        }
    }

    private static void finishBarricade(ServerPlayer player, Session session, boolean success) {
        if (!success) {
            player.sendSystemMessage(Component.translatable("message.theparallel.barricade_failed"));
            return;
        }
        if (session.doorPos == null || session.lowerDoor == null || session.upperDoor == null) return;
        ServerLevel level = player.serverLevel();
        BlockState current = level.getBlockState(session.doorPos);
        if (!(current.getBlock() instanceof DoorBlock)) {
            player.sendSystemMessage(Component.translatable("message.theparallel.barricade_lost_door"));
            return;
        }

        BlockState lower = session.lowerDoor;
        BlockState upper = session.upperDoor;
        if (lower.hasProperty(DoorBlock.OPEN)) lower = lower.setValue(DoorBlock.OPEN, false);
        if (upper.hasProperty(DoorBlock.OPEN)) upper = upper.setValue(DoorBlock.OPEN, false);
        level.setBlock(session.doorPos.above(), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(session.doorPos,
                ModBlocks.BARRICADE.get().defaultBlockState().setValue(
                        HorizontalDirectionalBlock.FACING, lower.getValue(DoorBlock.FACING)), 3);

        if (level.getBlockEntity(session.doorPos) instanceof BarricadeBlockEntity barricade) {
            barricade.setDoorStates(lower, upper);
        }
        ItemStack held = player.getItemInHand(session.hand);
        if (!player.isCreative() && held.is(ModItems.BARRICADE_PLANKS.get())) held.shrink(1);
        player.sendSystemMessage(Component.translatable("message.theparallel.barricade_success"));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }
}
