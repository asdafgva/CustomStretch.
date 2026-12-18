package com.zerorei.customstretch;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private TextView sizeLabel, status;
    private SeekBar widthBar, heightBar;
    private int width = 1080, height = 2400;
    private final String gamePackage = "com.axlebolt.standoff2";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("stretch", MODE_PRIVATE);
        width = prefs.getInt("width", 1080); height = prefs.getInt("height", 2400);
        buildUi(); updateLabels();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 32, 28, 24); root.setBackgroundColor(Color.rgb(15,18,26));
        TextView title = text("CUSTOM STRETCH", 26, Color.WHITE); title.setGravity(Gravity.CENTER);
        root.addView(title, params(-1, -2));
        TextView sub = text("Профили экрана для Standoff 2", 14, Color.LTGRAY); sub.setGravity(Gravity.CENTER);
        root.addView(sub, params(-1, -2));
        status = text("Проверка Standoff 2…", 14, Color.rgb(150,210,170)); status.setGravity(Gravity.CENTER);
        root.addView(status, params(-1, -2));
        root.addView(text("Ширина", 16, Color.WHITE), params(-1,-2));
        widthBar = new SeekBar(this); widthBar.setMax(1600); widthBar.setProgress(Math.max(0, Math.min(1600, width-400))); root.addView(widthBar, params(-1,-2));
        root.addView(text("Высота", 16, Color.WHITE), params(-1,-2));
        heightBar = new SeekBar(this); heightBar.setMax(3000); heightBar.setProgress(Math.max(0, Math.min(3000, height-600))); root.addView(heightBar, params(-1,-2));
        sizeLabel = text("", 18, Color.WHITE); sizeLabel.setGravity(Gravity.CENTER); root.addView(sizeLabel, params(-1,-2));
        widthBar.setOnSeekBarChangeListener(listener(true)); heightBar.setOnSeekBarChangeListener(listener(false));
        addButton(root,"Стандартный",()->setSize(1080,2400));
        addButton(root,"16:10",()->setSize(1080,1728));
        addButton(root,"4:3",()->setSize(1080,1440));
        addButton(root,"5:4",()->setSize(1080,1350));
        addButton(root,"Сохранить профиль",()->{prefs.edit().putInt("width",width).putInt("height",height).apply(); Toast.makeText(this,"Профиль сохранён",Toast.LENGTH_SHORT).show();});
        addButton(root,"Скопировать ADB-команду",()->copy("adb shell wm size "+width+"x"+height));
        addButton(root,"Сбросить размер Android",()->copy("adb shell wm size reset"));
        addButton(root,"Запустить Standoff 2",this::launchGame);
        TextView note = text("Важно: приложение не меняет разрешение само. Скопируй ADB-команду и выполни её на ПК с USB-отладкой. Изменение затрагивает весь Android, а не только игру.", 13, Color.LTGRAY);
        note.setPadding(4,18,4,0); root.addView(note,params(-1,-2));
        setContentView(root); checkGame();
    }
    private SeekBar.OnSeekBarChangeListener listener(boolean isWidth) { return new SeekBar.OnSeekBarChangeListener(){ public void onProgressChanged(SeekBar b,int p,boolean u){ if(u){ if(isWidth) width=p+400; else height=p+600; updateLabels(); }} public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){} }; }
    private void setSize(int w,int h){width=w;height=h;widthBar.setProgress(Math.max(0,Math.min(1600,w-400)));heightBar.setProgress(Math.max(0,Math.min(3000,h-600)));updateLabels();}
    private void updateLabels(){if(sizeLabel!=null) sizeLabel.setText(width+" × "+height+" px");}
    private void checkGame(){try{getPackageManager().getPackageInfo(gamePackage,0);status.setText("Standoff 2 установлена");}catch(PackageManager.NameNotFoundException e){status.setText("Standoff 2 не найдена на устройстве");}}
    private void launchGame(){Intent i=getPackageManager().getLaunchIntentForPackage(gamePackage);if(i==null)Toast.makeText(this,"Standoff 2 не найдена",Toast.LENGTH_SHORT).show();else startActivity(i);}
    private void copy(String s){android.content.ClipboardManager c=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);c.setPrimaryClip(android.content.ClipData.newPlainText("ADB",s));Toast.makeText(this,"Команда скопирована",Toast.LENGTH_LONG).show();}
    private void addButton(LinearLayout root,String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setOnClickListener(v->action.run());root.addView(b,params(-1,-2));}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,10,0,10);return t;}
    private LinearLayout.LayoutParams params(int w,int h){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.bottomMargin=6;return p;}
}
