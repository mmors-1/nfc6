package com.example.test;

import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.buzzer.AidlBuzzer;
import com.topwise.cloudpostest.R;

/**
 * Created by topwise on 18-1-23.
 */

public class BuzzerActivity extends BaseTestActivity {
    private AidlBuzzer iBeeper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.buzzertest);
        super.onCreate(savedInstanceState);
        iBeeper = DeviceServiceManager.getInstance().getBuzzer();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(iBeeper == null) {
            iBeeper = DeviceServiceManager.getInstance().getBuzzer();
        }
    }

    public void startbeep(View v) {
        try {
            iBeeper.beep(0,10000);
            showMessage(getString(R.string.buzzer_start));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void stopbeep(View v) {
        try {
            iBeeper.stopBeep();
            showMessage(getString(R.string.buzzer_stop));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
