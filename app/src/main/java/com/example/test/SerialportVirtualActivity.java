package com.example.test;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.topwise.cloudpos.aidl.serialport.AidlSerialport;
import com.topwise.cloudpos.data.SerialportConstant;
import com.topwise.cloudpostest.R;

/**
 * 创建日期：2021/6/24 on 15:13
 * 描述:
 * 作者:wangweicheng
 */
public class SerialportVirtualActivity extends BaseTestActivity {

    /** UI */
    private final Dialog dialog = null; // dialog

    private AidlSerialport serialport = null;		//serial

    private static boolean isSerialPortOpen = false;
    private int mPort =  SerialportConstant.PORT_TWO;
    private boolean bStopRead;

    /** bunderate */  //1 sp 2 xn
    private final String[] validBunderate = new String[] { "115200", "38400",
            "19200", "9600", "4800", "2400", "1200", "300" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.serialporttest);
        super.onCreate(savedInstanceState);
        mPort =  SerialportConstant.PORT_TWO;
        serialport = DeviceServiceManager.getInstance().getSerialPort(SerialportConstant.PORT_TWO);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(serialport == null) {
            serialport = DeviceServiceManager.getInstance().getSerialPort(SerialportConstant.PORT_TWO);
        }
    }

    /**
     * open serialport
     * @param v
     * @createtor：Administrator
     * @date:2015-8-9 上午10:10:13
     */
    public void open(View v){
        if(isSerialPortOpen)
            return;
        try {
            boolean openResult = serialport.open();
            if(openResult) {
                isSerialPortOpen = true;
                showMessage(getResources().getString(R.string.port_open_success));
            } else {
                showMessage(getResources().getString(R.string.port_open_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage(getResources().getString(R.string.port_open_fail));
        }
    }

    /**
     * init data
     * @param v
     * @createtor：Administrator
     * @date:2015-8-9 上午10:10:23
     */
    public void init(View v){
        try {
            boolean initResult = serialport.init(115200, (byte)0x00, (byte)0x00, (byte)0x00);
            if(initResult) {
                showMessage(getResources().getString(R.string.port_data_initialize_success));
            } else {
                showMessage(getResources().getString(R.string.port_data_initialize_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage(getResources().getString(R.string.port_data_initialize_fail));
        }
    }

    /**
     * send data
     * @param v
     * @createtor：Administrator
     * @date:2015-8-9 上午10:10:32
     */
    public void sendData(View v){
        if(!isSerialPortOpen){
            showMessage(getResources().getString(R.string.port_not_open));
            return;
        }
        String str = "F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533";
        try {
            boolean flag = serialport.sendData(HexUtil.hexStringToByte(str), 60000);
            if(flag){
                showMessage(getResources().getString(R.string.port_data_send_sussess));
            }else{
                showMessage(getResources().getString(R.string.port_data_send_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * receive data
     * @param v
     * @createtor：Administrator
     * @date:2015-8-9 上午10:10:41
     */
    public void receiveData(View v){
        if(!isSerialPortOpen){
            showMessage(getResources().getString(R.string.port_not_open));
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                bStopRead = false;
                long beginTimeMs = System.currentTimeMillis();
                while (!bStopRead){
                    long nowTimeMs = System.currentTimeMillis();
                    if((nowTimeMs-beginTimeMs)>30*1000){
                        showMessage("TimeOut" );
                        break;
                    }
                    try {
                        byte[] data = serialport.readData(0);
                        if (null != data && data.length > 0) {
                            showMessage(getResources().getString(R.string.port_data_read_success) + HexUtil.bcd2str(data));
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    SystemClock.sleep(50);
                }
            }
        }).start();
    }

    /**
     * close serialport
     * @param v
     * @createtor：Administrator
     * @date:2015-8-9 上午10:10:57
     */
    public void close(View v){
        try {
            boolean flag = serialport.close();
            if(flag){
                isSerialPortOpen = false;
                showMessage(getResources().getString(R.string.port_close_success));
            }else{
                showMessage(getResources().getString(R.string.port_close_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void loopCloseOpen(View v){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        final EditText etTimes = new EditText(this);
        final EditText etStartInterval = new EditText(this);
        final EditText etEndInterval = new EditText(this);
        etTimes.setInputType(InputType.TYPE_CLASS_NUMBER);
        etTimes.setHint(R.string.vp_loop_times_message);
        etTimes.setText("20");
        etStartInterval.setInputType(InputType.TYPE_CLASS_NUMBER);
        etStartInterval.setHint(R.string.vp_loop_start_interval_message);
        etStartInterval.setText("200");
        etEndInterval.setInputType(InputType.TYPE_CLASS_NUMBER);
        etEndInterval.setHint(R.string.vp_loop_end_interval_message);
        etEndInterval.setText("200");
        ll.addView(etTimes);
        ll.addView(etStartInterval);
        ll.addView(etEndInterval);
        builder.setTitle(R.string.loop_test_title);
        builder.setView(ll);
        builder.setPositiveButton(getResString(R.string.determine), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                showProgressDialog(SerialportVirtualActivity.this);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        if (!etTimes.getText().toString().equals("") || !etStartInterval.getText().toString().equals("")
                                || !etEndInterval.getText().toString().equals("")) {
                            int times = Integer.parseInt(etTimes.getText().toString());
                            int startInterval = Integer.parseInt(etStartInterval.getText().toString());
                            int endInterval = Integer.parseInt(etEndInterval.getText().toString());
                            closeAndOpen(times, startInterval, endInterval);
                        }
                    }
                }).start();
            }
        })
                .setNegativeButton(getResString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
        Dialog dialog = builder.create();
        dialog.show();
    }


    public void closeAndOpen(int times, int startInterval, int endInterval){
        for (int i = 0; i < times; i++) {
            try {
                Thread.sleep(startInterval);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            try {
                serialport.close();
                try {
                    Thread.sleep(endInterval);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                serialport.open();
                showMessage(getString(R.string.times) + (i+1));
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        dropProgressbar();
        showMessage(getResources().getString(R.string.operation_done));
    }

    @Override
    public void onDestroy(){
        if(isSerialPortOpen) {
            close(null);
        }
        super.onDestroy();
    }
}
