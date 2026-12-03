package com.theparallel.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.theparallel.TheParallel;
import com.theparallel.dimension.ParallelDimension;
import com.theparallel.director.HorrorActions;
import com.theparallel.director.HorrorEvent;
import com.theparallel.director.SpawnHelper;
import com.theparallel.entity.HauntEntity;
import com.theparallel.registry.ModEntities;
import com.theparallel.sanity.SanityManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;
import java.util.Optional;

/**
 * /parallel sanity <0-100>
 * /parallel get
 * /parallel event <name>
 * /parallel summon <stalker|tormentor|virus>
 * /parallel enter | exit
 */
@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class ParallelCommand {
    private ParallelCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("parallel")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("sanity")
                        .then(Commands.argument("value", FloatArgumentType.floatArg(0.0F, 100.0F))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    float v = FloatArgumentType.getFloat(c, "value");
                                    SanityManager.set(p, v);
                                    c.getSource().sendSuccess(() -> Component.literal("Sanity = " + v), false);
                                    return 1;
                                })))
                .then(Commands.literal("get")
                        .executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            float v = SanityManager.get(p);
                            c.getSource().sendSuccess(() -> Component.literal(
                                    "Sanity = " + String.format("%.1f", v) + " (tier " + SanityManager.tier(v) + ")"), false);
                            return 1;
                        }))
                .then(Commands.literal("event")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(HorrorEvent.values()).map(HorrorEvent::id), b))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    HorrorEvent ev = HorrorEvent.byId(StringArgumentType.getString(c, "name"));
                                    if (ev == null) {
                                        c.getSource().sendFailure(Component.literal("Unknown event"));
                                        return 0;
                                    }
                                    boolean ok = ev.run(p);
                                    if (!ok) {
                                        c.getSource().sendFailure(Component.literal(
                                                "Event could not run here (no valid spot / blocks / light / cooldown)."));
                                    }
                                    return ok ? 1 : 0;
                                })))
                .then(Commands.literal("summon")
                        .then(Commands.argument("entity", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        new String[]{"stalker", "stalker_hunt", "quadrupedal_stalker", "tormentor", "virus", "entity_of_influence", "despair_culler", "anguish"}, b))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    return summon(c.getSource(), p, StringArgumentType.getString(c, "entity"));
                                })))
                .then(Commands.literal("enter")
                        .executes(c -> ParallelDimension.enter(c.getSource().getPlayerOrException()) ? 1 : 0)
                        .then(Commands.literal("threshold")
                                .executes(c -> ParallelDimension.enterThreshold(c.getSource().getPlayerOrException()) ? 1 : 0)))
                .then(Commands.literal("exit")
                        .executes(c -> ParallelDimension.exit(c.getSource().getPlayerOrException()) ? 1 : 0)));
    }

    private static int summon(CommandSourceStack src, ServerPlayer p, String name) {
        Optional<Vec3> spot = SpawnHelper.findSpot(p, 8.0D, 14.0D, false, true);
        if (spot.isEmpty()) {
            src.sendFailure(Component.literal("No valid spot nearby."));
            return 0;
        }
        Vec3 v = spot.get();
        switch (name) {
            case "stalker" -> spawnTyped(ModEntities.STALKER.get(), p, v, false);
            case "stalker_hunt" -> HorrorActions.stalkerHunt(p);
            case "tormentor" -> spawnTyped(ModEntities.TORMENTOR.get(), p, v, false);
            case "virus" -> spawnTyped(ModEntities.VIRUS.get(), p, v, false);
            case "quadrupedal_stalker" -> spawnTyped(ModEntities.QUAD_STALKER.get(), p, v, false);
            case "entity_of_influence" -> spawnTyped(ModEntities.INFLUENCE.get(), p, v, false);
            case "despair_culler" -> spawnTyped(ModEntities.CULLER.get(), p, v, false);
            case "anguish" -> spawnTyped(ModEntities.ANGUISH.get(), p, v, false);
            default -> {
                src.sendFailure(Component.literal("Unknown entity"));
                return 0;
            }
        }
        return 1;
    }

    private static <T extends HauntEntity> void spawnTyped(EntityType<T> type, ServerPlayer p, Vec3 v, boolean unused) {
        SpawnHelper.spawn(type, p, v);
    }
}
