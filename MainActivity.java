package com.jeantovontsoa.socialbot;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private TextView tasksValue, gainsValue, historyValue;
    private int tasks;
    private double gains;
    private String history;
    private final int bg = Color.rgb(13, 18,  thirty());
    private int thirty() { return 30; }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("dashboard", MODE_PRIVATE);
        tasks = prefs.getInt("tasks", 0);
        gains = Double.longBitsToDouble(prefs.getLong("gains", Double.doubleToLongBits(0.0)));
        history = prefs.getString("history", "Tsy mbola misy asa voarakitra.");
        buildScreen();
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private void addSpace(LinearLayout l, int h) { View v = new View(this); l.addView(v, new LinearLayout.LayoutParams(1, dp(h))); }
    private void buildScreen() {
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(Color.rgb(13,18,30));
        LinearLayout root = column(); root.setPadding(dp(18), dp(22), dp(18), dp(28)); scroll.addView(root);
        TextView title = text("JEAN TOVONTSOA", 24, Color.WHITE, true); root.addView(title);
        TextView sub = text("SOCIAL BOT PRO  •  VERSION 2.0", 12, Color.rgb(111,190,255), true); root.addView(sub);
        addSpace(root, 18);
        TextView info = text("Dashboard fitantanana missions sy fanaraha-maso gains. Safidio ny plateforme hanokafana azy, dia raketo eto ny asa vita.", 14, Color.LTGRAY, false); root.addView(info);
        addSpace(root, 18);
        LinearLayout stats = new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        tasksValue = text("0", 25, Color.WHITE, true); gainsValue = text("0.00", 25, Color.WHITE, true);
        stats.addView(statCard("ASA VOARAKITRA", tasksValue), new LinearLayout.LayoutParams(0, dp(92), 1));
        View gap = new View(this); stats.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        stats.addView(statCard("GAINS (USD)", gainsValue), new LinearLayout.LayoutParams(0, dp(92), 1)); root.addView(stats);
        refreshStats(); addSpace(root, 22);
        root.addView(text("RÉSEAUX SOCIAUX", 16, Color.WHITE, true)); addSpace(root, 8);
        addPlatform(root, "Instagram", "https://www.instagram.com/");
        addPlatform(root, "Facebook", "https://www.facebook.com/");
        addPlatform(root, "TikTok", "https://www.tiktok.com/");
        addPlatform(root, "YouTube", "https://www.youtube.com/");
        addPlatform(root, "Telegram", "https://web.telegram.org/");
        addSpace(root, 18); root.addView(text("PLATEFORMES DE MICRO-TÂCHES", 16, Color.WHITE, true)); addSpace(root, 8);
        addPlatform(root, "IPweb", "https://ipweb.pro/");
        addSpace(root, 18); root.addView(text("ENREGISTRER UNE MISSION TERMINÉE", 16, Color.WHITE, true)); addSpace(root, 8);
        EditText amount = new EditText(this); amount.setSingleLine(true); amount.setHint("Gain en USD (oh: 0.05)"); amount.setInputType(8194); amount.setTextColor(Color.WHITE); amount.setHintTextColor(Color.GRAY); root.addView(amount);
        Button save = button("+ Raketo asa vita"); root.addView(save); save.setOnClickListener(v -> {
            double add = 0; String s = amount.getText().toString().trim();
            if (!s.isEmpty()) { try { add = Double.parseDouble(s); if (add < 0) throw new NumberFormatException(); } catch(Exception e) { Toast.makeText(this, "Ampidiro vola marina azafady.", Toast.LENGTH_SHORT).show(); return; } }
            tasks++; gains += add; history = "• Asa #" + tasks + " — +" + String.format(java.util.Locale.US, "%.2f", add) + " USD\n" + history;
            prefs.edit().putInt("tasks", tasks).putLong("gains", Double.doubleToLongBits(gains)).putString("history", history).apply(); amount.setText(""); refreshStats(); Toast.makeText(this, "Voatahiry.", Toast.LENGTH_SHORT).show();
        });
        addSpace(root, 18); root.addView(text("HISTORIQUE", 16, Color.WHITE, true)); addSpace(root, 6);
        historyValue = text(history, 13, Color.LTGRAY, false); root.addView(historyValue);
        Button reset = button("Avereno aotra ny compteur"); root.addView(reset); reset.setOnClickListener(v -> new android.app.AlertDialog.Builder(this).setMessage("Hofafana ve ny statistika voatahiry?").setNegativeButton("Tsia", null).setPositiveButton("Eny", (d,w) -> { tasks=0; gains=0; history="Tsy mbola misy asa voarakitra."; prefs.edit().clear().apply(); refreshStats(); }).show());
        setContentView(scroll);
    }
    private LinearLayout statCard(String label, TextView value) {
        LinearLayout c = column(); c.setPadding(dp(12), dp(10), dp(12), dp(8)); c.setBackgroundColor(Color.rgb(31,42,62));
        c.addView(text(label, 10, Color.rgb(160,180,205), true)); c.addView(value); return c;
    }
    private Button button(String label) { Button b = new Button(this); b.setText(label); return b; }
    private void addPlatform(LinearLayout root, String name, String url) {
        Button b = button("Sokafy " + name + "  ↗"); root.addView(b, new LinearLayout.LayoutParams(-1, dp(48)));
        b.setOnClickListener(v -> { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch(Exception e) { Toast.makeText(this, "Tsy afaka manokatra ilay rohy.", Toast.LENGTH_SHORT).show(); } });
    }
    private void refreshStats() { if (tasksValue != null) tasksValue.setText(String.valueOf(tasks)); if (gainsValue != null) gainsValue.setText(String.format(java.util.Locale.US, "%.2f", gains)); if (historyValue != null) historyValue.setText(history); }
}
