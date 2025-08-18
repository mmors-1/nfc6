package com.example.test;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.RemoteException;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.topwise.cloudpos.aidl.pm.InstallFailErrorCode;
import com.topwise.cloudpostest.R;
import com.topwise.cloudpos.aidl.pm.AidlPM;

import java.io.File;
import java.util.regex.Pattern;

// zhongfeiyu add pm by 2022.1.8
public class PmActivity extends BaseTestActivity {

    private static final String TAG = "PmActivityTag";
    private AidlPM pm;
    private String appPackageName = null;
    private final String appAbsPath = "/sdcard/app-debug.apk";
    public EditText mEditText;
    public LinearLayout mllInputEdits;

    private final Runnable runnableInstall = new Runnable() {
        @Override
        public void run() {
            try {
                if (pm.silentInstallKeepUserdata(appAbsPath)) {
                    showMessage(getResources().getString(R.string.system_install_success));
                }
                else{
                    showMessage(getResources().getString(R.string.system_install_fail));
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    };
    private Thread rInstall = new Thread(runnableInstall);

    private final Runnable runnableUninstall = new Runnable() {
        @Override
        public void run() {
            try {
                if (pm.silentUninstall(getTheAppPackageName(appAbsPath))){
                    showMessage(getResources().getString(R.string.system_uninstall_success));
                }
                else {
                    showMessage(getResources().getString(R.string.system_uninstall_fail));
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    };
    private Thread rUninstall = new Thread(runnableUninstall);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.pmtest);
        super.onCreate(savedInstanceState);
        pm = DeviceServiceManager.getInstance().getPm();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(pm == null) {
            pm = DeviceServiceManager.getInstance().getPm();
        }
    }

    public void installAppSilently(View view){
        if (!rInstall.isAlive()){
            rInstall = new Thread(runnableInstall);
            rInstall.start();
        }else {
            showMessage(getResources().getString(R.string.system_installing));
        }
    }

    public void uninstallAppSilently(View view){
        if (!rUninstall.isAlive()){
            rUninstall = new Thread(runnableUninstall);
            rUninstall.start();
        }else {
            showMessage(getResources().getString(R.string.system_uninstalling));
        }
    }

    public void smartPatchUpdate(View v) {
        String filePath = saveFile2StoragePub(this, "UnionPay-V1--TopPay_T1_1.3.6.patch");
        Log.d(TAG, "filePath: " + filePath);
        if ("".equals(filePath)) {
            showMessage("Patch file doesn't exist");
            return;
        }
        showProgressDialog(this);
        final String packageName = "com.topwise.unionpay";
        final String oldMD5 = "331F8073B49442AFCD79C9315A6F12A0";
        final String newMD5 = "C2C18B662E9F71ACDC663771A623D446";
        final String filePath1 = filePath;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (Build.VERSION.SDK_INT == Build.VERSION_CODES.N) {
                        showMessage("Not support");
                        dropProgressbar();
                        return;
                    }
                    int ret = pm.smartUpdateApp(packageName, filePath1, oldMD5, newMD5);
                    if (ret == 0) {
                        showMessage("Update Success");
                    } else if (ret == InstallFailErrorCode.INSTALL_FAILED_SMART_UPDATE_PATCH){
                        showMessage("Update failed,patch file not match");
                    } else if (ret == InstallFailErrorCode.INSTALL_FAILED_SMART_UPDATE_CHECK_MD5){
                        showMessage("Update failed,wrong MD5");
                    } else if (ret == InstallFailErrorCode.INSTALL_FAILED_SMART_UPDATE_PACKAGE_NAME_NO_EXIST){
                        showMessage("Update failed,package not exist");
                    } else if (ret == InstallFailErrorCode.INSTALL_FAILED_SMART_UPDATE_PARAMETER){
                        showMessage("Update failed,wrong parameter");
                    } else {
                        showMessage("Update failed,other error");
                    }
                    dropProgressbar();
                }catch (Exception e) {
                    e.printStackTrace();
                    dropProgressbar();
                }
            }
        }).start();
    }

