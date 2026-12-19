package com.accord.earth;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;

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
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements LocationListener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private Panels panels;
    private Updates updates;
    private LocationManager gps;
    private EarthView earth;
    private TextView badge, clock, date, speed, unit, motto, intro;
    private MediaCard media;
    private final Runnable hideIntro = () -> intro.setVisibility(View.GONE);
    private final BroadcastReceiver displayWake = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (active && Intent.ACTION_SCREEN_ON.equals(intent.getAction())) showIntro();
        }
    };
    private boolean english, active;
    private int globe, clockLevel, night;
    private View shade;
    private long fixTime;
    private float velocity = Float.NaN;
    private long minute = -1;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        panels = new Panels(this);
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
        earth.setOnClickListener(v -> panels.apps(english));
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        root.addView(panel);
        FrameLayout brandRow = new FrameLayout(this);
        panel.addView(brandRow,new LinearLayout.LayoutParams(-1,0,11));
        badge = new TextView(this);
        badge.setGravity(Gravity.CENTER);
        brandRow.addView(badge,new FrameLayout.LayoutParams(-2,-1,Gravity.CENTER));
        brandRow.setOnClickListener(v -> selectVehicle(false));
        badge.setTextColor(0xff92cdee);
        badge.setSingleLine(true);
        badge.setEllipsize(android.text.TextUtils.TruncateAt.END);
        badge.setOnClickListener(v -> selectVehicle(false));
        clock = row(panel, 22);
        date = row(panel, 25);
        speed = row(panel, 31);
        unit = row(panel, 11);
        unit.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        unit.setTextColor(0xff92cdee);
        motto = new TextView(this);
        motto.setText("الحياة أمل");
        motto.setTextColor(unit.getCurrentTextColor());
        motto.setTypeface(unit.getTypeface());
        motto.setTextDirection(View.TEXT_DIRECTION_RTL);
        motto.setSingleLine(true);
        motto.setIncludeFontPadding(false);
        root.addView(motto, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT));
        TextView owner = new TextView(this);
        owner.setText("صاحب المشروع  •  فهاد القحطاني");
        owner.setTextDirection(View.TEXT_DIRECTION_RTL);
        owner.setTextColor(0xffe2f3ff);
        owner.setSingleLine(true);
        owner.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable backing = new android.graphics.drawable.GradientDrawable();
        backing.setColor(0xd9091629);
        owner.setBackground(backing);
        LinearLayout lowerRight = new LinearLayout(this);
        lowerRight.setOrientation(LinearLayout.VERTICAL);
        lowerRight.setGravity(Gravity.RIGHT);
        FrameLayout.LayoutParams credit = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.RIGHT);
        root.addView(lowerRight, credit);
        media = new MediaCard(this);
        lowerRight.addView(media.view, new LinearLayout.LayoutParams(0, -2));
        lowerRight.addView(owner, new LinearLayout.LayoutParams(-2, -2));
        intro = new TextView(this);
        intro.setText("فهاد القحطاني");
        intro.setTextColor(0xffe2f3ff);
        intro.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        intro.setTextDirection(View.TEXT_DIRECTION_RTL);
        intro.setGravity(Gravity.CENTER);
        intro.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        intro.setVisibility(View.GONE);
        android.graphics.drawable.GradientDrawable introBacking = new android.graphics.drawable.GradientDrawable();
        introBacking.setColor(0xd9091629);
        intro.setBackground(introBacking);
        root.addView(intro, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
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
            int gap = Math.round(size * 0.8f);
            float font = size * 1.04f;
            android.text.TextPaint probe = new android.text.TextPaint(owner.getPaint());
            probe.setTextSize(font);
            float measured = probe.measureText(owner.getText().toString());
            owner.setTextSize(0, font * Math.min(1f, (r-l)*0.52f / measured));
            backing.setCornerRadius(size * 0.65f);
            owner.setPadding(gap, gap/3, gap, gap/3);
            if (credit.rightMargin != gap) {
                credit.setMargins(0, 0, gap, gap);
                lowerRight.setLayoutParams(credit);
            }
            badge.setTextSize(0, size * 1.18f);
            panels.decorate(badge, prefs.getString("make", ""), Math.round(size*1.5f));
            clock.setTextSize(0, Dashboard.clockSize(r-l, b-t, clockLevel));
            date.setTextSize(0, size);
            speed.setTextSize(0, size * 5.0f);
            unit.setTextSize(0, size);
            positionMotto(r-l, b-t);
            media.resize(r-l, size);
            intro.setTextSize(0, size * 1.4f);
            intro.setPadding(gap * 2, gap, gap * 2, gap);
            introBacking.setCornerRadius(size * .6f);
        });
        updates=new Updates(this,root,prefs);
        setContentView(root);
        refresh();
        if (!prefs.contains("make")) selectVehicle(true);
    }

    private void positionMotto(int width, int height) {
        if (width <= 0 || height <= 0) return;
        float size = Dashboard.baseSize(width, height);
        float gap = size * .55f;
        float unitRight = width * .18f + unit.getPaint().measureText(unit.getText().toString()) / 2f;
        int lineTop = Math.round(height * .89f);
        float earthEdge = Dashboard.globeLeft(width, height, globe, lineTop + size / 2f);
        float left = unitRight + gap;
        float right = Math.min(width * .50f, earthEdge) - gap;
        float available = right - left;
        if (available <= 0f) {
            motto.setVisibility(View.GONE);
            return;
        }
        motto.setVisibility(View.VISIBLE);
        motto.setTextSize(0, size);
        float textWidth = motto.getPaint().measureText(motto.getText().toString());
        if (textWidth > available) motto.setTextSize(0, size * available / textWidth);
        int x = Math.round((left + right - Math.min(textWidth, available)) / 2f);
        FrameLayout.LayoutParams layout = (FrameLayout.LayoutParams) motto.getLayoutParams();
        if (layout.leftMargin != x || layout.topMargin != lineTop) {
            layout.leftMargin = x;
            layout.topMargin = lineTop;
            motto.setLayoutParams(layout);
        }
    }

    private void showIntro() {
        handler.removeCallbacks(hideIntro);
        intro.setVisibility(View.VISIBLE);
        handler.postDelayed(hideIntro, 2000);
    }

    private TextView row(LinearLayout panel, int weight) {
        TextView v = new TextView(this);
        v.setGravity(Gravity.CENTER);
        v.setTextColor(Color.WHITE);
        v.setIncludeFontPadding(false);
        panel.addView(v, new LinearLayout.LayoutParams(-1, 0, weight));
        return v;
    }

    private void selectVehicle(boolean first) {
        panels.cars(english,first,prefs.getString("make",""),key -> saveVehicle(key,"",first),
            () -> { toggleLanguage(); selectVehicle(first); },
            () -> panels.custom(english,prefs.getString("custom",""),
                name -> saveVehicle("custom",name,first), () -> selectVehicle(first)));
    }

    private void toggleLanguage() {
        english = !english;
        prefs.edit().putBoolean("english",english).apply();
        refresh();
    }

    private void saveVehicle(String key, String custom, boolean first) {
        prefs.edit().putString("make", key).putString("custom", custom).apply();
        refresh();
        if (first && !permitted() && !prefs.getBoolean("asked", false)) requestGps();
    }

    private void settings() {
        panels.settings(english, (english?"Car · ":"السيارة · ")+badge.getText(), globe,clockLevel,night,
            (key,level) -> {
                prefs.edit().putInt(key,level).apply();
                if (key.equals("globe")) globe=level;
                if (key.equals("clock")) clockLevel=level;
                if (key.equals("night")) night=level;
                refresh();
            }, () -> selectVehicle(false), () -> {toggleLanguage(); settings();}, this::gpsSettings,
            this::homeSettings, () -> panels.apps(english), () -> updates.check(true),
            () -> media.openAccessSettings(english));
    }

    @Override protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        if (intent.hasCategory(Intent.CATEGORY_HOME) && prefs.contains("make")) panels.close();
        if (active && intent.hasCategory(Intent.CATEGORY_LAUNCHER)) showIntro();
    }

    private void homeSettings() {
        for (String action : new String[]{android.provider.Settings.ACTION_HOME_SETTINGS,
                android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                android.provider.Settings.ACTION_SETTINGS}) {
            try {
                startActivity(new android.content.Intent(action));
                return;
            } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                // Some head units expose only the general settings activity.
            }
        }
        Toast.makeText(this, english ? "Home settings unavailable" : "إعدادات الواجهة غير متاحة", Toast.LENGTH_LONG).show();
    }

    private void gpsSettings() {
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
    }

    @Override protected void onDestroy() {
        panels.close();
        updates.destroy();
        super.onDestroy();
    }

    private void refresh() {
        earth.setContentDescription(english ? "Apps" : "التطبيقات");
        badge.setText(Vehicle.label(prefs.getString("make", ""), prefs.getString("custom", ""), english));
        panels.decorate(badge,prefs.getString("make",""),Math.round(badge.getTextSize()*1.27f));
        badge.setContentDescription(badge.getText() + (english ? ", change car make" : "، تغيير ماركة السيارة"));
        earth.setLevel(globe);
        if (earth.getWidth() > 0) {
            clock.setTextSize(0, Dashboard.clockSize(earth.getWidth(), earth.getHeight(), clockLevel));
        }
        unit.setText(english ? "km/h  •  GPS" : "كم/س  •  GPS");
        positionMotto(earth.getWidth(), earth.getHeight());
        if (active) media.refresh(english);
        minute = -1;
        update();
    }

    private void update() {
        speed.setText(Dashboard.speed(velocity, SystemClock.elapsedRealtimeNanos() - fixTime));
        Date now = new Date();
        if (minute == now.getTime() / 60000) return;
        minute = now.getTime() / 60000;
        Locale locale = english ? Locale.US : new Locale("ar");
        Calendar local = Calendar.getInstance();
        local.setTime(now);
        int hour = local.get(Calendar.HOUR_OF_DAY);
        String time = Dashboard.clock(hour, local.get(Calendar.MINUTE), english);
        clock.setTextDirection(View.TEXT_DIRECTION_LTR);
        shade.setVisibility(Dashboard.dim(night, hour)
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
            media.refresh(english);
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
        updates.resume();
        active = true;
        IntentFilter screenOn = new IntentFilter(Intent.ACTION_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(displayWake, screenOn, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(displayWake, screenOn);
        showIntro();
        getWindow().getDecorView().setSystemUiVisibility(5894);
        minute = -1;
        tick.run();
        if (gps != null && permitted()) {
            try { gps.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500, 0, this); }
            catch (SecurityException | IllegalArgumentException ignored) { clearFix(); }
        }
    }

    @Override protected void onPause() {
        updates.pause();
        active = false;
        unregisterReceiver(displayWake);
        handler.removeCallbacks(hideIntro);
        hideIntro.run();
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
