package com.accord.earth;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements LocationListener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private LocationManager gps;
    private EarthView earth;
    private TextView clock, date, speed, unit;
    private boolean english, active;
    private int globe, clockLevel, night;
    private View shade;
    private long fixTime;
    private float velocity = Float.NaN;
    private long minute = -1;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("dashboard", MODE_PRIVATE);
        english = prefs.getBoolean("english", false);
        globe = prefs.getInt("globe", 2);
        clockLevel = prefs.getInt("clock", 1);
        night = prefs.getInt("night", 0);
        gps = (LocationManager) getSystemService(LOCATION_SERVICE);
        FrameLayout root = new FrameLayout(this);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        earth = new EarthView(this);
        root.addView(earth);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        root.addView(panel);
        clock = row(panel, 22);
        date = row(panel, 25);
        speed = row(panel, 36);
        unit = row(panel, 17);
        unit.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        unit.setTextColor(0xff92cdee);
        shade = new View(this);
        shade.setBackgroundColor(0x63000000);
        shade.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(shade);
        clock.setOnClickListener(v -> settings());
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
            int width = (r-l)*36/100;
            if (panel.getLayoutParams().width != width) {
                panel.setLayoutParams(new FrameLayout.LayoutParams(width, -1));
            }
            float size = Dashboard.baseSize(r-l, b-t);
            clock.setTextSize(0, Dashboard.clockSize(r-l, b-t, clockLevel));
            date.setTextSize(0, size);
            speed.setTextSize(0, size * 5.5f);
            unit.setTextSize(0, size);
        });
        setContentView(root);
        refresh();
        if (state == null && !permitted() && !prefs.getBoolean("asked", false)) {
            requestGps();
        }
    }

    private TextView row(LinearLayout panel, int weight) {
        TextView v = new TextView(this);
        v.setGravity(Gravity.CENTER);
        v.setTextColor(Color.WHITE);
        v.setIncludeFontPadding(false);
        panel.addView(v, new LinearLayout.LayoutParams(-1, 0, weight));
        return v;
    }

    private void choose(String title, String[] choices, int current, String key) {
        new AlertDialog.Builder(this).setTitle(title)
            .setSingleChoiceItems(choices, current, (dialog, selected) -> {
                prefs.edit().putInt(key, selected).apply();
                if ("clock".equals(key)) clockLevel = selected;
                if ("globe".equals(key)) globe = selected;
                if ("night".equals(key)) night = selected;
                dialog.dismiss();
                refresh();
            }).setNegativeButton(english ? "Cancel" : "إلغاء", null).show();
    }

    private void settings() {
        String[] items = {
            english ? "العربية" : "English",
            english ? "Earth size" : "حجم الأرض",
            english ? "Clock size" : "حجم الساعة",
            english ? "Night mode" : "الوضع الليلي",
            english ? "GPS settings" : "إعدادات الموقع"
        };
        new AlertDialog.Builder(this).setTitle(english ? "Display" : "العرض")
            .setItems(items, (dialog, i) -> {
                if (i == 0) english = !english;
                if (i == 1) {
                    choose(items[i], english ? new String[]{"Full", "Large", "Zoomed"}
                        : new String[]{"كاملة", "كبيرة", "مكبّرة"}, globe, "globe");
                    return;
                }
                if (i == 2) {
                    choose(items[i], english ? new String[]{"Small", "Medium", "Large"}
                        : new String[]{"صغيرة", "متوسطة", "كبيرة"}, clockLevel, "clock");
                    return;
                }
                if (i == 3) {
                    choose(items[i], english ? new String[]{"Auto (18:00 – 06:00)", "Off", "On"}
                        : new String[]{"تلقائي من ٦ مساءً إلى ٦ صباحًا", "إيقاف", "تشغيل"}, night, "night");
                    return;
                }
                if (i == 4) {
                    if (!permitted() && shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                        requestGps();
                    } else {
                        android.content.Intent intent = permitted()
                            ? new android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                            : new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:" + getPackageName()));
                        try { startActivity(intent); }
                        catch (android.content.ActivityNotFoundException e) {
                            Toast.makeText(this, english ? "Settings unavailable" : "الإعدادات غير متاحة", Toast.LENGTH_SHORT).show();
                        }
                    }
                    return;
                }
                prefs.edit().putBoolean("english", english).apply();
                refresh();
            }).setNegativeButton(english ? "Close" : "إغلاق", null).show();
    }

    private void refresh() {
        earth.setLevel(globe);
        if (earth.getWidth() > 0) {
            clock.setTextSize(0, Dashboard.clockSize(earth.getWidth(), earth.getHeight(), clockLevel));
        }
        unit.setText(english ? "km/h  •  GPS" : "كم/س  •  GPS");
        minute = -1;
        update();
    }

    private void update() {
        speed.setText(Dashboard.speed(velocity, SystemClock.elapsedRealtimeNanos() - fixTime));
        Date now = new Date();
        if (minute == now.getTime() / 60000) return;
        minute = now.getTime() / 60000;
        Locale locale = english ? Locale.US : new Locale("ar");
        String time = new SimpleDateFormat("HH:mm", Locale.US).format(now);
        shade.setVisibility(Dashboard.dim(night, Integer.parseInt(time.substring(0, 2)))
            ? View.VISIBLE : View.GONE);
        clock.setText(time);
        clock.setContentDescription(time + (english ? ", display settings" : "، إعدادات العرض"));
        String dates = new SimpleDateFormat("EEEE\ndd MMMM yyyy", locale).format(now);
        if (Build.VERSION.SDK_INT >= 24) {
            android.icu.util.ULocale lunar = new android.icu.util.ULocale(
                (english ? "en_US" : "ar_SA") + "@calendar=islamic-umalqura");
            dates += "\n" + new android.icu.text.SimpleDateFormat("dd MMMM yyyy G", lunar).format(now);
        }
        date.setText(dates);
    }

    private final Runnable tick = new Runnable() {
        public void run() {
            update();
            handler.postDelayed(this, 1000);
        }
    };

    private boolean permitted() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestGps() {
        prefs.edit().putBoolean("asked", true).apply();
        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION}, 7);
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        getWindow().getDecorView().setSystemUiVisibility(5894);
        minute = -1;
        tick.run();
        if (gps != null && permitted()) {
            try { gps.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500, 0, this); }
            catch (SecurityException | IllegalArgumentException ignored) { clearFix(); }
        }
    }

    @Override protected void onPause() {
        active = false;
        handler.removeCallbacks(tick);
        if (gps != null) gps.removeUpdates(this);
        clearFix();
        super.onPause();
    }

    private void clearFix() {
        velocity = Float.NaN;
        speed.setText("—");
    }

    @Override public void onLocationChanged(Location fix) {
        if (!active) return;
        fixTime = fix.getElapsedRealtimeNanos();
        velocity = fix.hasSpeed() ? fix.getSpeed() : Float.NaN;
        update();
    }

    @Override public void onProviderDisabled(String name) { clearFix(); }
    @Override public void onProviderEnabled(String name) {}
    @Override public void onStatusChanged(String name, int status, Bundle extras) {}
}
