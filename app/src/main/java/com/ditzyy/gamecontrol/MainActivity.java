package com.ditzyy.gamecontrol;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.widget.*;
import java.io.*;

public class MainActivity extends Activity {
 LinearLayout root; TextView stats; Handler h=new Handler(Looper.getMainLooper()); long oldTotal,oldIdle;
 String[] modes={"Potato","Low","Balanced","Performance"};
 String[] packages={"com.roblox.client","com.roblox.repair"};
 Spinner mode,pkg,cpu,ram;
 File helper;
 Runnable poll=new Runnable(){public void run(){update();h.postDelayed(this,1500);}};
 public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,24,24,24);root.setBackgroundColor(0xff10131c);scroll.addView(root);setContentView(scroll);
 try(InputStream in=getAssets().open("limits.sh"); FileOutputStream out=new FileOutputStream(helper=new File(getFilesDir(),"limits.sh"))){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}catch(Exception e){helper=null;}
 label("DITZYY GAME CONTROL",25);stats=label("",16);
 label("Preset",16);mode=spin(modes);label("Roblox package",16);pkg=spin(packages);
 label("CPU quota (100% = 1 core)",16);cpu=spin(new String[]{"Unlimited","50%","100%","200%","300%","400%"});
 label("RAM limit (MB)",16);ram=spin(new String[]{"Unlimited","512","1024","1536","2048","3072","4096"});
 label("FPS: atur manual di Settings Delta.",14);
 SharedPreferences p=getSharedPreferences("config",0);mode.setSelection(p.getInt("mode",2));pkg.setSelection(p.getInt("pkg",0));cpu.setSelection(p.getInt("cpu",0));ram.setSelection(p.getInt("ram",0));
 button("Save settings").setOnClickListener(v->{p.edit().putInt("mode",mode.getSelectedItemPosition()).putInt("pkg",pkg.getSelectedItemPosition()).putInt("cpu",cpu.getSelectedItemPosition()).putInt("ram",ram.getSelectedItemPosition()).apply();toast("Saved");});
 button("Start Roblox + apply").setOnClickListener(v->{String name=selected();Intent i=getPackageManager().getLaunchIntentForPackage(name);if(i==null){toast("Package tidak ditemukan");return;}startActivity(i);int m=mode.getSelectedItemPosition(),c=cpu.getSelectedItemPosition(),r=ram.getSelectedItemPosition();h.postDelayed(()->apply(name,m,c,r),5000);});
 button("Apply limits to running game").setOnClickListener(v->apply(selected(),mode.getSelectedItemPosition(),cpu.getSelectedItemPosition(),ram.getSelectedItemPosition()));
 button("Stop limits / restore").setOnClickListener(v->runRoot(helperCmd("stop",selected(),"-1","9223372036854771712"),"Restore limits"));
 button("Reset display").setOnClickListener(v->runRoot("wm size reset; wm density reset","Reset display"));
 label("Display settings affect the entire device. Limits apply to the main game process only; restart or new processes may require reapply. Root and cgroup permissions required. Stop limits before changing settings.",14);
 h.post(poll);
 }
 String selected(){return packages[pkg.getSelectedItemPosition()];}
 String helperCmd(String a,String name,String q,String r){return "sh '"+(helper==null?"/nonexistent":helper.getAbsolutePath())+"' "+a+" "+name+" "+q+" "+r;}
 void apply(String name,int m,int c,int r){int[] quotas={-1,50000,100000,200000,300000,400000};int[] mb={0,512,1024,1536,2048,3072,4096};String mem=r==0?"5368709120":Long.toString(mb[r]*1048576L);int[] w={540,720,900,1080};int width=w[m];runRoot("wm size "+width+"x"+(width*16/9)+"; wm density "+new int[]{240,280,320,360}[m],"Display preset");runRoot(helperCmd("apply",name,Integer.toString(quotas[c]),mem),"Game limits");}
 TextView label(String s,int n){TextView t=new TextView(this);t.setText(s);t.setTextSize(n);t.setTextColor(Color.WHITE);t.setPadding(0,10,0,10);root.addView(t);return t;}
 Button button(String s){Button b=new Button(this);b.setText(s);root.addView(b);return b;}
 Spinner spin(String[] a){Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,a));root.addView(s);return s;}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void runRoot(String cmd,String title){new Thread(()->{boolean ok=false;try{java.lang.Process p=new ProcessBuilder("su","-c",cmd).redirectErrorStream(true).start();try(BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream()))){while(in.readLine()!=null){}}ok=p.waitFor()==0;}catch(Exception ignored){}final boolean result=ok;runOnUiThread(()->toast(title+(result?" OK":" gagal: cek root/cgroup")));}).start();}
 void update(){ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(m);String cpu="N/A";try(BufferedReader r=new BufferedReader(new FileReader("/proc/stat"))){String[] a=r.readLine().trim().split("\\s+");long total=0;for(int j=1;j<Math.min(a.length,9);j++)total+=Long.parseLong(a[j]);long idle=Long.parseLong(a[4])+(a.length>5?Long.parseLong(a[5]):0);if(oldTotal>0&&total>oldTotal)cpu=Math.round(100.0*(1.0-(double)(idle-oldIdle)/(total-oldTotal)))+"%";oldTotal=total;oldIdle=idle;}catch(Exception ignored){}stats.setText("CPU device: "+cpu+"\nRAM device: "+((m.totalMem-m.availMem)/1048576)+" / "+(m.totalMem/1048576)+" MB");}
 protected void onDestroy(){h.removeCallbacks(poll);super.onDestroy();}
}
