package com.example.test;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;

import com.topwise.cloudpos.aidl.printer.AidlPrinter;
import com.topwise.cloudpos.aidl.printer.PrintCuttingMode;
import com.topwise.cloudpostest.R;

public class Z1018InterfaceActivity extends BaseTestActivity {

    AidlPrinter aidlPrinter;
    Sensor mProximity;
    SensorManager mSensorManager;
    boolean isRegister = false;
    Switch aSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.activity_z1018_interface);
        super.onCreate(savedInstanceState);
        aidlPrinter = DeviceServiceManager.getInstance().getPrintManager();
        mSensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        aSwitch = findViewById(R.id.btn_proximity_sensor);
        aSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    mSensorManager.registerListener(listener, mProximity,SensorManager.SENSOR_DELAY_NORMAL);
                } else {
                    mSensorManager.unregisterListener(listener);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if(isRegister) {
            mSensorManager.unregisterListener(listener,mProximity);
        }
    }

    public void printerCutting(View view) {
        try {
            int result = aidlPrinter.cuttingPaper(PrintCuttingMode.CUTTING_MODE_HALT);
            if(result == 0) {
                showMessage("success");
            } else {
                showMessage("fail");
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void getPrinterCoverState(View view) {
        try {
            if(aidlPrinter.isPosPrinterCoverOpen()) {
                showMessage("cover open");
            } else {
                showMessage("cover no open");
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void proximitySensor(View view) {
        if(isRegister) {
            showMessage("Please do not duplicate registration");
            return;
        }
        if(mSensorManager.registerListener(listener, mProximity,SensorManager.SENSOR_DELAY_NORMAL)) {
            isRegister = true;
        }
    }

    private SensorEventListener listener = new SensorEventListener() {

        @Override
        public void onSensorChanged(SensorEvent event) {
            // TODO Auto-generated method stub
            float[] values = event.values;
            float dis = values[0];
            showMessage("values : " + dis);
        }
        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
            // TODO Auto-generated method stub
        }
    };
}
