package com.example.test;

import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.led.AidlLed;
import com.topwise.cloudpos.data.LedCode;
import com.topwise.cloudpostest.R;

/**
 * Created by topwise on 18-1-23.
 */

public class LedActivity extends BaseTestActivity {
    private AidlLed iLed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.ledtest);
        super.onCreate(savedInstanceState);
        iLed = DeviceServiceManager.getInstance().getLed();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(iLed == null) {
            iLed = DeviceServiceManager.getInstance().getLed();
        }
    }

    public void redon(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_RED,true);
            showMessage(getString(R.string.led_red_on));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void redoff(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_RED,false);
            showMessage(getString(R.string.led_red_off));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void yellowon(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_YELLOW,true);
            showMessage(getString(R.string.led_yellow_on));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }


    public void yellowoff(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_YELLOW,false);
            showMessage(getString(R.string.led_yellow_off));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void greenon(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_GREEN,true);
            showMessage(getString(R.string.led_green_on));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }


    public void greenoff(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_GREEN,false);
            showMessage(getString(R.string.led_green_off));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void blueon(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_BLUE,true);
            showMessage(getString(R.string.led_blue_on));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void blueoff(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_BLUE,false);
            showMessage(getString(R.string.led_blue_off));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void allon(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_ALL,true);
            showMessage(getString(R.string.led_all_on));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void alloff(View v) {
        try {
            iLed.setLed(LedCode.OPER_LED_ALL,false);
            showMessage(getString(R.string.led_all_off));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
