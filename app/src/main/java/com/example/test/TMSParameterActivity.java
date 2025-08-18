package com.example.test;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.TextUtils;
import android.view.View;

import com.topwise.cloudpos.aidl.cpucard.AidlCPUCard;
import com.topwise.cloudpos.aidl.iccard.AidlICCard;
import com.topwise.cloudpos.aidl.tm.AidlTM;
import com.topwise.cloudpos.aidl.tm.AidlTMListener;
import com.topwise.cloudpos.data.CPUCard;
import com.topwise.cloudpostest.R;

public class TMSParameterActivity extends BaseTestActivity {

    private AidlTM aidlTM = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.activity_tms_paramter);
        super.onCreate(savedInstanceState);
        aidlTM = DeviceServiceManager.getInstance().getAidlTM();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(aidlTM == null) {
            aidlTM = DeviceServiceManager.getInstance().getAidlTM();
        }
    }


    public void getAppList(View v){
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                aidlTM.getTMSAppList(new AidlTMListener.Stub() {
                    @Override
                    public void onResult(String s) throws RemoteException {
                        showMessage(s);
                    }

                    @Override
                    public void onError(String s) throws RemoteException {
                        showMessage("onError");
                    }

                    @Override
                    public void onTimeOut() throws RemoteException {
                        showMessage("onTimeOut");
                    }
                },30000);
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void getParamter(View v) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                aidlTM.getTMSParameter(new AidlTMListener.Stub() {
                    @Override
                    public void onResult(String s) throws RemoteException {
                        showMessage(s);
                    }

                    @Override
                    public void onError(String s) throws RemoteException {
                        showMessage("onError");
                    }

                    @Override
                    public void onTimeOut() throws RemoteException {
                        showMessage("onTimeOut");
                    }
                },30000);
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
