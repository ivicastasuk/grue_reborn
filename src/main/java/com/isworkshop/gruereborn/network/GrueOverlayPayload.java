package com.isworkshop.gruereborn.network;

import com.isworkshop.gruereborn.GrueReborn;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record GrueOverlayPayload(String message, String settings) implements CustomPacketPayload {
    public static final Type<GrueOverlayPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(GrueReborn.MOD_ID, "phase_overlay")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, GrueOverlayPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            GrueOverlayPayload::message,
            ByteBufCodecs.STRING_UTF8,
            GrueOverlayPayload::settings,
            GrueOverlayPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
