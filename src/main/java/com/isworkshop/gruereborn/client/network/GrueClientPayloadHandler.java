package com.isworkshop.gruereborn.client.network;

import com.isworkshop.gruereborn.client.hud.GrueOverlayRenderer;
import com.isworkshop.gruereborn.network.GrueOverlayPayload;

public final class GrueClientPayloadHandler {
    private GrueClientPayloadHandler() {
    }

    public static void handleOverlayPayload(GrueOverlayPayload payload) {
        if ("clear".equals(payload.settings())) {
            GrueOverlayRenderer.clear();
            return;
        }

        GrueOverlayRenderer.show(payload.message(), payload.settings());
    }
}
