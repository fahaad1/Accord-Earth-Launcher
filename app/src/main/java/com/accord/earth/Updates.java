package com.accord.earth;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.security.MessageDigest;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;

final class Updates {
    private static final String FEED="https://raw.githubusercontent.com/fahaad1/Accord-Earth-Launcher/main/update.json";
    private static final String RELEASE="https://github.com/fahaad1/Accord-Earth-Launcher/releases/download/v";
    private final Activity a;
    private final SharedPreferences prefs;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final TextView badge;
    private final File apk;
    private boolean active, registered, busy, manual, waiting;
    private volatile boolean done;
    private long last;
    private JSONObject offer;
    private AlertDialog dialog;
    private final BroadcastReceiver network=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){ if(online()) check(false); else last=0; }
    };
    Updates(Activity activity,FrameLayout root,SharedPreferences settings) {
        a=activity; prefs=settings;
        apk=new File(new File(a.getFilesDir(),"updates"),"Orbit.apk");
        badge=new TextView(a);
        badge.setTextColor(0xffa5e8ff);
        badge.setBackgroundColor(0xee0b2337);
        badge.setPadding(24,12,24,12);
        badge.setVisibility(View.GONE);
        badge.setOnClickListener(v->details());
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
        lp.setMargins(12,12,12,12);
        root.addView(badge,lp);
    }
    private String t(String ar,String en){return prefs.getBoolean("english",false)?en:ar;}
    private void toast(String s){if(active) Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    private boolean online(){
        ConnectivityManager cm=(ConnectivityManager)a.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo n=cm==null?null:cm.getActiveNetworkInfo();
        return n!=null && n.isConnected();
    }
    void resume(){
        active=true;
        if(!registered){
            IntentFilter filter=new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
            if(Build.VERSION.SDK_INT>=33) a.registerReceiver(network,filter,Context.RECEIVER_NOT_EXPORTED);
            else a.registerReceiver(network,filter);
            registered=true;
        }
        if(waiting){
            waiting=false;
            if(allowed()) install(); else details();
        }
        display();
        check(false);
    }
    void pause(){
        active=false; ui.removeCallbacks(retry);
        if(registered){a.unregisterReceiver(network); registered=false;}
    }
    void destroy(){done=true; pause(); if(dialog!=null)dialog.dismiss();}
    private void display(){
        boolean visible=offer!=null && (prefs.getInt("laterCode",0)!=offer.optInt("code")
            || System.currentTimeMillis()>=prefs.getLong("later",0));
        badge.setVisibility(visible?View.VISIBLE:View.GONE);
        if(visible)badge.setText(t("يتوفر تحديث • ","Update available • ")+offer.optString("version"));
    }
    private void download(String address,OutputStream out,int limit) throws Exception {
        HttpsURLConnection c=(HttpsURLConnection)new URL(address).openConnection();
        c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setUseCaches(false);
        try {
            if(c.getResponseCode()!=200) throw new IOException();
            try(InputStream in=c.getInputStream()){
                byte[] buf=new byte[16384]; int n;
                while((n=in.read(buf))!=-1){
                    if(done || (limit-=n)<0)throw new IOException();
                    out.write(buf,0,n);
                }
            }
        } finally {c.disconnect();}
    }
    void check(boolean requested){
        if(!active || done)return;
        if(busy){
            if(requested) {manual=true; toast(t("جارٍ التحقق أو التنزيل","Check or download in progress"));}
            return;
        }
        if(!online()){if(requested)toast(t("لا يوجد اتصال بالإنترنت","Offline")); return;}
        long now=SystemClock.elapsedRealtime();
        if(!requested && last!=0 && now-last<900000){
            ui.removeCallbacks(retry);ui.postDelayed(retry,900001-(now-last));return;
        }
        last=now; busy=true; manual=requested;
        if(requested)toast(t("جارٍ فحص التحديثات…","Checking for updates…"));
        new Thread(()->{
            try{
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                download(FEED,bytes,32768);
                JSONObject data=new JSONObject(bytes.toString("UTF-8"));
                if(!ReleasePolicy.valid(data.getInt("code"),data.getString("version"),data.getString("sha256")))
                    throw new IOException();
                int current=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionCode;
                ui.post(()->{
                    busy=false;
                    if(done)return;
                    offer=data.optInt("code")>current?data:null;
                    display();
                    ui.removeCallbacks(retry); if(active)ui.postDelayed(retry,900000);
                    if(active && manual){
                        if(offer!=null)details();
                        else toast(t("لديك أحدث إصدار","Already up to date"));
                    }
                });
            }catch(Exception error){ui.post(()->{
                busy=false;last=0;
                if(manual)toast(t("تعذّر فحص التحديثات، حاول لاحقًا","Update check failed. Try again later."));
                if(active&&!done){ui.removeCallbacks(retry);ui.postDelayed(retry,60000);}
            });}
        },"OrbitCheck").start();
    }
    private final Runnable retry=()->check(false);
    private void details(){
        if(!active || offer==null || busy || (dialog!=null&&dialog.isShowing()))return;
        String version=offer.optString("version");
        dialog=new AlertDialog.Builder(a).setTitle(t("تحديث متاح","Update available"))
            .setMessage("Orbit Dash "+currentVersion()+" → "+version+"\n\n"+offer.optString(t("ar","en"))+
                t("\n\nحدّث والسيارة متوقفة.","\n\nUpdate while parked."))
            .setNegativeButton(t("ذكّرني لاحقًا","Later"),(d,i)->{
                prefs.edit().putLong("later",System.currentTimeMillis()+86400000L)
                    .putInt("laterCode",offer.optInt("code")).apply();display();
            }).setPositiveButton(t("تحديث الآن","Update now"),(d,i)->fetch()).show();
    }
    private String currentVersion(){
        try{return a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;}
        catch(Exception e){return "";}
    }
    private void fetch(){
        if(busy||offer==null)return;
        JSONObject data=offer;
        busy=true;
        toast(t("جارٍ تنزيل التحديث والتحقق منه","Downloading and verifying update"));
        new Thread(()->{
            try{
                String version=data.getString("version");
                apk.getParentFile().mkdirs();
                if(!validApk(data)){
                    try(OutputStream out=new FileOutputStream(apk)){
                        download(RELEASE+version+"/Orbit-Dash-"+version+".apk",out,52428800);
                    }
                    if(!validApk(data))throw new IOException();
                }
                ui.post(()->{busy=false;if(active&&!done)install();});
            }catch(Exception e){
                apk.delete();
                ui.post(()->{busy=false;toast(t("فشل التنزيل أو التحقق من الملف","Download or verification failed"));});
            }
        },"OrbitDownload").start();
    }
    private boolean validApk(JSONObject data)throws Exception{
        if(!apk.isFile())return false;
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        try(InputStream in=new FileInputStream(apk)){
            byte[] buf=new byte[16384];int n;
            while((n=in.read(buf))!=-1)digest.update(buf,0,n);
        }
        StringBuilder hex=new StringBuilder();
        for(byte b:digest.digest())hex.append(String.format(java.util.Locale.US,"%02x",b&255));
        if(!hex.toString().equals(data.getString("sha256")))return false;
        PackageManager pm=a.getPackageManager();
        PackageInfo next=pm.getPackageArchiveInfo(apk.getPath(),PackageManager.GET_SIGNATURES);
        PackageInfo self=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNATURES);
        return next!=null && self.packageName.equals(next.packageName) && next.versionCode>self.versionCode
            && next.versionCode==data.getInt("code") && data.getString("version").equals(next.versionName)
            && self.signatures!=null && self.signatures.length==1 && java.util.Arrays.equals(self.signatures,next.signatures);
    }
    private boolean allowed(){return Build.VERSION.SDK_INT<26 || a.getPackageManager().canRequestPackageInstalls();}
    private void install(){
        try{
            if(!allowed()){
                waiting=true;
                a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())));
                return;
            }
            Uri uri=FileProvider.getUriForFile(a,a.getPackageName()+".updates",apk);
            a.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
        }catch(RuntimeException e){waiting=false;toast(t("تعذّر فتح مثبت النظام","System installer unavailable"));}
    }
}
