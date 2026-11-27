package com.isworkshop.gruereborn.client.hud;

import com.isworkshop.gruereborn.compat.CompatActions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class GrueOverlayRenderer {
    private static final ResourceLocation OVERLAY_FONT = CompatActions.resourceId("minecraft", "uniform");
    private static volatile OverlayState active;

    private GrueOverlayRenderer() {
    }

    public static void clear() {
        active = null;
    }

    public static void show(String message, String encodedSettings) {
        if (message == null || message.isBlank()) {
            return;
        }

        OverlaySettings settings = OverlaySettings.parse(encodedSettings);
        active = new OverlayState(message, settings, System.nanoTime());
    }

    public static void render(GuiGraphics graphics) {
        OverlayState state = active;
        if (state == null) {
            return;
        }

        double elapsedTicks = (System.nanoTime() - state.startedAtNanos()) / 50_000_000.0D;
        OverlaySettings settings = state.settings();
        if (elapsedTicks >= settings.durationTicks()) {
            active = null;
            return;
        }

        double alpha = calculateAlpha(elapsedTicks, settings);
        if (alpha <= 0.001D) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        Component text = Component.literal(state.message())
                .withStyle(style -> style.withFont(OVERLAY_FONT));

        double severityFactor = switch (settings.severity()) {
            case 1 -> 0.16D;
            case 2 -> 0.38D;
            case 3 -> 0.82D;
            default -> 1.0D;
        };
        double shakeAmplitude = settings.shakeStrength() * severityFactor * alpha;
        double wave = elapsedTicks * 0.78D;
        double shakeX = Math.sin(wave * 2.17D) * shakeAmplitude;
        double shakeY = Math.cos(wave * 1.63D) * shakeAmplitude * 0.55D;

        float severityScale = switch (settings.severity()) {
            case 1 -> 0.92F;
            case 2 -> 1.0F;
            case 3 -> 1.05F;
            default -> 1.10F;
        };
        float scale = (float) settings.scale() * severityScale;

        int centerX = graphics.guiWidth() / 2 + (int) Math.round(shakeX);
        int centerY = graphics.guiHeight() / 2 + settings.verticalOffset() + (int) Math.round(shakeY);
        int textWidth = font.width(text);
        int scaledWidth = Math.max(1, Math.round(textWidth * scale));
        int scaledHeight = Math.max(1, Math.round(9.0F * scale));

        int alphaByte = Math.max(0, Math.min(255, (int) Math.round(alpha * 255.0D)));
        int textColor = (alphaByte << 24) | settings.rgb();

        int panelAlpha = Math.max(0, Math.min(255, (int) Math.round(settings.panelAlpha() * alpha)));
        if (panelAlpha > 0) {
            int panelColor = panelAlpha << 24;
            int horizontalPadding = 12;
            int verticalPadding = 7;
            graphics.fill(
                    centerX - scaledWidth / 2 - horizontalPadding,
                    centerY - scaledHeight / 2 - verticalPadding,
                    centerX + scaledWidth / 2 + horizontalPadding,
                    centerY + scaledHeight / 2 + verticalPadding,
                    panelColor
            );
        }

        graphics.pose().pushPose();
        graphics.pose().translate(centerX, centerY, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawCenteredString(font, text, 0, -4, textColor);
        graphics.pose().popPose();
    }

    private static double calculateAlpha(double elapsedTicks, OverlaySettings settings) {
        double fadeIn = settings.fadeInTicks() <= 0
                ? 1.0D
                : Math.min(1.0D, elapsedTicks / settings.fadeInTicks());

        double remaining = settings.durationTicks() - elapsedTicks;
        double fadeOut = settings.fadeOutTicks() <= 0
                ? 1.0D
                : Math.min(1.0D, remaining / settings.fadeOutTicks());

        double alpha = Math.min(fadeIn, fadeOut);
        return alpha * alpha * (3.0D - 2.0D * alpha);
    }

    private record OverlayState(String message, OverlaySettings settings, long startedAtNanos) {
    }

    private record OverlaySettings(
            int severity,
            int durationTicks,
            int fadeInTicks,
            int fadeOutTicks,
            double scale,
            double shakeStrength,
            int verticalOffset,
            int rgb,
            int panelAlpha
    ) {
        private static OverlaySettings parse(String encoded) {
            OverlaySettings fallback = new OverlaySettings(2, 60, 10, 16, 1.30D, 1.50D, -18, 0xE8E8E8, 52);
            if (encoded == null || encoded.isBlank()) {
                return fallback;
            }

            try {
                String[] values = encoded.split(",", -1);
                if (values.length != 9) {
                    return fallback;
                }

                int severity = clamp(Integer.parseInt(values[0]), 1, 4);
                int duration = clamp(Integer.parseInt(values[1]), 10, 240);
                int fadeIn = clamp(Integer.parseInt(values[2]), 0, duration - 1);
                int fadeOut = clamp(Integer.parseInt(values[3]), 0, duration - fadeIn);
                double scale = clamp(Double.parseDouble(values[4]), 0.50D, 3.0D);
                double shake = clamp(Double.parseDouble(values[5]), 0.0D, 8.0D);
                int offset = clamp(Integer.parseInt(values[6]), -240, 240);
                int rgb = Integer.parseInt(values[7], 16) & 0xFFFFFF;
                int panel = clamp(Integer.parseInt(values[8]), 0, 200);

                return new OverlaySettings(severity, duration, fadeIn, fadeOut, scale, shake, offset, rgb, panel);
            } catch (RuntimeException ignored) {
                return fallback;
            }
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        private static double clamp(double value, double min, double max) {
            if (!Double.isFinite(value)) {
                return min;
            }
            return Math.max(min, Math.min(max, value));
        }
    }
}
