package com.axey.doppelganger;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;
import android.widget.Toast;

public class AxeyAdminReceiver extends DeviceAdminReceiver {
    @Override public void onProfileProvisioningComplete(Context context, Intent intent) {
        super.onProfileProvisioningComplete(context,intent);
        DevicePolicyManager dpm=(DevicePolicyManager)context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin=new ComponentName(context,AxeyAdminReceiver.class);
        try {
            dpm.setProfileEnabled(admin);
            IntentFilter commands=new IntentFilter(MainActivity.ACTION_INSTALL_EXISTING);
            dpm.addCrossProfileIntentFilter(admin,commands,DevicePolicyManager.FLAG_MANAGED_CAN_ACCESS_PARENT);
            Toast.makeText(context,"Axey Work Profile siap digunakan.",Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e("AxeyDoppelganger","Gagal menyiapkan profil kerja",e);
        }
    }
}