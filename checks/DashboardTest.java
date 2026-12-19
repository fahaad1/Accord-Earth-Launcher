package com.accord.earth;

public class DashboardTest {
    private static void expect(String expected, float speed, long age) {
        String actual = Dashboard.speed(speed, age);
        if (!expected.equals(actual)) throw new AssertionError(actual + " vs " + expected);
    }

    public static void main(String[] args) {
        for (Vehicle.Make m : Vehicle.Make.values()) {
            if (!Vehicle.label(m.name(), "", true).equals(m.en)
                    || !Vehicle.label(m.name(), "", false).equals(m.ar)
                    || m.en.isEmpty() || m.ar.isEmpty()) throw new AssertionError(m);
        }
        if (!Vehicle.label("TOYOTA", "", false).equals("تويوتا")
                || !Vehicle.label("HONDA", "", true).equals("Honda")
                || !Vehicle.label("custom", "  أكورد 2022 ", false).equals("أكورد 2022")
                || !Vehicle.label("", "", false).equals("Orbit Dash")
                || !Vehicle.label("unknown", "", true).equals("Orbit Dash"))
            throw new AssertionError("vehicle selection");
        System.out.println("Verified vehicle labels in both languages: " + Vehicle.Make.values().length);
        expect("36", 10, 0);
        expect("0", 0, 1);
        expect("0", .2f, 4_999_999_999L);
        expect("0", .69f, 0);
        expect("3", .70f, 0);
        expect("—", 10, 5_000_000_000L);
        expect("—", 10, -1);
        expect("—", -1, 0);
        expect("—", Float.NaN, 0);
        expect("—", Float.POSITIVE_INFINITY, 0);
        if (!Dashboard.clock(0, 5, false).equals("12:05 ص")
                || !Dashboard.clock(12, 0, false).equals("12:00 م")
                || !Dashboard.clock(21, 35, false).equals("9:35 م")
                || !Dashboard.clock(11, 59, true).equals("11:59 AM")
                || !Dashboard.clock(23, 9, true).equals("11:09 PM"))
            throw new AssertionError("12-hour clock");
        for (int hour = 0; hour < 24; hour++) {
            if (Dashboard.dim(0, hour) == (hour >= 6 && hour <= 17)
                    || Dashboard.dim(1, hour) || !Dashboard.dim(2, hour))
                throw new AssertionError("hour " + hour);
        }
        int[][] sizes = {{800,480},{1024,600},{1280,720},{1920,720},{1024,768},
            {1920,1080},{1280,480},{2560,720},{1600,900},{1280,800}};
        for (int[] size : sizes) {
            int w = size[0], h = size[1];
            float prev = 0, prevClock = 0;
            for (int level = 0; level < 3; level++) {
                float r = Dashboard.radius(w,h,level);
                float c = Dashboard.clockSize(w,h,level);
                float center = (level < 2 ? .68f : .78f)*w;
                float mottoLine = h * .89f + Dashboard.baseSize(w, h) / 2;
                if (Dashboard.globeLeft(w, h, level, mottoLine) <= w * .36f)
                    throw new AssertionError("speed label crosses globe");
                if (r <= prev || center-r < .36f*w-.01f ||
                        (level < 2 && (center+r > w || 2*r > h)) ||
                        c <= prevClock || c*3.5 > .36*w || c*1.4 > .22*h)
                    throw new AssertionError(w + "x" + h + " level " + level);
                prev = r;
                prevClock = c;
            }
        }
        System.out.println("Passed 10 speed cases, 72 night checks and 10 sizes at 3 levels");
    }
}
