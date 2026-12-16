package com.accord.earth;

final class Dashboard {
    static String speed(float metersPerSecond, long ageNanos) {
        if (ageNanos < 0 || ageNanos >= 5_000_000_000L ||
                metersPerSecond < 0 || Float.isNaN(metersPerSecond) || Float.isInfinite(metersPerSecond)) {
            return "—";
        }
        return Long.toString(Math.round(metersPerSecond * 3.6));
    }

    static float radius(int width, int height, boolean full) {
        return full ? Math.min(width * .29f, height * .46f)
                    : Math.min(width * .48f, height * .79f);
    }
}
