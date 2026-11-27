package com.isworkshop.gruereborn.network;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.ThreatPhase;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public final class GrueNetworking {
    private static final String CLIENT_HANDLER_CLASS =
            "com.isworkshop.gruereborn.client.network.GrueClientPayloadHandler";

    private static volatile Method clientOverlayHandler;

    private GrueNetworking() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                GrueOverlayPayload.TYPE,
                GrueOverlayPayload.STREAM_CODEC,
                GrueNetworking::handleClientOverlayPayload
        );
    }

    private static void handleClientOverlayPayload(GrueOverlayPayload payload, IPayloadContext context) {
        try {
            Method handler = clientOverlayHandler;
            if (handler == null) {
                Class<?> handlerClass = Class.forName(CLIENT_HANDLER_CLASS);
                handler = handlerClass.getMethod("handleOverlayPayload", GrueOverlayPayload.class);
                clientOverlayHandler = handler;
            }
            handler.invoke(null, payload);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Grue Reborn client payload handler is unavailable on the client.", e);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException("Grue Reborn client payload handler could not be initialized.", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Grue Reborn client payload handler failed.", cause);
        }
    }

    public static void sendOverlayClear(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new GrueOverlayPayload("", "clear"));
    }

    public static void sendPhaseOverlay(ServerPlayer player, ThreatPhase phase) {
        String message = GrueConfig.randomOverlayMessage(phase);
        sendOverlayMessage(player, phase, message);
    }

    public static void sendOverlayMessage(ServerPlayer player, ThreatPhase phase, String message) {
        if (message != null && !message.isBlank() && phase != ThreatPhase.DARK) {
            PacketDistributor.sendToPlayer(player, new GrueOverlayPayload(message, GrueOverlaySettings.encode(phase)));
        }
    }
}
