package com.axey.doppelganger;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.lody.virtual.client.core.InstallStrategy;
import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.client.ipc.VActivityManager;
import com.lody.virtual.remote.InstallResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(8, 13, 23);
    private final int panel = Color.rgb(18, 29, 45);
    private final int panel2 = Color.rgb(27, 42, 62);
    private final int blue = Color.rgb(39, 120, 232);
    private final int white = Color.rgb(245, 248, 255);
    private final int muted = Color.rgb(164, 181, 204);
    private LinearLayout list;
    private EditText search;
    private TextView count;
    private final List<AppEntry> apps = new ArrayList<>();
    private final ExecutorService cloneExecutor = Executors.newSingleThreadExecutor();

    private static class AppEntry {
        String name;
        String packageName;
        Drawable icon;
        AppEntry(String n, String p, Drawable i) { name=n; packageName=p; icon=i; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
        scanApps();
    }

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + .5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);
        LinearLayout root = vertical();
        root.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("AX", 20, white, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(shape(blue, 15));
        brandRow.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout brandText = vertical();
        brandText.setPadding(dp(12), 0, 0, 0);
        brandText.addView(text("AXEY", 12, muted, true));
        brandText.addView(text("DOPPELGANGER", 19, white, true));
        brandRow.addView(brandText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView version = text("0.1.0", 11, muted, true);
        version.setPadding(dp(10), dp(7), dp(10), dp(7));
        version.setBackground(shape(panel2, 30));
        brandRow.addView(version);
        root.addView(brandRow);

        TextView headline = text("Your apps. Separate spaces.", 23, white, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(28);
        root.addView(headline, hp);
        TextView sub = text("Temukan aplikasi yang terpasang dan siapkan ruang untuk salinan independen.", 14, muted, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(7);
        root.addView(sub, sp);

        LinearLayout status = vertical();
        status.setPadding(dp(16), dp(15), dp(16), dp(15));
        status.setBackground(shape(panel, 18));
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, -2);
        stp.topMargin = dp(22);
        root.addView(status, stp);
        LinearLayout statusLine = new LinearLayout(this);
        statusLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView dot = text("●", 12, 0xffffb547, true);
        statusLine.addView(dot);
        TextView statusTitle = text("  VIRTUALIZATION ENGINE NOT CONNECTED", 11, white, true);
        statusLine.addView(statusTitle);
        status.addView(statusLine);
        TextView statusDesc = text("Ini adalah fondasi aplikasi. Tombol clone belum menjalankan cloning sampai engine virtualisasi yang kompatibel dan berlisensi diintegrasikan.", 12, muted, false);
        LinearLayout.LayoutParams sdp = new LinearLayout.LayoutParams(-1, -2);
        sdp.topMargin = dp(8);
        status.addView(statusDesc, sdp);

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        TextView installed = text("Installed applications", 17, white, true);
        section.addView(installed, new LinearLayout.LayoutParams(0, -2, 1));
        count = text("Scanning…", 12, muted, false);
        section.addView(count);
        LinearLayout.LayoutParams secp = new LinearLayout.LayoutParams(-1, -2);
        secp.topMargin = dp(27);
        root.addView(section, secp);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(white);
        search.setHintTextColor(muted);
        search.setHint("Search installed apps");
        search.setTextSize(14);
        search.setPadding(dp(15), 0, dp(15), 0);
        search.setBackground(shape(panel, 14));
        LinearLayout.LayoutParams searchp = new LinearLayout.LayoutParams(-1, dp(50));
        searchp.topMargin = dp(13);
        root.addView(search, searchp);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { renderApps(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });

        list = vertical();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        root.addView(list, lp);

        TextView foot = text("AXEY DOPPELGANGER  •  LOCAL APP INVENTORY", 10, muted, true);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = dp(28);
        root.addView(foot, fp);
    }

    private void scanApps() {
        apps.clear();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installed = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo info : installed) {
            if (getPackageName().equals(info.packageName)) continue;
            Intent launch = pm.getLaunchIntentForPackage(info.packageName);
            if (launch == null) continue;
            String name;
            try { name = pm.getApplicationLabel(info).toString(); }
            catch (Exception e) { name = info.packageName; }
            Drawable icon;
            try { icon = pm.getApplicationIcon(info); }
            catch (Exception e) { icon = getDrawable(android.R.drawable.sym_def_app_icon); }
            apps.add(new AppEntry(name, info.packageName, icon));
        }
        Collections.sort(apps, new Comparator<AppEntry>() {
            public int compare(AppEntry a, AppEntry b) { return a.name.compareToIgnoreCase(b.name); }
        });
        count.setText(apps.size() + " found");
        renderApps("");
    }

    private void renderApps(String query) {
        if (list == null) return;
        list.removeAllViews();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (AppEntry app : apps) {
            if (!app.name.toLowerCase(Locale.ROOT).contains(q) && !app.packageName.toLowerCase(Locale.ROOT).contains(q)) continue;
            list.addView(appCard(app));
            shown++;
        }
        if (shown == 0) {
            TextView empty = text("No matching apps found.", 13, muted, false);
            empty.setPadding(dp(8), dp(20), dp(8), dp(20));
            list.addView(empty);
        }
    }

    private void cloneAndLaunch(AppEntry app, Button button) {
        if (!AxeyApplication.isEngineReady()) {
            Toast.makeText(this, "Mesin virtual belum siap. Periksa kompatibilitas perangkat.", Toast.LENGTH_LONG).show();
            return;
        }
        button.setEnabled(false);
        button.setText("...");
        cloneExecutor.execute(() -> {
            String resultMessage;
            boolean success = false;
            try {
                VirtualCore core = VirtualCore.get();
                if (!core.isAppInstalled(app.packageName)) {
                    ApplicationInfo info = getPackageManager().getApplicationInfo(app.packageName, 0);
                    String apkPath = info.sourceDir;
                    if (info.splitSourceDirs != null && info.splitSourceDirs.length > 0) {
                        apkPath = new java.io.File(info.sourceDir).getParent();
                    }
                    InstallResult result = core.installPackage(
                        apkPath,
                        InstallStrategy.COMPARE_VERSION | InstallStrategy.SKIP_DEX_OPT
                    );
                    if (result == null || !result.isSuccess) {
                        throw new IllegalStateException("Instalasi virtual gagal: " +
                            (result == null ? "hasil kosong" : result.error));
                    }
                }
                Intent virtualLaunch = core.getLaunchIntent(app.packageName, 0);
                if (virtualLaunch == null) {
                    throw new IllegalStateException("Aplikasi terpasang, tetapi aktivitas utama tidak ditemukan.");
                }
                int launchResult = VActivityManager.get().startActivity(virtualLaunch, 0);
                if (launchResult < 0) {
                    throw new IllegalStateException("Aplikasi virtual gagal dibuka (kode " + launchResult + ").");
                }
                success = true;
                resultMessage = "Clone berhasil dibuat. Membuka ruang virtual…";
            } catch (Throwable error) {
                resultMessage = "Gagal clone: " + (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage());
            }
            final boolean completed = success;
            final String message = resultMessage;
            runOnUiThread(() -> {
                button.setEnabled(true);
                button.setText(completed ? "Open" : "Retry");
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            });
        });
    }

    private android.view.View appCard(AppEntry app) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(12), dp(13), dp(12));
        card.setBackground(shape(panel, 17));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.icon);
        card.addView(icon, new LinearLayout.LayoutParams(dp(43), dp(43)));

        LinearLayout info = vertical();
        info.setPadding(dp(12), 0, dp(8), 0);
        info.addView(text(app.name, 14, white, true));
        TextView pkg = text(app.packageName, 10, muted, false);
        pkg.setMaxLines(1);
        pkg.setSingleLine(true);
        pkg.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(pkg);
        card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));

        Button clone = new Button(this);
        clone.setText("Clone");
        clone.setAllCaps(false);
        clone.setTextSize(11);
        clone.setTextColor(white);
        clone.setPadding(dp(4), 0, dp(4), 0);
        clone.setMinWidth(dp(62));
        clone.setBackground(shape(blue, 12));
        clone.setOnClickListener(v -> cloneAndLaunch(app, clone));
        card.addView(clone, new LinearLayout.LayoutParams(dp(70), dp(40)));

        card.setOnClickListener(v -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
            if (launch != null) {
                try { startActivity(launch); }
                catch (Exception e) { Toast.makeText(this, "Tidak dapat membuka aplikasi.", Toast.LENGTH_SHORT).show(); }
            }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(9);
        card.setLayoutParams(p);
        return card;
    }
}
