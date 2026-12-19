package com.accord.earth;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;

final class Panels {
    private final Activity a;
    private final Map<String,Bitmap> marks = new HashMap<>();
    private final float scale;
    private final int width, height;
    private static final int TEXT=0xfff3f7ff, BLUE=0xff82deff, MUTED=0xffafc5dc;
    private boolean en;
    private Dialog dialog;
    private LinearLayout root, body;

    Panels(Activity activity) {
        a=activity;
        android.util.DisplayMetrics m=a.getResources().getDisplayMetrics();
        width=m.widthPixels;
        height=m.heightPixels;
        scale=Math.max(.72f, Math.min(1.8f, Math.min(width/1000f,height/660f)));
        try (ZipInputStream z=new ZipInputStream(a.getAssets().open("marks.zip"))) {
            ZipEntry entry;
            while ((entry=z.getNextEntry())!=null) {
                String n=entry.getName();
                if (n.endsWith(".png")) marks.put(n.substring(0,n.length()-4), BitmapFactory.decodeStream(z));
                z.closeEntry();
            }
        } catch (IOException ignored) { /* Vehicle names remain available offline. */ }
    }

    void decorate(TextView view,String key,int size) {
        Bitmap b=marks.get(key);
        Drawable icon=null;
        if (b!=null) {
            icon=new BitmapDrawable(a.getResources(),b);
            float factor=Math.min(size*1.7f/b.getWidth(),(float)size/b.getHeight());
            icon.setBounds(0,0,Math.round(b.getWidth()*factor),Math.round(b.getHeight()*factor));
        }
        view.setCompoundDrawablePadding(px(10));
        view.setCompoundDrawablesRelative(icon,null,null,null);
    }

