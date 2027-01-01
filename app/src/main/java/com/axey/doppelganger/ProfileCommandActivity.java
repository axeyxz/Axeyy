package com.axey.doppelganger;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

public class ProfileCommandActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        DevicePolicyManager dpm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);
        if (dpm==null || !dpm.isProfileOwnerApp(getPackageName())) { finish(); return; }
        String packageName=getIntent().getStringExtra(MainActivity.EXTRA_PACKAGE_NAME);
        if (packageName==null || packageName.trim().isEmpty() || packageName.equals(getPackageName())) { finish(); return; }
        try {
            ComponentName admin=new ComponentName(this,AxeyAdminReceiver.class);
            boolean installed=dpm.installExistingPackage(admin,packageName);
            if (!installed) throw new IllegalStateException("Android tidak dapat memasang aplikasi ini ke profil kerja.");
            Intent launch=getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch==null) throw new IllegalStateException("Aplikasi terpasang tetapi tidak memiliki halaman utama.");
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        } catch(Exception e) {
            Log.e("AxeyDoppelganger","Install ke Work Profile gagal: "+packageName,e);
            Toast.makeText(this,"Gagal memasang di Work Profile: "+e.getMessage(),Toast.LENGTH_LONG).show();
        }
        finish();
    }
}