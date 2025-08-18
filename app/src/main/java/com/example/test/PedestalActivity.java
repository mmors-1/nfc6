package com.example.test;

import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.pedestal.AidlPedestal;
import com.topwise.cloudpos.aidl.pedestal.AidlPedestalSerialManager;
import com.topwise.cloudpos.aidl.serialport.AidlSerialport;
import com.topwise.cloudpostest.R;

import java.util.List;

public class PedestalActivity extends BaseTestActivity {

    private AidlPedestal pedestal; //底座操作接口实例
    private AidlPedestalSerialManager serialManager; //底座串口管理对象
    List<String> strings = null;  //底座所有串口设备名列表
    AidlSerialport serialport = null; //底座串口设备操作对象
    private boolean isCoupled;// 底座是否在位

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.activity_pedestal);
        super.onCreate(savedInstanceState);
        pedestal = DeviceServiceManager.getInstance().getPedestal();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(pedestal == null) {
            pedestal = DeviceServiceManager.getInstance().getPedestal();
        }
    }

    /**
     * 判断POS机底座是否在位
     * @param v
     */
    public void isCoupled(View v) {
        try {
            if(true){//暂不支持
                showMessage(getString(R.string.no_support_for_pedestal_operation));
                isCoupled = false;
                return;
            }
            isCoupled = pedestal.isCoupled();
            if (isCoupled) {
                showMessage(getString(R.string.detects_the_bottom_of_the_seat));
            } else {
                showMessage(getString(R.string.detection_of_abnormalities));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage(getString(R.string.detection_exception));
        }
    }

    /**
     * 获取底座串口管理对象
     * @param v
     */
    public void setPrintGray(View v) {
        try {
            if(isCoupled){
                serialManager = (AidlPedestalSerialManager) pedestal.getSerialManager();
                if (serialManager instanceof AidlPedestalSerialManager) {
                    showMessage("获取底座管理对象成功："+ serialManager);
                } else {
                    showMessage("获取底座管理对象失败");
                    return;
                }
            } else{
                return;
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage("获取底座串口管理对象异常");
        }
    }

    /**
     * 获取底座串口数目
     * @param v
     */
    public void getCount(View v) {
        try {
            int count = 0;
            if(serialManager !=null){
                count = serialManager.getCount();
            }else{
                showMessage("串口管理对象为空");
                return;
            }
            showMessage("底座串口数目为："+count);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage("获取底座串口数目异常");
        }
    }

    /**
     * 枚举底座串口设备
     * @param v
     */
    public void enumSerialports(View v) {
        try {
            if(serialManager !=null){
               strings = serialManager.enumSerialports();
            }else{
                showMessage("串口管理对象为空");
                return;
            }
            if(strings !=null){
                showMessage("底座串口列表："+ strings.toArray());
            } else {
                showMessage("底座串口列表为空");
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage("获取底座串口数目异常");
        }
    }

    /**
     * 获取底座串口设备操作对象
     * @param v
     */
    public void getSerialport(View v) {
        try {
            List<String> strings = null;
            if(serialManager !=null){
                serialport = (AidlSerialport) serialManager.getSerialport(strings.get(0));
            }else{
                showMessage("串口管理对象为空");
                return;
            }
            if(serialport !=null){
                showMessage("底座串口设备操作对象："+ serialport);
            } else {
                showMessage("底座串口设备操作对象为空");
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage("获取底座串口数目异常");
        }
    }

}
