package com.ditzyy.gamecontrol;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.io.*;

public class MainActivity extends Activity {
 LinearLayout root; TextView stats; Handler h=new Handler(); long oldTotal,oldIdle;
 String[] modes={"Potato","Low","Balanced","Performance"};
 String[] packages={"com.roblox.client","com.roblox.repair"};
 Runnable poll=new Runnable(){public void run(){update();h.postDelayed(this,1000);}};
 public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this); root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,24,24,24);root.setBackgroundColor(0xff10131c);scroll.addView(root);setContentView(scroll);
 label("DITZYY GAME CONTROL",26);stats=label("",16);
 Spinner mode=spin(modes);Spinner fps=spin(new String[]{"15","20","30","45","60"});Spinner pkg=spin(packages);
 label("Preset / FPS target / Roblox package",14);
 Button apply=button("Apply settings"); apply.setOnClickListener(v->{getSharedPreferences("config",0).edit().putInt("mode",mode.getSelectedItemPosition()).putInt("fps",fps.getSelectedItemPosition()).putInt("pkg",pkg.getSelectedItemPosition()).apply();Toast.makeText(this,"Saved. FPS target is not enforced.",Toast.LENGTH_LONG).show();});
 android.content.SharedPreferences prefs=getSharedPreferences("config",0);mode.setSelection(prefs.getInt("mode",2));fps.setSelection(prefs.getInt("fps",2));pkg.setSelection(prefs.getInt("pkg",0));
 Button display=button("Apply display preset (root)");
 display.setOnClickListener(v->{int m=mode.getSelectedItemPosition();int density=new int[]{240,280,320,360}[m];runRoot("wm density "+density);});
 Button restore=button("Reset display size and density");restore.setOnClickListener(v->runRoot("wm size reset; wm density reset"));
 Button start=button("Start Roblox");start.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage(packages[pkg.getSelectedItemPosition()]);if(i!=null){int m=mode.getSelectedItemPosition();int[] widths={540,720,900,1080};int w=widths[m];runRoot("wm size "+w+"x"+(w*16/9)+"; wm density "+new int[]{240,280,320,360}[m]);startActivity(i);}else Toast.makeText(this,"Package tidak ditemukan",Toast.LENGTH_SHORT).show();});
 Button stop=button("Stop monitoring");stop.setOnClickListener(v->{h.removeCallbacks(poll);stats.append("\nMonitoring stopped");});
 Button resume=button("Start monitoring");resume.setOnClickListener(v->{h.removeCallbacks(poll);h.post(poll);});
 label("Start Roblox applies system display size and density (root). FPS target, CPU/RAM limits and game FPS are not enforced. Reset display density to restore Android default.",14);
 h.post(poll);
 }
 TextView label(String s,int n){TextView t=new TextView(this);t.setText(s);t.setTextSize(n);t.setTextColor(Color.WHITE);t.setPadding(0,10,0,10);root.addView(t);return t;}
 Button button(String s){Button b=new Button(this);b.setText(s);root.addView(b);return b;}
 Spinner spin(String[] a){Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,a));root.addView(s);return s;}
 void runRoot(String cmd){new Thread(()->{boolean ok=false;try{Process p=new ProcessBuilder("su","-c",cmd).redirectErrorStream(true).start();ok=p.waitFor()==0;}catch(Exception ignored){} final boolean result=ok;runOnUiThread(()->Toast.makeText(this,result?"Display density changed":"Root command failed",Toast.LENGTH_LONG).show());}).start();}
 void update(){ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(m);
 String cpu="Unavailable";try(BufferedReader r=new BufferedReader(new FileReader("/proc/stat"))){String[] a=r.readLine().trim().split("\\s+");long total=0;for(int j=1;j<Math.min(a.length,9);j++)total+=Long.parseLong(a[j]);long idle=Long.parseLong(a[4])+(a.length>5?Long.parseLong(a[5]):0);if(oldTotal>0&&total>oldTotal)cpu=Math.round(100.0*(1.0-(double)(idle-oldIdle)/(total-oldTotal)))+"%";oldTotal=total;oldIdle=idle;}catch(Exception ignored){}
 stats.setText("CPU: "+cpu+"\nCores: "+Runtime.getRuntime().availableProcessors()+"\nRAM used: "+((m.totalMem-m.availMem)/1048576)+" / "+(m.totalMem/1048576)+" MB\nFPS game: unavailable");
 }
 protected void onDestroy(){h.removeCallbacks(poll);super.onDestroy();}
}
