package com.accord.earth;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationManagerCompat;

final class MediaCard {
    private final Activity activity;
    private final MediaSessionManager sessions;
    private final ComponentName access;
    private final TextView title;
    private final TextView toggle;
    private final GradientDrawable background = new GradientDrawable();
    private final GradientDrawable button = new GradientDrawable();
    private MediaController controller;
    private boolean playing;

    final LinearLayout view;

    MediaCard(Activity activity) {
        this.activity = activity;
        sessions = activity.getSystemService(MediaSessionManager.class);
        access = new ComponentName(activity, MediaAccessService.class);
        view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setVisibility(View.GONE);
        view.setBackground(background);

        toggle = new TextView(activity);
        toggle.setGravity(Gravity.CENTER);
        toggle.setTextColor(Color.WHITE);
        toggle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        toggle.setBackground(button);
        toggle.setOnClickListener(v -> togglePlayback());
        view.addView(toggle, new LinearLayout.LayoutParams(-2, -2));

        title = new TextView(activity);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        title.setTextColor(0xffe2f3ff);
        view.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
    }

    void resize(int width, float size) {
        int gap = Math.round(size * .7f);
        int buttonSize = Math.max(Math.round(48 * activity.getResources().getDisplayMetrics().density),
            Math.round(size * 2.2f));
        LinearLayout.LayoutParams outer = (LinearLayout.LayoutParams) view.getLayoutParams();
        int cardWidth = Math.round(width * .36f);
        if (outer.width != cardWidth || outer.bottomMargin != gap) {
            outer.width = cardWidth;
            outer.bottomMargin = gap;
            view.setLayoutParams(outer);
        }
        view.setPadding(gap, gap / 2, gap, gap / 2);
        title.setPadding(gap, 0, 0, 0);
        title.setTextSize(0, size);
        toggle.setTextSize(0, size * 1.1f);
        LinearLayout.LayoutParams control = (LinearLayout.LayoutParams) toggle.getLayoutParams();
        if (control.width != buttonSize || control.height != buttonSize) {
            control.width = buttonSize;
            control.height = buttonSize;
            toggle.setLayoutParams(control);
        }
        background.setColor(0xed091629);
        background.setStroke(Math.max(1, Math.round(size * .055f)), 0xff496788);
        background.setCornerRadius(size * .6f);
        button.setColor(0xff1976c9);
        button.setCornerRadius(buttonSize / 2f);
    }

    void refresh(boolean english) {
        controller = null;
        if (sessions != null && NotificationManagerCompat.getEnabledListenerPackages(activity)
                .contains(activity.getPackageName())) {
            try {
                for (MediaController candidate : sessions.getActiveSessions(access)) {
                    PlaybackState state = candidate.getPlaybackState();
                    MediaMetadata metadata = candidate.getMetadata();
                    if (state == null || metadata == null) continue;
                    boolean isPlaying = state.getState() == PlaybackState.STATE_PLAYING;
                    if (!isPlaying && state.getState() != PlaybackState.STATE_PAUSED) continue;
                    long required = isPlaying ? PlaybackState.ACTION_PAUSE : PlaybackState.ACTION_PLAY;
                    if ((state.getActions() & (required | PlaybackState.ACTION_PLAY_PAUSE)) == 0) continue;
                    CharSequence name = metadata.getDescription().getTitle();
                    if (TextUtils.isEmpty(name)) continue;
                    if (controller != null && !isPlaying) continue;
                    controller = candidate;
                    playing = isPlaying;
                    if (!TextUtils.equals(title.getText(), name)) title.setText(name);
                    if (playing) break;
                }
            } catch (SecurityException ignored) {
                // Notification access can be revoked while the dashboard is visible.
                controller = null;
            }
        }

        if (controller == null) {
            view.setVisibility(View.GONE);
            return;
        }
        String icon = playing ? "❚❚" : "▶";
        if (!TextUtils.equals(toggle.getText(), icon)) toggle.setText(icon);
        toggle.setContentDescription(playing
            ? (english ? "Pause" : "إيقاف مؤقت") : (english ? "Play" : "تشغيل"));
        view.setVisibility(View.VISIBLE);
    }

    private void togglePlayback() {
        if (controller == null) return;
        try {
            PlaybackState state = controller.getPlaybackState();
            if (state == null) return;
            boolean nowPlaying = state.getState() == PlaybackState.STATE_PLAYING;
            if (!nowPlaying && state.getState() != PlaybackState.STATE_PAUSED) return;
            MediaController.TransportControls controls = controller.getTransportControls();
            long action = nowPlaying ? PlaybackState.ACTION_PAUSE : PlaybackState.ACTION_PLAY;
            if ((state.getActions() & action) != 0) {
                if (nowPlaying) controls.pause();
                else controls.play();
            } else if ((state.getActions() & PlaybackState.ACTION_PLAY_PAUSE) != 0) {
                controller.dispatchMediaButtonEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
                controller.dispatchMediaButtonEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            }
        } catch (SecurityException ignored) {
            view.setVisibility(View.GONE);
        }
    }

    void openAccessSettings(boolean english) {
        new AlertDialog.Builder(activity)
            .setTitle(english ? "Media card" : "بطاقة الصوت")
            .setMessage(english
                ? "Enable notification access for Orbit Dash in Android settings. Orbit Dash uses this access to show and control compatible media sessions."
                : "فعّل الوصول إلى الإشعارات لـ Orbit Dash من إعدادات أندرويد. يستخدم التطبيق هذه الصلاحية لعرض جلسات الصوت المتوافقة والتحكم فيها.")
            .setNegativeButton(english ? "Cancel" : "إلغاء", null)
            .setPositiveButton(english ? "Open settings" : "فتح الإعدادات", (dialog, which) -> {
                try {
                    activity.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                } catch (ActivityNotFoundException | SecurityException unavailable) {
                    Toast.makeText(activity, english ? "Notification access settings unavailable"
                        : "إعدادات الوصول إلى الإشعارات غير متاحة", Toast.LENGTH_SHORT).show();
                }
            })
            .show();
    }
}
