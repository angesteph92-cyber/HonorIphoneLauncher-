package com.example.honorioslauncher;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private int white = Color.WHITE;
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(23,38,75));
        getWindow().setNavigationBarColor(Color.rgb(18,27,55));
        buildHome();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextColor(white); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(22, 24, 22, 20);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(16,35,82), Color.rgb(42,92,151), Color.rgb(238,126,91)});
        root.setBackground(bg); scroll.setBackgroundColor(Color.BLACK); scroll.addView(root);

        TextView status = text("17:06                                      ●  Wi-Fi  ▰", 13, true);
        root.addView(status);
        TextView clock = text(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()), 58, false);
        clock.setGravity(Gravity.CENTER); clock.setPadding(0, 28, 0, 0); root.addView(clock);
        TextView date = text(new SimpleDateFormat("EEEE d MMMM", Locale.FRENCH).format(new Date()), 16, false);
        date.setGravity(Gravity.CENTER); date.setPadding(0,0,0,24); root.addView(date);

        LinearLayout widgetRow = new LinearLayout(this); widgetRow.setOrientation(LinearLayout.HORIZONTAL);
        widgetRow.setGravity(Gravity.CENTER); widgetRow.setPadding(0, 8, 0, 22);
        widgetRow.addView(widget("MÉTÉO", "Abidjan\nEnsoleillé", 1));
        widgetRow.addView(widget("CALENDRIER", new SimpleDateFormat("d", Locale.getDefault()).format(new Date()) + "\nAujourd'hui", 1));
        root.addView(widgetRow);

        TextView heading = text("Mes applications", 17, true); heading.setPadding(4, 8, 0, 12); root.addView(heading);
        GridLayout grid = new GridLayout(this); grid.setColumnCount(4); grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        List<ResolveInfo> apps = getLaunchableApps();
        for (ResolveInfo info : apps) {
            if (getPackageName().equals(info.activityInfo.packageName)) continue;
            grid.addView(appTile(info), new GridLayout.LayoutParams());
        }
        root.addView(grid);

        LinearLayout dock = new LinearLayout(this); dock.setGravity(Gravity.CENTER); dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setPadding(8, 12, 8, 12); dock.setBackground(shape(0x66FFFFFF, 34));
        String[] favorites = {"Téléphone", "Messages", "Chrome", "Appareil photo"};
        for (String f : favorites) dock.addView(dockTile(f));
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2); dp.setMargins(0, 24, 0, 10); root.addView(dock, dp);

        Button activate = new Button(this); activate.setText("CHOISIR COMME ÉCRAN D'ACCUEIL");
        activate.setTextColor(Color.rgb(25,43,83)); activate.setBackground(shape(Color.WHITE, 40));
        activate.setOnClickListener(v -> {
            Toast.makeText(this, "Choisis « iPhone Style pour HONOR » puis « Toujours » si Android le propose.", Toast.LENGTH_LONG).show();
            Intent home = new Intent(Intent.ACTION_MAIN); home.addCategory(Intent.CATEGORY_HOME); startActivity(home);
        });
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2); ap.setMargins(0, 18, 0, 8); root.addView(activate, ap);
        TextView note = text("Style inspiré d'iOS • Android reste actif", 12, false); note.setGravity(Gravity.CENTER); root.addView(note);
        setContentView(scroll);
    }
    private View widget(String title, String body, int weight) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(14,14,14,14); box.setBackground(shape(0x55FFFFFF, 22));
        TextView a = text(title, 10, true); TextView b = text(body, 16, true); b.setPadding(0,8,0,0); box.addView(a); box.addView(b);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 112, weight); p.setMargins(5,0,5,0); box.setLayoutParams(p); return box;
    }
    private List<ResolveInfo> getLaunchableApps() {
        Intent i = new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = getPackageManager().queryIntentActivities(i, PackageManager.MATCH_ALL);
        return list;
    }
    private View appTile(ResolveInfo info) {
        LinearLayout tile = new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL); tile.setGravity(Gravity.CENTER); tile.setPadding(3,8,3,10);
        ImageView icon = new ImageView(this); icon.setImageDrawable(info.loadIcon(getPackageManager()));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(54,54); tile.addView(icon, ip);
        TextView label = text(info.loadLabel(getPackageManager()).toString(), 11, false); label.setGravity(Gravity.CENTER); label.setMaxLines(1); tile.addView(label);
        tile.setOnClickListener(v -> { try { Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName); if (launch != null) startActivity(launch); } catch(Exception e) { Toast.makeText(this,"Application indisponible",Toast.LENGTH_SHORT).show(); } });
        return tile;
    }
    private View dockTile(String label) {
        LinearLayout item = new LinearLayout(this); item.setOrientation(LinearLayout.VERTICAL); item.setGravity(Gravity.CENTER); item.setPadding(5,0,5,0);
        TextView emoji = text(label.equals("Téléphone")?"☎":label.equals("Messages")?"✉":label.equals("Chrome")?"🌐":"▣", 27, true); emoji.setGravity(Gravity.CENTER);
        TextView name = text(label, 9, true); name.setGravity(Gravity.CENTER); item.addView(emoji); item.addView(name);
        item.setOnClickListener(v -> {
            String q = label.equals("Téléphone")?"tel":label.equals("Messages")?"sms":label.equals("Chrome")?"http":"android.media.action.IMAGE_CAPTURE";
            try { Intent in = label.equals("Appareil photo") ? new Intent(q) : new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER); if (!label.equals("Appareil photo")) { in = new Intent(label.equals("Téléphone")?Intent.ACTION_DIAL:label.equals("Messages")?Intent.ACTION_MAIN:Intent.ACTION_VIEW); if(label.equals("Chrome")) in.setData(android.net.Uri.parse("https://www.google.com")); } startActivity(in); }
            catch(Exception e) { Toast.makeText(this,"Application non trouvée",Toast.LENGTH_SHORT).show(); }
        }); return item;
    }
}
