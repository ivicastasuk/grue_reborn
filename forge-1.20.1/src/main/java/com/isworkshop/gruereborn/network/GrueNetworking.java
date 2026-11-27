package com.isworkshop.gruereborn.network;

import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.client.network.GrueClientPayloadHandler;
import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.ThreatPhase;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class GrueNetworking {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            CompatActions.resourceId(GrueReborn.MOD_ID, "overlay"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );

    private GrueNetworking() {
    }

    public static void register() {
        CHANNEL.messageBuilder(GrueOverlayPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(GrueOverlayPayload::encode)
                .decoder(GrueOverlayPayload::decode)
                .consumerMainThread((payload, context) -> DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT, () -> () -> GrueClientPayloadHandler.handleOverlayPayload(payload)))
                .add();
    }

    public static void sendOverlayClear(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new GrueOverlayPayload("", "clear"));
    }

    public static void sendPhaseOverlay(ServerPlayer player, ThreatPhase phase) {
        sendOverlayMessage(player, phase, GrueConfig.randomOverlayMessage(phase));
    }

    public static void sendOverlayMessage(ServerPlayer player, ThreatPhase phase, String message) {
        if (message != null && !message.isBlank() && phase != ThreatPhase.DARK) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new GrueOverlayPayload(message, GrueOverlaySettings.encode(phase)));
        }
    }
}