    private int px(int units) { return Math.round(units*scale); }
    private String t(String ar,String english) { return en?english:ar; }
    private GradientDrawable surface(int color,int edge,int radius) {
        GradientDrawable g=new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(px(radius));
        g.setStroke(Math.max(1,px(1)),edge);
        return g;
    }
    private LinearLayout row(LinearLayout parent) {
        LinearLayout v=new LinearLayout(a);
        v.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(v,-1,-2);
        return v;
    }
    private TextView text(String label,int size,int color) {
        TextView v=new TextView(a);
        v.setText(label);
        v.setTextSize(0,px(size));
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        v.setSingleLine();
        v.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return v;
    }
    private void cell(LinearLayout row,View v,float weight,int h) {
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,px(h),weight);
        lp.setMargins(px(5),px(5),px(5),px(5));
        row.addView(v,lp);
    }
    private void paint(TextView v,boolean active) {
        v.setTextColor(active?BLUE:TEXT);
        v.setSelected(active);
        v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x445fcfff),
            surface(active?0xff103c55:0xff14263b,active?0xff63d3fc:0xff253f59,13),null));
    }
    private TextView button(LinearLayout row,String label,float weight,int h,Runnable action) {
        TextView v=text(label,18,TEXT);
        paint(v,false);
        v.setFocusable(true);
        v.setOnClickListener(x->action.run());
        cell(row,v,weight,h);
        return v;
    }
    private void start(boolean english,String title,Runnable cancel) {
        en=english;
        dialog=new Dialog(a,android.R.style.Theme_Material_Dialog_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setOnCancelListener(d->cancel.run());
        root=new LinearLayout(a);
        root.setLayoutDirection(en?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(surface(0xff091625,0xff29465f,25));
        root.setPadding(px(20),px(13),px(20),px(15));
        LinearLayout header=row(root);
        TextView heading=text(title,26,TEXT);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        cell(header,heading,2,53);
        TextView brand=text("ORBIT  DASH",14,BLUE);
        brand.setLetterSpacing(.16f);
        brand.setGravity(Gravity.CENTER_VERTICAL|Gravity.END);
        cell(header,brand,1,53);
        ScrollView scroll=new ScrollView(a);
        scroll.setVerticalScrollBarEnabled(true);
        body=new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body,-1,-2);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        dialog.setContentView(root);
    }
    private void show(int h) {
        Window w=dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setDimAmount(.57f);
        w.setLayout(Math.min(width-px(24),px(854)),Math.min(height-px(44),px(h)));
        dialog.show();
    }
    void close() { if(dialog!=null) dialog.dismiss(); }

    interface Pick { void select(String key); }
    void cars(boolean english,boolean first,String current,Pick pick,Runnable changeLang,Runnable custom) {
        start(english,t("اختر ماركة سيارتك","Choose your car"),()->{if(first)pick.select("");});
        LinearLayout line=null;
        int index=0;
        for (Vehicle.Make m:Vehicle.Make.values()) {
            if(index++%3==0) line=row(body);
            TextView v=button(line,m.title(en),1,72,()->{close();pick.select(m.name());});
            v.setPadding(px(16),0,px(12),0);
            decorate(v,m.name(),px(34));
            if (!marks.containsKey(m.name()) && !en) v.setText(m.ar+"   ·   "+m.en);
            paint(v,m.name().equals(current));
        }
        LinearLayout footer=row(root);
        button(footer,t("اسم مخصص","Custom name"),1,53,()->{close();custom.run();});
        if (first) button(footer,t("English","العربية"),1,53,()->{close();changeLang.run();});
        else button(footer,t("إخفاء الماركة","Hide make"),1,53,()->{close();pick.select("");});
        paint(button(footer,first?t("تخطّي","Skip"):t("إغلاق","Close"),1,53,
            ()->{close();if(first)pick.select("");}),true);
        show(576);
    }

    void custom(boolean english,String old,Pick save,Runnable back) {
        start(english,t("اسم السيارة","Car name"),back);
        EditText field=new EditText(a);
        field.setSingleLine();
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(24)});
        field.setTextColor(TEXT);
        field.setHintTextColor(MUTED);
        field.setHint(t("مثلاً هوندا أكورد 2022","e.g. Honda Accord 2022"));
        field.setText(old);
        field.setSelection(field.length());
        field.setTextSize(0,px(21));
        cell(row(body),field,1,60);
        LinearLayout footer=row(root);
        button(footer,t("رجوع","Back"),1,52,()->{close();back.run();});
        paint(button(footer,t("حفظ","Save"),1,52,()->{
            String name=field.getText().toString().trim();
            if(name.isEmpty()){field.setError(t("اكتب اسم السيارة","Enter a name"));return;}
            close(); save.select(name);
        }),true);
        show(246);
    }

    interface Update { void set(String key,int value); }
    private void options(String title,String key,String[] labels,int current,Update update) {
        LinearLayout line=row(body);
        TextView label=text(title,18,MUTED);
        label.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        cell(line,label,1.2f,58);
        TextView[] group=new TextView[3];
        for(int i=0;i<3;i++){
            final int choice=i;
            group[i]=button(line,labels[i],1,58,()->{
                for(int j=0;j<3;j++) paint(group[j],j==choice);
                update.set(key,choice);
            });
            paint(group[i],i==current);
        }
    }
    void apps(boolean english) {
        start(english,english?"Apps":"التطبيقات",()->{});
        android.content.Intent query=new android.content.Intent(android.content.Intent.ACTION_MAIN)
            .addCategory(android.content.Intent.CATEGORY_LAUNCHER);
        android.content.pm.PackageManager pm=a.getPackageManager();
        List<android.content.pm.ResolveInfo> entries=new ArrayList<>(pm.queryIntentActivities(query,0));
        Collections.sort(entries,new android.content.pm.ResolveInfo.DisplayNameComparator(pm));
        int count=0;
        LinearLayout line=null;
        for(android.content.pm.ResolveInfo item:entries) {
            android.content.pm.ActivityInfo info=item.activityInfo;
            if(!info.exported || info.packageName.equals(a.getPackageName())) continue;
            if(count++%3==0) line=row(body);
            button(line,item.loadLabel(pm).toString(),1,64,()->{
                try {
                    a.startActivity(android.content.Intent.makeMainActivity(
                        new android.content.ComponentName(info.packageName,info.name)));
                    close();
                } catch(android.content.ActivityNotFoundException | SecurityException unavailable) {
                    Toast.makeText(a,t("تعذّر فتح التطبيق","App unavailable"),Toast.LENGTH_SHORT).show();
                }
            });
        }
        if(count==0) body.addView(text(t("لا توجد تطبيقات متاحة","No apps available"),18,MUTED));
        paint(button(row(root),t("إغلاق","Close"),1,52,this::close),true);
        show(570);
    }

    void settings(boolean english,String name,int globe,int clock,int night,Update update,
                  Runnable car,Runnable language,Runnable gps,Runnable home,Runnable apps,Runnable check,Runnable media) {
        start(english,t("إعدادات العرض","Display settings"),()->{});
        LinearLayout top=row(body);
        button(top,name,1.5f,60,()->{close();car.run();}).setContentDescription(t("ماركة السيارة","Car make")+" "+name);
        button(top,t("الموقع  GPS","GPS settings"),1,60,()->{close();gps.run();});
        button(top,t("English","العربية"),1,60,()->{close();language.run();});
        options(t("حجم الأرض","Earth size"),"globe",en?new String[]{"Full","Large","Zoomed"}:
            new String[]{"كاملة","كبيرة","مكبّرة"},globe,update);
        options(t("حجم الساعة","Clock size"),"clock",en?new String[]{"Small","Medium","Large"}:
            new String[]{"صغيرة","متوسطة","كبيرة"},clock,update);
        options(t("الوضع الليلي","Night mode"),"night",en?new String[]{"Auto","Off","On"}:
            new String[]{"تلقائي","إيقاف","تشغيل"},night,update);
        body.addView(text(t("التعتيم التلقائي من ٦ مساءً إلى ٦ صباحًا","Auto dims the dashboard from 6 PM to 6 AM"),15,MUTED),-1,px(41));
        button(row(body),t("فحص التحديثات","Check for updates"),1,52,()->{close();check.run();});
        button(row(body),t("صلاحية بطاقة الصوت","Media card access"),1,52,()->{close();media.run();});
        LinearLayout bar=row(root);
        button(bar,t("الواجهة الرئيسية","Home app"),1.4f,52,()->{close();home.run();});
        button(bar,t("التطبيقات","Apps"),1,52,()->{close();apps.run();});
        paint(button(bar,t("تم","Done"),1,52,this::close),true);
        show(580);
    }
}
