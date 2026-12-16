package com.accord.earth;

public class DashboardTest {
    private static void expect(String expected, float speed, long age) {
        String actual = Dashboard.speed(speed, age);
        if (!expected.equals(actual)) throw new AssertionError(actual + " vs " + expected);
    }

    public static void main(String[] args) {
        expect("36", 10, 0);
        expect("0", 0, 1);
        expect("1", .2f, 4_999_999_999L);
        expect("—", 10, 5_000_000_000L);
        expect("—", 10, -1);
        expect("—", -1, 0);
        expect("—", Float.NaN, 0);
        expect("—", Float.POSITIVE_INFINITY, 0);
        for (int[] size : new int[][]{{800,480},{1024,600},{1280,720},{1920,720},{1024,768}}) {
            int w = size[0], h = size[1];
            float r = Dashboard.radius(w, h, true);
            if (.68*w-r < .36*w || .68*w+r > w || r*2 > h || r <= 0 ||
                    r >= Dashboard.radius(w, h, false)) throw new AssertionError(w + "x" + h);
        }
        System.out.println("Passed 8 speed cases and 5 landscape sizes");
    }
}
