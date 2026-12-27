package com.axeyy.app;

import android.app.Activity;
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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import rikka.shizuku.Shizuku;

public class CloneAppsActivity extends Activity {
    private static final int REQUEST_SHIZUKU = 2001;
    private static final int MANAGED_PROFILE_FLAG = 0x20;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private LinearLayout listContainer;
    private TextView statusView;
    private int managedUserId = -1;
    private boolean loading = false;

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> {
            if (requestCode == REQUEST_SHIZUKU) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    discoverProfileAndApps();
                } else {
                    setStatus("Izin Shizuku ditolak. Berikan izin lalu coba lagi.");
                }
            }
        };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Shizuku.addRequestPermissionResultListener(permissionListener);
        buildScreen();
        checkShizuku();
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        executor.shutdownNow();
        super.onDestroy();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + .5f);
    }

    private GradientDrawable rounded(int color, int radius) {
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

    private Button button(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(rounded(0xff246ff0, 14));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xff080d17);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(30));
        scroll.addView(page);

        TextView title = text("Clone Apps", 27, Color.WHITE, true);
        page.addView(title);
        TextView subtitle = text("Pasang aplikasi yang sudah ada ke Kerja bree Workspace tanpa mengunduh APK ulang.", 13, 0xffa9bad0, false);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(7);
        page.addView(subtitle, subParams);

        statusView = text("Memeriksa Shizuku…", 13, 0xffd6e2ff, false);
        statusView.setPadding(dp(15), dp(15), dp(15), dp(15));
        statusView.setBackground(rounded(0xff14233b, 18));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(18);
        page.addView(statusView, statusParams);

        Button refresh = button("PERIKSA ULANG / MUAT ULANG", this::checkShizuku);
        LinearLayout.LayoutParams refreshParams = new LinearLayout.LayoutParams(-1, dp(50));
        refreshParams.topMargin = dp(12);
        page.addView(refresh, refreshParams);

        TextView section = text("APLIKASI DI HP UTAMA", 12, 0xff8fa6c9, true);
        section.setLetterSpacing(.1f);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = dp(22);
        page.addView(section, sectionParams);

        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(-1, -2);
        listParams.topMargin = dp(8);
        page.addView(listContainer, listParams);

        TextView note = text("Catatan: proses ini memakai package manager Android melalui Shizuku. Work Profile harus sudah dibuat. Aplikasi dan datanya tetap terpisah; perintah ini tidak menyalin sesi/login dari profil pribadi.", 11, 0xff8190a8, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(20);
        page.addView(note, noteParams);

        setContentView(scroll);
    }

    private void checkShizuku() {
        if (!Shizuku.pingBinder()) {
            setStatus("Shizuku belum aktif. Buka aplikasi Shizuku, mulai layanan, lalu kembali ke Kerja bree.");
            return;
        }
        try {
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                setStatus("Shizuku aktif. Meminta izin akses shell…");
                Shizuku.requestPermission(REQUEST_SHIZUKU);
                return;
            }
            setStatus("Shizuku terhubung. Mencari Work Profile…");
            discoverProfileAndApps();
        } catch (Exception e) {
            setStatus("Gagal memeriksa izin Shizuku: " + e.getMessage());
        }
    }

    private void discoverProfileAndApps() {
        if (loading) return;
        loading = true;
        executor.execute(() -> {
            String output = runShell("cmd user list -v");
            int found = findManagedProfileId(output == null ? "" : output);
            if (found < 0) {
                output = runShell("pm list users");
                found = findManagedProfileId(output == null ? "" : output);
            }
            final int discoveredUserId = found;
            managedUserId = discoveredUserId;
            runOnUiThread(() -> {
                loading = false;
                if (isFinishing()) return;
                if (discoveredUserId < 0) {
                    setStatus("Work Profile belum ditemukan. Buat Work Profile terlebih dahulu dari dashboard Kerja bree. Jika profil sudah ada, perangkat mungkin tidak menampilkan tipe profil ke shell.");
                    listContainer.removeAllViews();
                } else {
                    setStatus("Work Profile ditemukan · User ID " + discoveredUserId + ". Pilih aplikasi untuk memasangnya.");
                    showApps();
                }
            });
        });
    }

    private int findManagedProfileId(String output) {
        String[] lines = output.split("\\r?\\n");
        int candidate = -1;
        int currentId = -1;
        boolean managedContext = false;
        Pattern userPattern = Pattern.compile("UserInfo\\{(\\d+):[^:}]*:([0-9a-fA-Fx]+)\\}");
        for (String raw : lines) {
            String line = raw.trim();
            Matcher m = userPattern.matcher(line);
            if (m.find()) {
                currentId = Integer.parseInt(m.group(1));
                String flagText = m.group(2).toLowerCase(Locale.ROOT).replace("0x", "");
                int flags = 0;
                try { flags = Integer.parseInt(flagText, 16); } catch (Exception ignored) {}
                managedContext = (flags & MANAGED_PROFILE_FLAG) != 0;
                if (managedContext) candidate = currentId;
            } else if (currentId >= 0 && (line.toLowerCase(Locale.ROOT).contains("profile.managed")
                    || line.toLowerCase(Locale.ROOT).contains("managed_profile"))) {
                candidate = currentId;
            }
        }
        return candidate;
    }

    private String runShell(String command) {
        java.lang.Process process = null;
        try {
            Method newProcess = Shizuku.class.getDeclaredMethod(
                "newProcess", String[].class, String[].class, String.class);
            newProcess.setAccessible(true);
            process = (java.lang.Process) newProcess.invoke(
                null, new Object[]{new String[]{"sh", "-c", command}, null, null});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder out = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) out.append(line).append('\n');
            BufferedReader error = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            while ((line = error.readLine()) != null) out.append(line).append('\n');
            int exitCode = process.waitFor();
            return out.toString() + "\n__EXIT_CODE__=" + exitCode;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        } finally {
            if (process != null) process.destroy();
        }
    }

    private void showApps() {
        listContainer.removeAllViews();
        Intent launcher = new Intent(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = pm.queryIntentActivities(launcher, 0);
        Collections.sort(apps, (a, b) -> String.CASE_INSENSITIVE_ORDER.compare(
            String.valueOf(a.loadLabel(pm)), String.valueOf(b.loadLabel(pm))));
        List<String> seen = new ArrayList<>();
        int count = 0;
        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName;
            if (getPackageName().equals(pkg) || seen.contains(pkg)) continue;
            seen.add(pkg);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(rounded(0xff142033, 16));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.topMargin = dp(8);
            listContainer.addView(card, cardParams);

            TextView name = text(String.valueOf(info.loadLabel(pm)), 14, Color.WHITE, true);
            card.addView(name);
            TextView packageName = text(pkg, 10, 0xff92a4c1, false);
            LinearLayout.LayoutParams pkgParams = new LinearLayout.LayoutParams(-1, -2);
            pkgParams.topMargin = dp(3);
            card.addView(packageName, pkgParams);

            Button clone = button("CLONE KE WORK PROFILE", () -> clonePackage(pkg, String.valueOf(info.loadLabel(pm))));
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dp(44));
            btnParams.topMargin = dp(9);
            card.addView(clone, btnParams);
            count++;
        }
        if (count == 0) {
            listContainer.addView(text("Tidak ada aplikasi launcher yang terdeteksi di profil ini.", 13, 0xffa9bad0, false));
        } else {
            setStatus("Menampilkan " + count + " aplikasi. Target Work Profile: user " + managedUserId + ".");
        }
    }

    private void clonePackage(String packageName, String label) {
        if (managedUserId < 0) {
            setStatus("Work Profile belum ditemukan.");
            return;
        }
        setStatus("Memasang " + label + " ke Work Profile…");
        executor.execute(() -> {
            String result = runShell("pm install-existing --user " + managedUserId + " " + shellQuote(packageName));
            boolean success = result != null && result.contains("__EXIT_CODE__=0");
            String detail = result == null ? "Tidak ada respons dari package manager." : result.trim();
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (success) {
                    setStatus(label + " berhasil diproses. Periksa ikon aplikasi di Work Profile.\n" + detail);
                } else {
                    setStatus("Gagal memasang " + label + ".\n" + detail);
                }
            });
        });
    }

    private String shellQuote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }

    private void setStatus(String value) {
        if (statusView != null) statusView.setText(value);
    }
}
