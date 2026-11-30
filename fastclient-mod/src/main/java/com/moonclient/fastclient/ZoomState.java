package com.moonclient.fastclient;

/** Shared zoom flag: true while the zoom key is held. Read by the FOV mixin. */
public final class ZoomState {
    /** Field of view is multiplied by this while zooming. */
    public static final double ZOOM_FACTOR = 0.35;
    private static volatile boolean zooming = false;

    private ZoomState() {
    }

    public static void setZooming(boolean value) {
        zooming = value;
    }

    public static boolean isZooming() {
        return zooming;
    }
}