    public String getTheAppPackageName(String appPath){
        PackageManager pm = this.getPackageManager();
        PackageInfo pkgInfo = pm.getPackageArchiveInfo(appPath,PackageManager.GET_ACTIVITIES);
        if (pkgInfo != null) {
            ApplicationInfo appInfo = pkgInfo.applicationInfo;
            appInfo.sourceDir = appPath;
            appInfo.publicSourceDir = appPath;
            appPackageName = appInfo.packageName;
        }
        return appPackageName;
    }

    public void enableIpWhitelist(View view) {
        Log.d(TAG, "enableIpWhitelist");
        try {
            pm.enableIpWhitelist(true);
            showMessage("enable IpWhitelist");
        }catch (Exception e){
        }
    }

    public void disableIpWhitelist(View view){
        Log.d(TAG, "disableIpWhitelist");
        try {
            pm.enableIpWhitelist(false);
            showMessage("disable IpWhitelist");
        }catch (Exception e){
        }
    }

    private static final Pattern IPV4_PATTERN = Pattern.compile("^(25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)(\\.(25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)){3}$");
    private static boolean isIPv4Address(final String input) {
        try {
            return IPV4_PATTERN.matcher(input).matches();
        } catch (Exception ee) {
            // TODO Auto-generated catch block
            ee.printStackTrace();
            return false;
        }
    }

    public void addIpToIpWhitelist(View view){
        Log.d(TAG, "addIpToIpWhitelist");
        try {
            AlertDialog.Builder builder = initDialog("add IP to whitelist",
                    "", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String inputString = mEditText.getText().toString().isEmpty() ? "" : mEditText.getText().toString();
                            Log.d(TAG,"inputString=[" + inputString + "]");
                            try {
                                if (!TextUtils.isEmpty(inputString)){
                                    if (isIPv4Address(inputString)){
                                        pm.addIpToIpWhitelist(inputString);
                                        showMessage("add " + inputString + " to whitelist");
                                    }else{
                                        showMessage(inputString + " is not in the correct IP format");
                                    }
                                }else{
                                    showMessage("Input IP is null");
                                }
                            } catch (RemoteException ee) {
                                showMessage(ee.toString());
                                ee.printStackTrace();
                            }
                        }
                    });
            builder.setCancelable(false);
            builder.show();
        }catch (Exception e){
        }
    }

    public void deleteIpFromIpWhitelist(View view){
        Log.d(TAG, "deleteIpFromIpWhitelist");
        try {
            AlertDialog.Builder builder = initDialog("delete IP from whitelist",
                    "", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String inputString = mEditText.getText().toString().isEmpty() ? "" : mEditText.getText().toString();
                            Log.d(TAG,"inputString=[" + inputString + "]");
                            try {
                                if (!TextUtils.isEmpty(inputString)){
                                    if (isIPv4Address(inputString)){
                                        pm.deleteIpFromIpWhitelist(inputString);
                                        showMessage("delete " + inputString + " from whitelist");
                                    }else{
                                        showMessage(inputString + " is not in the correct IP format");
                                    }
                                }else{
                                    showMessage("Input IP is null");
                                }
                            } catch (RemoteException ee) {
                                showMessage(ee.toString());
                                ee.printStackTrace();
                            }
                        }
                    });
            builder.setCancelable(false);
            builder.show();
        }catch (Exception e){
        }
    }

    public void getIpWhitelist(View view){
        Log.d(TAG, "getIpWhitelist");
        try {
            String result = pm.getIpWhitelist();
            if (!TextUtils.isEmpty(result)){
                showMessage("IpWhitelist is " + result);
            }else{
                showMessage("IpWhitelist is null");
            }
        }catch (Exception e){
        }
    }

    public AlertDialog.Builder initDialog(String title, String hint, DialogInterface.OnClickListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(
                R.layout.dialog_input_money_layout, null, false);
        mEditText = (EditText) view.findViewById(R.id.money);
        mllInputEdits = (LinearLayout) view.findViewById(R.id.ll_input_edits);
        mEditText.setHint(hint);
        builder.setTitle(title).setView(view).setNegativeButton("cancel", null)
                .setPositiveButton("ok", listener);
        return builder;
    }

}
