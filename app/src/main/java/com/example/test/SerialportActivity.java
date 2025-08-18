package com.example.test;

import android.app.Dialog;
import android.os.Bundle;
import android.os.RemoteException;
import android.os.SystemClock;
import android.view.View;
import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.serialport.AidlSerialport;
import com.topwise.cloudpos.data.SerialportConstant;
import com.topwise.cloudpostest.R;

/**
 * 串口设备测试
 * 
 * @author Administrator
 * 
 */
public class SerialportActivity extends BaseTestActivity {

	/** UI */
	private final Dialog dialog = null; // dialog
	
	private AidlSerialport serialport = null;		//serial
	
	private static boolean isSerialPortOpen = false;
	private int mPort =  SerialportConstant.PORT_ONE;
	private  boolean bStopRead ;

	/** bunderate */  //1 sp 2 xn
	private final String[] validBunderate = new String[] { "115200", "38400",
			"19200", "9600", "4800", "2400", "1200", "300" };

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.setContentView(R.layout.serialporttest);
		super.onCreate(savedInstanceState);
		mPort =  SerialportConstant.PORT_ONE;
		serialport = DeviceServiceManager.getInstance().getSerialPort(SerialportConstant.PORT_ONE);
	}

    @Override
    protected void onRestart() {
        super.onRestart();
        if(serialport == null) {
            serialport = DeviceServiceManager.getInstance().getSerialPort(SerialportConstant.PORT_ONE);
        }
    }

    /**
	 * open serialport
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-9 上午10:10:13
	 */
	public void open(View v){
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
			boolean initResult = serialport.init(115200, (byte)0x08, (byte)0x00, (byte)0x00);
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

		try {
			byte[] data = serialport.readData(60000);
			if (null != data && data.length > 0) {
				showMessage(getResources().getString(R.string.port_data_read_success) + HexUtil.bcd2str(data));
			} else {
				showMessage(getResources().getString(R.string.port_data_read_fail));
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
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

	public void loopCloseOpen(View v) {
		showMessage(getResString(R.string.model_not_support));
		return;
	}

	@Override
	public void onDestroy(){
		close(null);
		super.onDestroy();
	}
}
