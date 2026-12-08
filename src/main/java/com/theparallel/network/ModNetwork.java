package com.theparallel.network;

import com.theparallel.TheParallel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL = "4";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TheParallel.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SanityPacket.class, SanityPacket::encode, SanityPacket::decode, SanityPacket::handle);
        CHANNEL.registerMessage(id++, FxPacket.class, FxPacket::encode, FxPacket::decode, FxPacket::handle);
        CHANNEL.registerMessage(id++, QteStartPacket.class, QteStartPacket::encode, QteStartPacket::decode, QteStartPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, QteUpdatePacket.class, QteUpdatePacket::encode, QteUpdatePacket::decode, QteUpdatePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, QteInputPacket.class, QteInputPacket::encode, QteInputPacket::decode, QteInputPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SetupOpenPacket.class, SetupOpenPacket::encode, SetupOpenPacket::decode,
                SetupOpenPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SetupChoicePacket.class, SetupChoicePacket::encode, SetupChoicePacket::decode,
                SetupChoicePacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, ProximityPacket.class, ProximityPacket::encode, ProximityPacket::decode,
                ProximityPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, NoisePingPacket.class, NoisePingPacket::encode, NoisePingPacket::decode,
                NoisePingPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendProximity(ServerPlayer p, float value) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ProximityPacket(value));
    }

    public static void sendSanity(ServerPlayer p, float value) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new SanityPacket(value));
    }

    public static void sendFx(ServerPlayer p, int type, int ticks) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new FxPacket(type, ticks));
    }

    public static void sendQteStart(ServerPlayer p, String type, String sequence, int durationTicks) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new QteStartPacket(type, sequence, durationTicks));
    }

    public static void sendQteUpdate(ServerPlayer p, QteUpdatePacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), packet);
    }

    public static void sendQteInput(char key) {
        CHANNEL.sendToServer(new QteInputPacket(key));
    }

    public static void sendSetupOpen(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SetupOpenPacket());
    }

    public static void sendSetupChoice(String style) {
        CHANNEL.sendToServer(new SetupChoicePacket(style));
    }

    public static void sendNoisePing() {
        CHANNEL.sendToServer(new NoisePingPacket());
    }
}
