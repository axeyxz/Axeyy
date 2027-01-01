package com.axey.doppelganger;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.UserHandle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    public static final String ACTION_INSTALL_EXISTING = "com.axey.doppelganger.INSTALL_EXISTING";
    public static final String EXTRA_PACKAGE_NAME = "package_name";
    private final int bg=Color.rgb(8,13,23), panel=Color.rgb(18,29,45), blue=Color.rgb(39,120,232);
    private final int white=Color.rgb(245,248,255), muted=Color.rgb(164,181,204);
    private LinearLayout list;
    private EditText search;
    private TextView count, profileTitle, profileDesc;
    private Button profileButton;
    private final List<AppEntry> apps=new ArrayList<>();
    private DevicePolicyManager dpm;
    private LauncherApps launcherApps;
    private ComponentName admin;

    private static class AppEntry {
        String name, packageName; Drawable icon;
        AppEntry(String n,String p,Drawable i){name=n;packageName=p;icon=i;}
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        dpm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);
        launcherApps=(LauncherApps)getSystemService(LAUNCHER_APPS_SERVICE);
        admin=new ComponentName(this,AxeyAdminReceiver.class);
        if (dpm!=null && !dpm.isProfileOwnerApp(getPackageName())) {
            getPackageManager().setComponentEnabledSetting(new ComponentName(this,ProfileCommandActivity.class),PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);
        }
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        buildScreen(); refreshProfileCard(); scanApps();
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout vertical(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}

    private void buildScreen(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
        LinearLayout root=vertical();root.setPadding(dp(20),dp(24),dp(20),dp(28));scroll.addView(root);setContentView(scroll);
        LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo=text("AX",20,white,true);logo.setGravity(Gravity.CENTER);logo.setBackground(shape(blue,15));brand.addView(logo,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout brandText=vertical();brandText.setPadding(dp(12),0,0,0);brandText.addView(text("AXEY",12,muted,true));brandText.addView(text("DOPPELGANGER",19,white,true));brand.addView(brandText,new LinearLayout.LayoutParams(0,-2,1));root.addView(brand);
        TextView headline=text("Your apps. Separate spaces.",23,white,true);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(28);root.addView(headline,hp);
        TextView sub=text("Buat ruang kerja Android agar aplikasi punya data dan sesi terpisah.",14,muted,false);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(7);root.addView(sub,sp);
        LinearLayout profile=vertical();profile.setPadding(dp(16),dp(15),dp(16),dp(15));profile.setBackground(shape(panel,18));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=dp(22);root.addView(profile,pp);
        profileTitle=text("WORK PROFILE",11,white,true);profile.addView(profileTitle);
        profileDesc=text("Memeriksa dukungan perangkat…",12,muted,false);LinearLayout.LayoutParams pd=new LinearLayout.LayoutParams(-1,-2);pd.topMargin=dp(8);profile.addView(profileDesc,pd);
        profileButton=new Button(this);profileButton.setAllCaps(false);profileButton.setTextColor(white);profileButton.setText("Create Work Profile");profileButton.setBackground(shape(blue,12));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(46));bp.topMargin=dp(13);profile.addView(profileButton,bp);profileButton.setOnClickListener(v->onProfileButton());
        LinearLayout section=new LinearLayout(this);section.setGravity(Gravity.CENTER_VERTICAL);section.addView(text("Installed applications",17,white,true),new LinearLayout.LayoutParams(0,-2,1));count=text("Scanning…",12,muted,false);section.addView(count);LinearLayout.LayoutParams secp=new LinearLayout.LayoutParams(-1,-2);secp.topMargin=dp(27);root.addView(section,secp);
        search=new EditText(this);search.setSingleLine(true);search.setTextColor(white);search.setHintTextColor(muted);search.setHint("Search installed apps");search.setTextSize(14);search.setPadding(dp(15),0,dp(15),0);search.setBackground(shape(panel,14));LinearLayout.LayoutParams searchp=new LinearLayout.LayoutParams(-1,dp(50));searchp.topMargin=dp(13);root.addView(search,searchp);
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int c){renderApps(s.toString());}public void afterTextChanged(android.text.Editable e){}});
        list=vertical();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);root.addView(list,lp);
        TextView foot=text("AXEY DOPPELGANGER  •  ANDROID WORK PROFILE",10,muted,true);foot.setGravity(Gravity.CENTER);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=dp(28);root.addView(foot,fp);
    }

    private UserHandle findManagedProfile(){
        if(launcherApps==null)return null;
        for(UserHandle user:launcherApps.getProfiles()){
            if(user.equals(android.os.Process.myUserHandle()))continue;
            try{launcherApps.getApplicationInfo(getPackageName(),0,user);return user;}catch(PackageManager.NameNotFoundException ignored){}
        }
        return null;
    }
    private void refreshProfileCard(){
        boolean owner=dpm!=null&&dpm.isProfileOwnerApp(getPackageName());UserHandle work=findManagedProfile();
        if(owner){profileTitle.setText("AXEY WORK PROFILE ACTIVE");profileDesc.setText("Axey sedang berjalan di ruang kerja terpisah. Aplikasi di sini memiliki data sendiri.");profileButton.setText("You are inside Work Profile");profileButton.setEnabled(false);}
        else if(work!=null){profileTitle.setText("WORK PROFILE READY");profileDesc.setText("Ruang kerja terdeteksi. Clone akan dipasang di profil Android terpisah.");profileButton.setText("Open Work Profile");profileButton.setEnabled(true);}
        else{boolean supported=getPackageManager().hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS);profileTitle.setText(supported?"WORK PROFILE NOT CREATED":"WORK PROFILE NOT SUPPORTED");profileDesc.setText(supported?"Axey akan meminta Android membuat profil kerja resmi. Tidak perlu akun Google baru.":"Perangkat ini tidak menyediakan fitur Android Managed Profile.");profileButton.setText("Create Work Profile");profileButton.setEnabled(supported);}
    }
    private void onProfileButton(){
        UserHandle work=findManagedProfile();if(work!=null){openWorkProfile(work);return;}
        if(!getPackageManager().hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)){Toast.makeText(this,"Perangkat tidak mendukung Android Work Profile.",Toast.LENGTH_LONG).show();return;}
        if(android.os.Build.VERSION.SDK_INT>=24&&!dpm.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)){Toast.makeText(this,"Android belum mengizinkan pembuatan profil. Periksa apakah profil kerja lain sudah ada.",Toast.LENGTH_LONG).show();return;}
        Intent intent=new Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE);intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,admin);
        if(intent.resolveActivity(getPackageManager())==null){Toast.makeText(this,"Wizard Work Profile Android tidak tersedia.",Toast.LENGTH_LONG).show();return;}
        try{startActivityForResult(intent,1001);}catch(Exception e){Toast.makeText(this,"Gagal memulai setup: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    private void openWorkProfile(UserHandle work){
        try{List<android.content.pm.LauncherActivityInfo> activities=launcherApps.getActivityList(getPackageName(),work);if(activities.isEmpty())throw new IllegalStateException("Axey belum tersedia di profil kerja.");launcherApps.startMainActivity(activities.get(0).getComponentName(),work,(Rect)null,(Bundle)null);}
        catch(Exception e){Toast.makeText(this,"Tidak bisa membuka profil kerja: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==1001){refreshProfileCard();if(resultCode==RESULT_OK){Toast.makeText(this,"Setup Work Profile selesai. Memeriksa ruang kerja…",Toast.LENGTH_LONG).show();UserHandle work=findManagedProfile();if(work!=null)openWorkProfile(work);}else Toast.makeText(this,"Setup Work Profile belum selesai.",Toast.LENGTH_LONG).show();}
    }
    private void scanApps(){
        apps.clear();PackageManager pm=getPackageManager();
        for(ApplicationInfo info:pm.getInstalledApplications(PackageManager.GET_META_DATA)){
            if(getPackageName().equals(info.packageName))continue;if(pm.getLaunchIntentForPackage(info.packageName)==null)continue;
            String name;try{name=pm.getApplicationLabel(info).toString();}catch(Exception e){name=info.packageName;}
            Drawable icon;try{icon=pm.getApplicationIcon(info);}catch(Exception e){icon=getDrawable(android.R.drawable.sym_def_app_icon);}
            apps.add(new AppEntry(name,info.packageName,icon));
        }
        Collections.sort(apps,new Comparator<AppEntry>(){public int compare(AppEntry a,AppEntry b){return a.name.compareToIgnoreCase(b.name);}});
        count.setText(apps.size()+" found");renderApps("");
    }
    private void renderApps(String query){
        if(list==null)return;list.removeAllViews();String q=query==null?"":query.trim().toLowerCase(Locale.ROOT);int shown=0;
        for(AppEntry app:apps){if(!app.name.toLowerCase(Locale.ROOT).contains(q)&&!app.packageName.toLowerCase(Locale.ROOT).contains(q))continue;list.addView(appCard(app));shown++;}
        if(shown==0){TextView empty=text("No matching apps found.",13,muted,false);empty.setPadding(dp(8),dp(20),dp(8),dp(20));list.addView(empty);}
    }
    private void cloneAndLaunch(AppEntry app,Button button){
        if(findManagedProfile()==null){Toast.makeText(this,"Buat Work Profile terlebih dahulu.",Toast.LENGTH_LONG).show();return;}
        Intent command=new Intent(ACTION_INSTALL_EXISTING);command.setPackage(getPackageName());command.putExtra(EXTRA_PACKAGE_NAME,app.packageName);
        try { startActivity(command); button.setText("Sent"); } catch(Exception e) { Toast.makeText(this,"Tidak bisa meneruskan perintah ke Work Profile: "+e.getMessage(),Toast.LENGTH_LONG).show(); }
    }
    private android.view.View appCard(AppEntry app){
        LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(13),dp(12),dp(13),dp(12));card.setBackground(shape(panel,17));
        ImageView icon=new ImageView(this);icon.setImageDrawable(app.icon);card.addView(icon,new LinearLayout.LayoutParams(dp(43),dp(43)));
        LinearLayout info=vertical();info.setPadding(dp(12),0,dp(8),0);info.addView(text(app.name,14,white,true));
        TextView pkg=text(app.packageName,10,muted,false);pkg.setMaxLines(1);pkg.setSingleLine(true);pkg.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(pkg);card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        Button clone=new Button(this);clone.setText(dpm.isProfileOwnerApp(getPackageName())?"Open":"Clone");clone.setAllCaps(false);clone.setTextSize(11);clone.setTextColor(white);clone.setPadding(dp(4),0,dp(4),0);clone.setMinWidth(dp(62));clone.setBackground(shape(blue,12));
        clone.setOnClickListener(v->{if(dpm.isProfileOwnerApp(getPackageName())){Intent launch=getPackageManager().getLaunchIntentForPackage(app.packageName);if(launch!=null)startActivity(launch);}else cloneAndLaunch(app,clone);});
        card.addView(clone,new LinearLayout.LayoutParams(dp(70),dp(40)));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(8);card.setLayoutParams(cp);return card;
    }
    @Override protected void onResume(){super.onResume();if(profileButton!=null)refreshProfileCard();}
}