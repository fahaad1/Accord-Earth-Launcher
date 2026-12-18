package com.accord.earth;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.*;
import android.view.View;
import java.io.*;
import java.util.concurrent.*;

final class EarthView extends View {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF bounds = new RectF();
    private Future<?> job;
    private Bitmap image;
    private int level;
    private int generation;

    EarthView(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
    }

    void setLevel(int value) {
        level = value;
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (image != null) return;
        int token = ++generation;
        AssetManager assets = getResources().getAssets();
        int n = Math.min(2048, Math.max(960, getResources().getDisplayMetrics().heightPixels * 2));
        job = WORKER.submit(() -> {
            Bitmap result = render(assets, n);
            if (result != null) post(() -> {
                if (token == generation) {
                    result.setHasMipMap(true);
                    image = result;
                    invalidate();
                }
            });
        });
    }

    @Override protected void onDetachedFromWindow() {
        generation++;
        if (job != null) job.cancel(true);
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (image == null) return;
        float r = Dashboard.radius(getWidth(), getHeight(), level);
        float x = getWidth() * (level < 2 ? .68f : .78f);
        float y = level < 2 ? getHeight() * .5f : r;
        bounds.set(x-r, y-r, x+r, y+r);
        canvas.drawBitmap(image, null, bounds, paint);
    }

    private static Bitmap read(AssetManager assets, String name) {
        try (InputStream in = assets.open(name)) {
            return BitmapFactory.decodeStream(in);
        } catch (IOException missing) {
            return null;
        }
    }

    private static Bitmap render(AssetManager assets, int n) {
        Bitmap map = read(assets, "earth.png");
        if (map == null) map = fallback();
        Texture surface = new Texture(map);
        Bitmap lampMap = read(assets, "lights.png");
        Texture lights = lampMap == null ? null : new Texture(lampMap);
        Bitmap result = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        int[] row = new int[n];
        double sin = Math.sin(.42), cos = Math.cos(.42);
        for (int j = 0; j < n; j++) {
            if (Thread.currentThread().isInterrupted()) return null;
            double v = 1 - 2.0 * j / (n-1);
            for (int i = 0; i < n; i++) {
                double u = 2.0 * i / (n-1);
                u -= 1;
                double q = u*u + v*v;
                if (q > 1) {
                    row[i] = 0;
                    continue;
                }
                double z = Math.sqrt(1-q);
                double lat = Math.asin(Math.max(-1, Math.min(1, v*cos + z*sin)));
                double lon = Math.atan2(u, z*cos - v*sin) + .90;
                double x = (lon / (2*Math.PI) + 1.5) % 1;
                double y = .5 - lat / Math.PI;
                int color = sample(surface, x, y);
                int glow = lights == null ? 0 : Color.red(sample(lights, x, y));
                double light = lights == null ? .22 + .35*z : .065 + .15*z;
                double rim = 1 - z;
                rim = rim * rim * rim * 90;
                row[i] = Color.rgb(channel(Color.red(color)*light + glow*1.08 + rim*.18),
                    channel(Color.green(color)*light + glow*.83 + rim*.58),
                    channel(Color.blue(color)*light + glow*.39 + rim + 9*z));
            }
            result.setPixels(row, 0, n, 0, j, n, 1);
        }
        return result;
    }

    private static int channel(double value) { return Math.min(255, (int)value); }

    // Bulk read avoids crossing the bitmap API eight times per globe pixel.
    private static final class Texture {
        final int w, h;
        final int[] pixels;
        Texture(Bitmap bitmap) {
            w = bitmap.getWidth();
            h = bitmap.getHeight();
            pixels = new int[w*h];
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h);
            bitmap.recycle();
        }
    }

    private static int sample(Texture b, double u, double v) {
        int w = b.w, h = b.h;
        double x = u*w, y = Math.max(0, Math.min(h-1, v*h));
        int a = (int)x % w, d = (int)y, next = Math.min(d+1, h-1);
        float f = (float)(x-Math.floor(x)), g = (float)(y-d);
        int c0 = b.pixels[d*w+a], c1 = b.pixels[d*w+(a+1)%w];
        int c2 = b.pixels[next*w+a], c3 = b.pixels[next*w+(a+1)%w];
        int out = 0xff000000;
        for (int k=0; k<=16; k+=8) {
            int value = Math.round(((c0>>k&255)*(1-f)+(c1>>k&255)*f)*(1-g)
                + ((c2>>k&255)*(1-f)+(c3>>k&255)*f)*g);
            out |= value << k;
        }
        return out;
    }

    private static Bitmap fallback() {
        double[][] land={
            {-168,66,-140,70,-125,58,-124,48,-117,32,-105,23,-97,19,-82,25,-80,32,-66,45,-60,55,-82,63,-100,72,-140,72},
            {-82,12,-70,12,-60,5,-35,-7,-40,-23,-55,-38,-68,-55,-75,-40,-72,-18,-81,0},
            {-73,60,-48,59,-20,76,-35,83,-60,81},
            {-10,36,-10,55,5,59,20,70,35,70,45,55,60,60,75,73,110,75,145,72,179,65,160,52,140,45,130,32,120,20,105,10,100,20,80,8,70,23,55,25,45,35,30,40,20,38,10,44,0,43},
            {-17,36,10,37,32,31,43,12,50,10,40,-12,32,-30,18,-35,10,-20,0,5,-15,12},
            {112,-11,130,-12,145,-18,153,-28,145,-39,125,-35,114,-25},
            {47,-13,50,-17,46,-26,43,-20},{130,31,142,45,145,43,136,34},{95,5,105,-6,120,-8,135,-5,140,-9,115,-10,100,-5}};
        Bitmap map = Bitmap.createBitmap(720, 360, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(map);
        canvas.drawColor(0xff16416b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xff537b58);
        for (double[] poly : land) {
            Path path = new Path();
            for (int i=0; i<poly.length; i+=2) {
                float x = (float)((poly[i]+180)*2), y = (float)((90-poly[i+1])*2);
                if (i==0) path.moveTo(x,y);
                else path.lineTo(x,y);
            }
            path.close();
            canvas.drawPath(path,p);
        }
        return map;
    }
}
