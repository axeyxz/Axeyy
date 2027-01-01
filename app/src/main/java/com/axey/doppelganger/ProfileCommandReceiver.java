package com.axey.doppelganger;

import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class ProfileCommandReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent intent) {
        if (!MainActivity.ACTION_INSTALL_EXISTING.equals(intent.getAction())) return;
        DevicePolicyManager dpm=(DevicePolicyManager)context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if (dpm==null || !dpm.isProfileOwnerApp(context.getPackageName())) return;
        String packageName=intent.getStringExtra(MainActivity.EXTRA_PACKAGE_NAME);
        if (packageName==null || packageName.trim().isEmpty() || packageName.equals(context.getPackageName())) return;
        try {
            ComponentName admin=new ComponentName(context,AxeyAdminReceiver.class);
            boolean installed=dpm.installExistingPackage(admin,packageName);
            if (!installed) throw new IllegalStateException("Android tidak dapat memasang aplikasi ini ke profil kerja.");
            Intent launch=context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch==null) throw new IllegalStateException("Aplikasi terpasang tetapi tidak memiliki halaman utama.");
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(launch);
        } catch (Exception e) {
            Log.e("AxeyDoppelganger","Install ke Work Profile gagal: "+packageName,e);
            Toast.makeText(context,"Gagal memasang di Work Profile: "+e.getMessage(),Toast.LENGTH_LONG).show();
        }
    }
}