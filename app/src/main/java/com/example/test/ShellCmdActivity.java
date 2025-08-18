package com.example.test;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.shellmonitor.AidlShellMonitor;
import com.topwise.cloudpostest.R;

public class ShellCmdActivity extends BaseTestActivity {
	private AidlShellMonitor shellMonitorInf=null;
	
	Button butExe=null;
	EditText editCmd=null;
	private EditText et_one;
	private EditText et_two;
	private EditText et_three;
	Button btnCipherHardware, btnPlainHardware;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		setContentView(R.layout.shell_cmd);
		super.onCreate(savedInstanceState);
		shellMonitorInf = DeviceServiceManager.getInstance().getShellMonitor();
		btnCipherHardware = findViewById(R.id.btn_hardware_cipher);
		btnPlainHardware = findViewById(R.id.btn_hardware_plain);
		if (Build.DISPLAY.contains("Z1018")) {
			btnPlainHardware.setVisibility(View.GONE);
			btnCipherHardware.setVisibility(View.GONE);
		}
	}

    @Override
    protected void onRestart() {
        super.onRestart();
        if(shellMonitorInf == null) {
            shellMonitorInf = DeviceServiceManager.getInstance().getShellMonitor();
        }
    }

	/**
	 * 执行shell命令
	 * @param v
     */
	public void exeShellcmd(View v){
		AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				String cmdshell = et_one.getText().toString().isEmpty()? "":et_one.getText().toString();

				try {
					boolean result = shellMonitorInf.executeCmd(cmdshell);
					if (result) {
						showToast(getString(R.string.exe_success));
					}else {
						showToast(getString(R.string.exe_failed));
					}
				} catch (RemoteException e) {
					showToast(getString(R.string.exe_exception));
					e.printStackTrace();
				}
			}
		});
		et_one.setHint(getString(R.string.input_shell_cmd));
		et_two.setVisibility(View.GONE);
		et_three.setVisibility(View.GONE);
		mBuilder.show();
	}

	/**
	 * 获取root命令指纹签名
	 * @param v
	 */
	public void getRootAuth(View v){
		AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				String cmdshell = et_one.getText().toString().isEmpty()? "":et_one.getText().toString();

				try {
					shellMonitorInf.getRootAuth(cmdshell);
				} catch (RemoteException e) {
					e.printStackTrace();
				}
			}
		});
		et_one.setHint(getString(R.string.input_root_cmd));
		et_two.setVisibility(View.GONE);
		et_three.setVisibility(View.GONE);
		mBuilder.show();
	}

	/**
	 * 执⾏root命令
	 * @param v
	 */
	public void executeRootCMD(View v){
		AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				String cmdshell = et_one.getText().toString().isEmpty()? "":et_one.getText().toString();

				try {
					boolean result = shellMonitorInf.executeRootCMD(cmdshell,"","");
					if (result) {
						showToast(getString(R.string.exe_success));
					} else {
						showToast(getString(R.string.exe_failed));
					}
				} catch (RemoteException e) {
					showToast(getString(R.string.exe_exception));
					e.printStackTrace();
				}
			}
		});
		et_one.setHint(getString(R.string.input_root_cmd));
		et_two.setVisibility(View.GONE);
		et_three.setVisibility(View.GONE);
		mBuilder.show();
	}


	/**
	 * 恢复出厂设置
	 * @param v
	 */
	public void recovery(View v){
		AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
				.setTitle(getString(R.string.revovery))
						.setMessage(getString(R.string.confirm_revovery))
						.setNegativeButton(getString(R.string.cancel), null)
						.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						try {
							shellMonitorInf.recovery();
						} catch (RemoteException e) {
							e.printStackTrace();
						}
					}
				});
		dialog.show();
	}

	/**
	 * 是否支持回复出厂设置
	 * @param v
	 */
	public void canRecovery(View v){
		try {
			boolean b = shellMonitorInf.canRecovery();
			if(b){
				showMessage(getString(R.string.support_revovery));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 获取终端银联标准的硬件序列号明⽂
	 * @param v
	 */
	public void getHardwareSNPlaintext(View v){
		try {
			String hardwareSNPlaintext = shellMonitorInf.getHardwareSNPlaintext();
			if(hardwareSNPlaintext !=null && !hardwareSNPlaintext.isEmpty()){
				showMessage(getString(R.string.hardware_serial_number)+hardwareSNPlaintext);
			} else {
				showMessage(getString(R.string.hardware_serial_number)+" is null !");
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 获取终端银联标准的硬件序列号密文
	 * @param v
	 */
	public void getHardwareSNCiphertext(View v){
		try {
			byte[] b = {0x02,0x03,0x09,0x01,0x05,0x01};
			byte[] hardwareSNCiphertext = shellMonitorInf.getHardwareSNCiphertext(b);
			Log.d("theonly","hardwareSNCiphertext = "+HexUtil.bcd2str(hardwareSNCiphertext));
			if(hardwareSNCiphertext !=null){
				showMessage(getString(R.string.hardware_serial_number_ciphertext)+ HexUtil.bcd2str(hardwareSNCiphertext));
			} else {
				showMessage(getString(R.string.hardware_serial_number_ciphertext)+ " is null !");
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}



	/**
	 * 初始化输入弹框
	 * @param listener
	 * @return
	 */
	private AlertDialog.Builder initDialog(DialogInterface.OnClickListener listener) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this,R.style.MyDialog);

		View view = getLayoutInflater().inflate(
				R.layout.dialog_cpu_card_layout, null, false);

		et_one = view.findViewById(R.id.et_one);
		et_two = view.findViewById(R.id.et_two);
		et_three = view.findViewById(R.id.et_three);

		builder.setTitle(getString(R.string.system_notes)).setView(view).setNegativeButton(getString(R.string.cancel), null)
				.setPositiveButton(getString(R.string.ok), listener);

		return builder;
	}

	private void showToast(String str){
		android.widget.Toast.makeText(this, str, Toast.LENGTH_SHORT).show();
	}
}
