package com.accord.earth;

final class Dashboard {
    static String clock(int hour, int minute, boolean english) {
        int twelveHour = (hour + 11) % 12 + 1;
        String period = english ? (hour < 12 ? "AM" : "PM") : (hour < 12 ? "ص" : "م");
        return twelveHour + ":" + (minute < 10 ? "0" : "") + minute + " " + period;
    }

    static float globeLeft(int width, int height, int level, float line) {
        float radius = radius(width, height, level);
        float centerY = level < 2 ? height * .5f : radius;
        float delta = line - centerY;
        float centerX = width * (level < 2 ? .68f : .78f);
        if (Math.abs(delta) >= radius) return centerX;
        return centerX - (float) Math.sqrt(radius * radius - delta * delta);
    }

    static String speed(float metersPerSecond, long ageNanos) {
        if (ageNanos < 0 || ageNanos >= 5_000_000_000L ||
                metersPerSecond < 0 || Float.isNaN(metersPerSecond) || Float.isInfinite(metersPerSecond)) {
            return "—";
        }
        long kmh = Math.round(metersPerSecond * 3.6);
        return kmh < 3 ? "0" : Long.toString(kmh);
    }

    static boolean dim(int mode, int hour) {
        return mode == 2 || (mode == 0 && (hour >= 18 || hour < 6));
    }

    static float baseSize(int width, int height) {
        return Math.min((width * .36f) / 19f, height / 25f);
    }

    static float clockSize(int width, int height, int level) {
        return baseSize(width, height) * (1.9f + level * .5f);
    }

    static float radius(int width, int height, int level) {
        if (level == 0) return Math.min(width * .29f, height * .46f);
        if (level == 1) return Math.min(width * .31f, height * .485f);
        return Math.min(width * .42f, height * .79f);
    }
}
