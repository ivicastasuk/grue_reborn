package com.isworkshop.gruereborn.network;

import net.minecraft.network.FriendlyByteBuf;

public record GrueOverlayPayload(String message, String settings) {
    private static final int MAX_MESSAGE_LENGTH = 160;
    private static final int MAX_SETTINGS_LENGTH = 128;

    static void encode(GrueOverlayPayload payload, FriendlyByteBuf buffer) {
        buffer.writeUtf(payload.message(), MAX_MESSAGE_LENGTH);
        buffer.writeUtf(payload.settings(), MAX_SETTINGS_LENGTH);
    }

    static GrueOverlayPayload decode(FriendlyByteBuf buffer) {
        return new GrueOverlayPayload(buffer.readUtf(MAX_MESSAGE_LENGTH), buffer.readUtf(MAX_SETTINGS_LENGTH));
    }
}
