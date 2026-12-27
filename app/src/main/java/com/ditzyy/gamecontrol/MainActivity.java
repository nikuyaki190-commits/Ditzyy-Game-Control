package com.ditzyy.gamecontrol;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.SystemClock;
import android.app.ActivityManager;
import android.graphics.Color;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import android.content.Context;

public class MainActivity extends Activity {
    TextView stats;
    LinearLayout root;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        root = new LinearLayout(this);
        root.setOrientation(1); root.setPadding(24,32,24,24);
        root.setBackgroundColor(0xff10131c);
        setContentView(root);
        TextView title = label("DITZYY GAME CONTROL",26);
        label("Performance dashboard • v1.0",15);
        stats = label("",18);
        Button refresh = new Button(this); refresh.setText("Refresh monitoring"); root.addView(refresh);
        refresh.setOnClickListener(v -> update());
        Switch screen = new Switch(this); screen.setText("Keep screen on"); screen.setTextColor(-1); root.addView(screen);
        screen.setOnCheckedChangeListener((v,on) -> { if(on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); });
        Button launch = new Button(this); launch.setText("Open Roblox"); root.addView(launch);
        launch.setOnClickListener(v -> {
            android.content.Intent i = getPackageManager().getLaunchIntentForPackage("com.roblox.client");
            if(i != null) startActivity(i); else Toast.makeText(this,"Roblox tidak ditemukan",Toast.LENGTH_SHORT).show();
        });
        label("Monitoring perangkat. Tidak mengubah CPU/RAM sistem atau batas FPS game.",14);
        update();
    }
    TextView label(String s,int size) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); t.setPadding(0,12,0,12); root.addView(t); return t; }
    void update() {
        ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();
        ((ActivityManager)getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(m);
        float hz=getWindowManager().getDefaultDisplay().getRefreshRate();
        stats.setText("Android: "+Build.VERSION.RELEASE+"\nCPU cores: "+Runtime.getRuntime().availableProcessors()+"\nRAM total: "+(m.totalMem/1048576)+" MB\nRAM tersedia: "+(m.availMem/1048576)+" MB\nRefresh display: "+Math.round(hz)+" Hz");
    }
}
