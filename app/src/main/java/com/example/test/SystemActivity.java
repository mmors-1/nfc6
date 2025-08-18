package com.example.test;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.RemoteException;
import android.os.SystemClock;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.InputType;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.FusedLocationProviderApi;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.topwise.cloudpos.aidl.system.AidlPosKeyListener;
import com.topwise.cloudpos.aidl.system.AidlSystem;
import com.topwise.cloudpos.aidl.system.ApnInfo;
import com.topwise.cloudpos.aidl.system.ApnInfoExt;
import com.topwise.cloudpos.aidl.system.InstallAppObserver;
import com.topwise.cloudpos.aidl.system.UninstallAppObserver;
import com.topwise.cloudpos.data.SystemConstant;
import com.topwise.cloudpostest.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


public class SystemActivity extends BaseTestActivity {
	private static final String TAG = SystemActivity.class.getSimpleName();
	private static final String BOOT_LOGO_NAME = "logo720x1280.bmp";
	private static final String BOOT_LOGO_NAME_320x480 = "logo320x480.bmp";
	private static final String BOOT_LOGO_NAME_480x800 = "logo480x800.bmp";
	private static final String BOOT_LOGO_NAME_720x1600 = "logo720x1600.bmp";
	private static final String BOOT_ANIMATION_NAME = "bootanimation.zip";
	private static final String BOOT_LOGO_PATH = "/sdcard/test.bmp";
	private static final String BOOT_ANIMATION_PATH = "/sdcard/bootanimation.zip";
	private static final String CRT_FILE_PATH = "/sdcard/test.crt";
	private int crtType;
	private AidlSystem systemInf = null;
	private String cardNoProp;//双卡属性
	private static final String SINGCARD = "ss";
	private static final String DOUBLECARD1 = "dsds";
	private static final String DOUBLECARD2 = "dsda";
	private DisplayMetrics dm;
	private LocationManager locationManager;
	private GoogleApiClient googleApiClient;
	private Location location;
	private FusedLocationProviderApi fusedLocationProviderApi;
	private int finalChooseWhich;
	private boolean isExternalFile;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		setContentView(R.layout.system_activity);
		super.onCreate(savedInstanceState);
		systemInf = DeviceServiceManager.getInstance().getSystemManager();
		cardNoProp = MainActivity.getProp(getApplicationContext(), "persist.radio.multisim.config");
		dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getRealMetrics(dm);
		if (Build.DISPLAY.contains("1018")) {
			findViewById(R.id.btn_driver_version).setVisibility(View.GONE);
		}
	}

	public String getScreenLogoSize() {
		if (dm == null) {
			Log.d(TAG, "getScreenLogoSize");
			return BOOT_LOGO_NAME;
		}
		if (dm.widthPixels == 320 && dm.heightPixels == 480) {
			return BOOT_LOGO_NAME_320x480;
		}
		if (dm.widthPixels == 480 && dm.heightPixels == 800) {
			return BOOT_LOGO_NAME_480x800;
		}
		if (dm.widthPixels == 720 && dm.heightPixels == 1600) {
			return BOOT_LOGO_NAME_720x1600;
		}
		if (dm.widthPixels == 720 && dm.heightPixels == 1280) {
			return BOOT_LOGO_NAME;
		}
		return "-1";
	}

	@Override
	protected void onRestart() {
		super.onRestart();
		if (systemInf == null) {
			systemInf = DeviceServiceManager.getInstance().getSystemManager();
		}
	}

	/**
	 * get terminal serial number
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:16:41
	 */
	public void getTerminalSn(View v) {
		try {
			String terminalSn = systemInf.getSerialNo();
			showMessage(getResources().getString(R.string.system_read_sn) + (TextUtils.isEmpty(terminalSn) ? "null" : terminalSn));
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_read_sn_error));
		}
	}

	/**
	 * Silent installation  APP
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:19:18
	 */
	public void installAppBack(View v) {
		try {
			systemInf.installApp("/mnt/sdcard/NewCbmDemoV1.01.apk", new InstallAppObserver.Stub() {

				@Override
				public void onInstallFinished() throws RemoteException {
					showMessage(getResources().getString(R.string.system_install_success));
				}

				@Override
				public void onInstallError(int arg0) throws RemoteException {
					showMessage(getResources().getString(R.string.system_install_fail));
				}
			});
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * uninstall APP
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:19:18
	 */
	public void uninstallApp(View v) {
		try {
			//The first parameter is the package name of the uninstalled application
			systemInf.uninstallApp("com.example.myapplication", new UninstallAppObserver.Stub() {

				@Override
				public void onUninstallFinished() throws RemoteException {
					showMessage(getResources().getString(R.string.system_uninstall_success));
				}

				@Override
				public void onUninstallError(int i) throws RemoteException {
					showMessage(getResources().getString(R.string.system_uninstall_fail));
				}
			});
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * get KSN
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:20:01
	 */
	public void getKSN(View v) {
		try {
			String ksn = systemInf.getKsn();
			if (TextUtils.isEmpty(ksn)) {
				showMessage(getResources().getString(R.string.system_ksn_null), Color.RED);
			} else {
				System.out.println("KSN号为" + ksn);
				showMessage(getResources().getString(R.string.system_read_ksn) + ksn);
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_read_ksn_error));
		}
	}

	/**
	 * get driver version information
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:21:20
	 */
	public void getDriverVersion(View v) {
		try {
			String driverVesion = systemInf.getDriverVersion();
			showMessage(getResources().getString(R.string.system_read_drive_version) + (driverVesion == null ? "null"
					: driverVesion));
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_read_drive_error));
		}
	}

	/**
	 * Get information about the current SDK version
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:25:34
	 */
	public void getCurrentSdkVersion(View v) {
		try {
			String curSdkVesion = systemInf.getCurSdkVersion();
			showMessage(getResources().getString(R.string.system_read_sdk_version) + (curSdkVesion == null ? "null"
					: curSdkVesion));
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_read_sdk_error));
		}
	}

	/**
	 * Update system time
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:27:17
	 */
	public void updateSysTime(View v) {
		try {
			Date beginDate = new Date();
			Calendar date = Calendar.getInstance();
			date.setTime(beginDate);
			date.set(Calendar.DATE, date.get(Calendar.DATE) - 1);
			date.set(Calendar.HOUR, date.get(Calendar.HOUR) - 2);
			SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			Date endDate = sdf3.parse(sdf3.format(date.getTime()));
			boolean flag = systemInf.updateSysTime(sdf3.format(endDate));
			if (flag) {
				showMessage(getResources().getString(R.string.system_update_time_success));
			} else {
				showMessage(getResources().getString(R.string.system_update_time_fail));
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_update_time_error));
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Get the storage path
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:28:52
	 */
	public void getStoragePath(View v) {
		try {
			String filePath = systemInf.getStoragePath();
			showMessage(getResources().getString(R.string.system_get_storage) + filePath);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Update terminal driver
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:30:13
	 */
	public void updateDriver(View v) {
		try {
			systemInf.update(0x00);
			showMessage(getResources().getString(R.string.system_open_drive));
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_open_drive_fail));
		}
	}

	/**
	 * read terminal IMSI
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:31:14
	 */
	@SuppressLint("NewApi")
	public void getIMSI(View v) {
		try {
			String imsi1 = systemInf.getIMSIExt(0);
			if (imsi1 == null || imsi1.isEmpty()) {
				showMessage(getResources().getString(R.string.system_get_imsi_1) + " null");
			} else {
				showMessage(getResources().getString(R.string.system_get_imsi_1) + " " + imsi1);
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_get_imsi_1_fail));
		}
		if (SINGCARD.equals(cardNoProp)) {
			return;
		}
		try {
			String imsi2 = systemInf.getIMSIExt(1);
			if (imsi2 == null || imsi2.isEmpty()) {
				showMessage(getResources().getString(R.string.system_get_imsi_2) + " null");
			} else {
				showMessage(getResources().getString(R.string.system_get_imsi_2) + " " + imsi2);
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_get_imsi_2_fail));
		}
	}

	/**
	 * Read the IMEI number
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:32:22
	 */
	@TargetApi(Build.VERSION_CODES.O)
	public void getIMEI(View v) {
		try {
			String imei1 = systemInf.getIMEIExt(0);
			showMessage(getResources().getString(R.string.system_get_imei_1) + " " + imei1);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_get_imei_1_fail));
		}
		if (SINGCARD.equals(cardNoProp)) {
			return;
		}
		try {
			String imei2 = systemInf.getIMEIExt(1);
			showMessage(getResources().getString(R.string.system_get_imei_2) + " " + imei2);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			showMessage(getResources().getString(R.string.system_get_imei_2_fail));
		}
	}

	/**
	 * Read hardware version information
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:40:15
	 */
	public void getHardwareInfo(View v) {
		try {
			String hardWareInfo = systemInf.getHardWireVersion();
			showMessage(getResources().getString(R.string.system_get_hardware_version) + hardWareInfo);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Read security firmware version information
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:47:31
	 */
	public void getSecurityDriverInfo(View v) {
		try {
			String securityDriverInfo = systemInf.getSecurityDriverVersion();
			showMessage(getResources().getString(R.string.system_get_secury_firmware_version) + securityDriverInfo);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Read terminal manufacturer
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:48:21
	 */
	public void getManufactureName(View v) {
		try {
			String manuFacture = systemInf.getManufacture();
			showMessage(getResources().getString(R.string.system_get_manufacture) + manuFacture);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Read terminal model
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:33:26
	 */
	public void getModel(View v) {
		try {
			String model = systemInf.getModel();
			showMessage(getResources().getString(R.string.system_get_model) + model);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}


	/**
	 * Gets the ICCID for the SIM card
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:33:26
	 */
	public void getICCID(View v) {
		try {
			String model = systemInf.getICCIDExt(0);
			if (model == null || model.isEmpty()) {
				showMessage(getResources().getString(R.string.system_get_ICCID_1) + " null");
			} else {
				showMessage(getResources().getString(R.string.system_get_ICCID_1) + " " + model);
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (SINGCARD.equals(cardNoProp)) {
			return;
		}
		try {
			String model = systemInf.getICCIDExt(1);
			if (model == null || model.isEmpty()) {
				showMessage(getResources().getString(R.string.system_get_ICCID_2) + " null");
			} else {
				showMessage(getResources().getString(R.string.system_get_ICCID_2) + " " + model);
			}
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}


	/**
	 * Read android system version information
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:49:01
	 */
	public void getAndroidOsVersion(View v) {
		try {
			String androidOsVersion = systemInf.getAndroidOsVersion();
			showMessage(getResources().getString(R.string.system_get_AndroidOsVersion) + androidOsVersion);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Read ROM version information
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:50:04
	 */
	public void getAndroidRomVersion(View v) {
		try {
			String romVersion = systemInf.getRomVersion();
			showMessage(getResources().getString(R.string.system_get_RomVersion) + romVersion);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Read terminal kernel version information
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:55:01
	 */
	public void getKernelVersionInfo(View v) {
		try {
			String kernelVersion = systemInf.getAndroidKernelVersion();
			showMessage(getResources().getString(R.string.system_get_kernel_version) + kernelVersion);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * reboot teminal
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:51:02
	 */
	public void reboot(View v) {
		AlertDialog.Builder dialog = new AlertDialog.Builder(this, R.style.MyDialog)
				.setTitle(getResources().getString(R.string.system_reboot))
				.setMessage(getResources().getString(R.string.system_reboot_confirm))
				.setNegativeButton(getResources().getString(R.string.system_cancel), null)
				.setPositiveButton(getResources().getString(R.string.system_confirm), new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						try {
							systemInf.reboot();
							showMessage(getResources().getString(R.string.system_reboot_success));
						} catch (RemoteException e) {
							e.printStackTrace();
						}
					}
				});
		dialog.setCancelable(false);
		dialog.show();
	}

	/**
	 * firmware updates
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:51:02
	 */
	public String updateId;

	public void updateFirmware(View v) {
		try {

			AlertDialog.Builder builder2 = initDialog2(getResources().getString(R.string.system_firmware_update),
					getResources().getString(R.string.system_firmware_type), getResources().getString(R.string.system_firmware_package),
					InputType.TYPE_CLASS_NUMBER, new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							int money = et_money.getText().toString().isEmpty() ? 00 : Integer.parseInt(et_money.getText().toString());
							String managerPwd = et_order.getText().toString().isEmpty() ? " " : et_order.getText().toString();
							try {
								updateId = systemInf.updateFirmware(money, managerPwd);
								showMessage(getResources().getString(R.string.system_firmware_result) + updateId);
							} catch (RemoteException e) {
								e.printStackTrace();
							}
						}
					});
			builder2.setCancelable(false);
			builder2.show();

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Query update status
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:51:02
	 */
	public void getUpdateFirmwareState(View v) {
		try {
			AlertDialog.Builder mBuilder = initDialog(getResources().getString(R.string.system_que_firmware_status),
					getResources().getString(R.string.system_firmware_id), new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							String money = et_money.getText().toString().isEmpty() ? updateId : et_money.getText().toString();
							try {

								int updateFirmwareState = systemInf.getUpdateFirmwareState(money);
								showMessage(getResources().getString(R.string.system_firmware_status) + updateFirmwareState);
							} catch (RemoteException e) {
								showMessage(e.toString());
							}
						}
					});
			mBuilder.setCancelable(false);
			mBuilder.show();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Change APN settings
	 *
	 * @param v
	 * @createtor：Administrator
	 * @date:2015-8-4 上午9:51:02
	 */
	public void setAPN(View v) {
		try {
			List<ApnInfoExt> apnList = systemInf.getAPNListExt();
			if (apnList != null && apnList.size() > 0) {
				showMessage(apnList.toString());
				ApnInfoExt apnInfo = apnList.get(0);
				showMessage("original   name " + apnInfo.getUser());
				String data = SystemClock.currentThreadTimeMillis() + "";
				String name = data.substring(data.length() - 3);
				apnInfo.setUser(name);
				showMessage("new  name " + apnInfo.getUser());
				int index = systemInf.setAPNExt(apnInfo);
				if (index > 0) {
					showMessage("APN set success  index " + index);
				} else {
					showMessage("APN set fail");
				}
			} else {
				showMessage("No APN");
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void getAPNList(View v) {
		try {
			List<ApnInfo> apnInfos = systemInf.getAPNList();
			String info = "==================\n";
			for (int i = 0; i < apnInfos.size(); i++) {
				info += "APN" + (i + 1) + ":\nkey=" + apnInfos.get(i).getKey() + "\nname=" + apnInfos.get(i).getName() + "\n";
			}
			info += "==================\n";
			showMessage(info);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void selectAPN(View v) {
		AlertDialog.Builder builder = initDialog(getResources().getString(R.string.select_apn_str),
				getResources().getString(R.string.input_apn_name_str), new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						String apnName = et_money.getText().toString().isEmpty() ? "" : et_money.getText().toString();
						try {
							List<ApnInfo> apnInfos = systemInf.getAPNList();
							ApnInfo selectApn = null;
							for (ApnInfo info : apnInfos) {
								if (apnName.equals(info.getName())) {
									selectApn = info;
									break;
								}
							}
							if (selectApn != null) {
								systemInf.selectAPN(selectApn.getKey());
								showMessage("selected to APN " + apnName);
							} else {
								showMessage("APN " + apnName + " not found");
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				});
		builder.setCancelable(false);
		builder.show();
	}

	public void deleteAPN(View v) {
		AlertDialog.Builder builder = initDialog(getResources().getString(R.string.delete_apn_str),
				getResources().getString(R.string.input_apn_name_str), new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						String apnName = et_money.getText().toString().isEmpty() ? "" : et_money.getText().toString();
						try {
							List<ApnInfo> apnInfos = systemInf.getAPNList();
							ApnInfo selectApn = null;
							for (ApnInfo info : apnInfos) {
								if (apnName.equals(info.getName())) {
									selectApn = info;
									break;
								}
							}
							if (selectApn != null) {
								systemInf.deleteAPN(selectApn.getKey());
								showMessage("APN " + apnName + " has been deleted");
							} else {
								showMessage("APN " + apnName + " not found");
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				});
		builder.setCancelable(false);
		builder.show();
	}

	public void getCurrentDemoVersion(View v) {
		PackageManager packageManager = SystemActivity.this.getPackageManager();
		PackageInfo packageInfo;
		String versionName = "";
		try {
			packageInfo = packageManager.getPackageInfo(SystemActivity.this.getPackageName(), 0);
			versionName = packageInfo.versionName;
		} catch (PackageManager.NameNotFoundException e) {
			e.printStackTrace();
		}
		showMessage(getString(R.string.system_get_demo_version_is) + versionName);
	}

	public void isShowNvBar(View view) {
		try {
			systemInf.isShowNvBar(true);
			showMessage(getString(R.string.show_nvbar_successfully));
		} catch (RemoteException e) {
			e.printStackTrace();
		}
		return;
	}

	public void noShowNvBar(View view) {
		try {
			systemInf.isShowNvBar(false);
			showMessage(getString(R.string.no_show_nvbar_successfully));
		} catch (RemoteException e) {
			e.printStackTrace();
		}
		return;
	}


	public void enableWifi(View v) {
		try {
			boolean result = systemInf.enableWifi(true);
			if (result) {
				showMessage(getString(R.string.enable_wifi_success));
			} else {
				showMessage(getString(R.string.enable_wifi_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void disableWifi(View v) {
		try {
			boolean result = systemInf.enableWifi(false);
			if (result) {
				showMessage(getString(R.string.disable_wifi_success));
			} else {
				showMessage(getString(R.string.disable_wifi_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void enableWifiPassWord(View v) {
		try {
			boolean result = systemInf.enableWifiPassWord(true);
			if (result) {
				showMessage(getString(R.string.enable_wifi_pass_word_success));
			} else {
				showMessage(getString(R.string.enable_wifi_pass_word_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void disableWifiPassWord(View v) {
		try {
			boolean result = systemInf.enableWifiPassWord(false);
			if (result) {
				showMessage(getString(R.string.disable_wifi_pass_word_success));
			} else {
				showMessage(getString(R.string.disable_wifi_pass_word_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	boolean homeKeyStatus = false;
	boolean recentKeyStatus = false;

	public void homeButton(View v) {
		try {
			homeKeyStatus = !homeKeyStatus;
			systemInf.enableHomeButton(homeKeyStatus);
			if (homeKeyStatus) {
				showMessage("Home  Button Disable");
			} else {
				showMessage("Home  Button Enable");
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void recentButton(View v) {
		try {
			recentKeyStatus = !recentKeyStatus;
			systemInf.enableRecentAppButton(recentKeyStatus);
			if (recentKeyStatus) {
				showMessage("Recent App Button Disable");
			} else {
				showMessage("Recent App Button Enable");
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void setBootLogo(View v) throws Exception {
		if (progressDialog != null) {
			if (progressDialog.isShowing()) {
				showMessage(getString(R.string.in_progress));
				return;
			}
		}
		isExternalFile = false;
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		final String[] paths = {"App assets file", "External storage"};
		builder.setTitle(getResString(R.string.set_boot_logo))
				.setSingleChoiceItems(paths, 0, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						switch (which){
							case 0:
								isExternalFile = false;
								break;
							case 1:
								isExternalFile = true;
								break;
						}
					}
				});
		builder.setPositiveButton(getResString(R.string.determine), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				try {
					if (isExternalFile) {
						File file = new File("/sdcard/test.bmp");
						if (!file.exists()) {
							showMessage(getString(R.string.file_not_exist_push) + BOOT_LOGO_PATH);
							return;
						}
						systemInf.setBootLogo(BOOT_LOGO_PATH);
						showMessage(getResString(R.string.operation_done));
					} else {
						//copy file logo.raw from assets directory to /storage/emulated/0/logo.raw
					showProgressDialog(SystemActivity.this);
					new Thread(new Runnable() {
						@Override
						public void run() {
							String bootLogoName = getScreenLogoSize();
							Log.d(TAG, "setBootLogo bootLogoName" + bootLogoName);
							if ("-1".equals(bootLogoName)) {
								showMessage(getResString(R.string.model_not_support));
							}
							boolean ret = saveFile2Storage(getApplicationContext(), bootLogoName);
							if (ret) {
								dropProgressbar(getString(R.string.set_boot_logo_successfully));
							} else {
								dropProgressbar(getString(R.string.set_boot_logo_failed));
							}
						}
					}).start();
					}
				}catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		builder.setNegativeButton(getResString(R.string.cancel), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		});
		builder.create().show();
	}

	public void setBootAnimation(View v) throws Exception {
		if (progressDialog != null) {
			if (progressDialog.isShowing()) {
				showMessage(getString(R.string.in_progress));
				return;
			}
		}
		isExternalFile = false;
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		final String[] paths = {"App assets file", "External storage"};
		builder.setTitle(getResString(R.string.set_boot_animation))
				.setSingleChoiceItems(paths, 0, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						switch (which){
							case 0:
								isExternalFile = false;
								break;
							case 1:
								isExternalFile = true;
								break;
						}
					}
				});
		builder.setPositiveButton(getResString(R.string.determine), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				try {
					if (isExternalFile) {
						File file = new File("/sdcard/bootanimation.zip");
						if (!file.exists()) {
							showMessage(getString(R.string.file_not_exist_push) + BOOT_ANIMATION_PATH);
							return;
						}
						systemInf.bootAnimationSet(BOOT_ANIMATION_PATH);
						showMessage(getResString(R.string.operation_done));
					} else {
						//copy file bootanimation.zip from assets directory to /storage/emulated/0/bootanimation.zip
						showProgressDialog(SystemActivity.this);
						new Thread(new Runnable() {
							@Override
							public void run() {
								boolean ret = saveFile2Storage(getApplicationContext(), BOOT_ANIMATION_NAME);
								if (ret) {
									dropProgressbar(getString(R.string.set_boot_animation_successfully));
								} else {
									dropProgressbar(getString(R.string.set_boot_animation_failed));
								}
							}
						}).start();
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		builder.setNegativeButton(getResString(R.string.cancel), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		});
		builder.create().show();
	}

	public void enableMobileDataAlwaysOn(View view) {
		try {
			boolean result = true;
			if (Build.VERSION.SDK_INT >= 30) {
				systemInf.setMobileDataEnabled(true);
			} else {
				result = systemInf.enableMobileDataAlwaysOn(true);
			}
			if (result) {
				showMessage(getString(R.string.enable_mobile_data_on_succ));
			} else {
				showMessage(getString(R.string.enable_mobile_data_on_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void disableMobileDataAlwaysOn(View view) {
		try {
			boolean result = true;
			if (Build.VERSION.SDK_INT >= 30) {
				systemInf.setMobileDataEnabled(false);
			} else {
				result = systemInf.enableMobileDataAlwaysOn(false);
			}
			if (result) {
				showMessage(getString(R.string.disable_mobile_data_on_succ));
			} else {
				showMessage(getString(R.string.disable_mobile_data_on_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void enableBluetooth(View view) {
		try {
			boolean result = systemInf.enableBluetooth(true);
			if (result) {
				showMessage(getString(R.string.enable_bluetooth_succ));
			} else {
				showMessage(getString(R.string.enable_bluetooth_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void disableBluetooth(View view) {
		try {
			boolean result = systemInf.enableBluetooth(false);
			if (result) {
				showMessage(getString(R.string.disable_bluetooth_succ));
			} else {
				showMessage(getString(R.string.disable_bluetooth_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void enableGalleryPrint(View view) {
		try {
			systemInf.SystemPropertiesSet("persist.sys.gallery_print", "true");
			String ret = systemInf.SystemPropertiesGet("persist.sys.gallery_print", "");
			if ("true".equals(ret)) {
				showMessage(getString(R.string.enable_gallery_print_succ));
			} else {
				showMessage(getString(R.string.enable_gallery_print_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void disableGalleryPrint(View view) {
		try {
			systemInf.SystemPropertiesSet("persist.sys.gallery_print", "false");
			String ret = systemInf.SystemPropertiesGet("persist.sys.gallery_print", "");
			if ("false".equals(ret)) {
				showMessage(getString(R.string.disable_gallery_print_succ));
			} else {
				showMessage(getString(R.string.disable_gallery_print_fail));
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	AidlPosKeyListener.Stub F1KeyListener = new AidlPosKeyListener.Stub() {
		@Override
		public void dispatchKeyEvent(KeyEvent keyEvent) throws RemoteException {
			Log.d(TAG, "dispatchKeyEvent");
			showMessage("dispatchKeyEvent keyCode: " + keyEvent.getKeyCode() + " keyEvent.getAction(): " + keyEvent.getAction());
		}
	};

	public void enableF1KeyListener(View view) {
		try {
			if (F1KeyListener == null) {
				F1KeyListener = new AidlPosKeyListener.Stub() {
					@Override
					public void dispatchKeyEvent(KeyEvent keyEvent) throws RemoteException {
						Log.d(TAG, "dispatchKeyEvent");
						showMessage("dispatchKeyEvent keyCode: " + keyEvent.getKeyCode() + " keyEvent.getAction(): " + keyEvent.getAction());
					}
				};
			}
			systemInf.setPosKeyListener(F1KeyListener);
			showMessage(getString(R.string.enable_F1_button_succ));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
//	public void disableF1KeyListener(View view) {
//		try {
//			systemInf.setPosKeyListener(null);
//			showMessage("Done,Please click F1 button.");
//		}catch (Exception e) {
//			e.printStackTrace();
//		}
//	}

	public void getLongitudeLatitude(View view) {
		Log.d(TAG, "getLongtitudeLatitude");
		final AlertDialog.Builder builder = new AlertDialog.Builder(this);
		final String[] locations = {"Android Native", "Google Service"};
		builder.setTitle("Select Solution");
		builder.setSingleChoiceItems(locations, 0, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (locations[which]) {
					case "Android Native":
						getPositionByAndroid();
						break;
					case "Google Service":
						getPositionByGoogle();
						break;
					default:
						break;
				}
				showMessage(getString(R.string.operation_done));
				dialog.dismiss();
			}
		});
		Dialog dialog = builder.create();
		dialog.show();
//		getPositionByAndroid();
//		getPositionByGoogle();
	}

	public void disableGetLongitudeLatitude(View view) {
		showMessage(getString(R.string.operation_done));
		if (locationManager != null) {
			Log.d("xdx", "locationManager.removeUpdates");
			locationManager.removeUpdates(locationListener);
		}
		if (googleApiClient != null) {
			googleApiClient.disconnect();
		}
//		if (fusedLocationProviderApi != null) {
//			fusedLocationProviderApi.removeLocationUpdates(googleApiClient, gmsLocationListener);
//		}
	}

	public String getPositionByAndroid() {
		locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

		List<String> providers = locationManager.getAllProviders();
		for (String provider : providers) {
			Log.d("xdx", "provider = " + provider);
		}

		if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
			if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
				// TODO: Consider calling
				//    ActivityCompat#requestPermissions
				// here to request the missing permissions, and then overriding
				//   public void onRequestPermissionsResult(int requestCode, String[] permissions,
				//                                          int[] grantResults)
				// to handle the case where the user grants the permission. See the documentation
				// for ActivityCompat#requestPermissions for more details.
				return "";
			}
			locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
		}
		return "";
	}

	public String getPositionByGoogle() {
		googleApiInit();
		googleApiClient.connect();
		return "";
	}

	LocationListener locationListener = new LocationListener() {
		@Override
		public void onLocationChanged(Location location) {
			Log.d(TAG, "onLocationChanged: " + location.getLatitude() + " " + location.getLongitude());
			showMessage("longitude: " + location.getLongitude() + "\n" + "latitude: " + location.getLatitude());
		}

		@Override
		public void onStatusChanged(String provider, int status, Bundle extras) {

		}

		@Override
		public void onProviderEnabled(String provider) {

		}

		@Override
		public void onProviderDisabled(String provider) {

		}
	};

	com.google.android.gms.location.LocationListener gmsLocationListener = new com.google.android.gms.location.LocationListener() {
		@Override
		public void onLocationChanged(@NonNull Location location) {
			showMessage("requestLocationUpdates,longitude: " + location.getLongitude() + "\n" + "latitude: " + location.getLatitude());
		}
	};

	GoogleApiClient.ConnectionCallbacks connectionCallbacks = new GoogleApiClient.ConnectionCallbacks() {
		@Override
		public void onConnected(@Nullable Bundle bundle) {
			if (ActivityCompat.checkSelfPermission(SystemActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(SystemActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
				// TODO: Consider calling
				//    ActivityCompat#requestPermissions
				// here to request the missing permissions, and then overriding
				//   public void onRequestPermissionsResult(int requestCode, String[] permissions,
				//                                          int[] grantResults)
				// to handle the case where the user grants the permission. See the documentation
				// for ActivityCompat#requestPermissions for more details.
				return;
			}
			location = LocationServices.FusedLocationApi.getLastLocation(googleApiClient);
			if (location != null) {
				showMessage("longitude: " + location.getLongitude() + "\n" + "latitude: " + location.getLatitude());
			} else {
				Log.d(TAG, "location is null");
				LocationRequest locationRequest = new LocationRequest();
				locationRequest.setInterval(10000); // 10秒
				locationRequest.setFastestInterval(5000); // 5秒
				locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

				fusedLocationProviderApi = LocationServices.FusedLocationApi;
				fusedLocationProviderApi.requestLocationUpdates(googleApiClient, locationRequest, gmsLocationListener);
			}
		}

		@Override
		public void onConnectionSuspended(int i) {
			showMessage("Connection Suspended");
		}
	};

	GoogleApiClient.OnConnectionFailedListener connectionFailedListener = new GoogleApiClient.OnConnectionFailedListener() {
		@Override
		public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
			showMessage("Connection Failed: " + connectionResult);
		}
	};

	public void googleApiInit() {
		if (googleApiClient == null) {
			googleApiClient = new GoogleApiClient.Builder(this)
					.addConnectionCallbacks(connectionCallbacks)
					.addOnConnectionFailedListener(connectionFailedListener)
					.addApi(LocationServices.API)
					.build();
		}
	}

	public boolean saveFile2Storage(Context context, String fileName) {
		String path = "";
		boolean isCopied = false;
		try {
			InputStream inputStream = context.getAssets().open(fileName);
//			String storagePath = Environment.getExternalStorageDirectory().getAbsoluteFile() + "/ResProvider/video";
			File file = new File(Environment.getExternalStorageDirectory().getAbsoluteFile() + "/USDKTestDemoTmp");
			if (!file.exists()) {
				boolean mkdir = file.mkdirs();
				if (!mkdir) {
					Log.d(TAG, " MyThread call() file.mkdirs(): " + mkdir);
				}
			}
			//file + File.separator = "/"
			FileOutputStream fileOutputStream = new FileOutputStream(file + File.separator + fileName);
			path = file + File.separator + fileName;

			int len = -1;
			byte[] buffer = new byte[1024];
			while ((len = inputStream.read(buffer)) != -1) {
				fileOutputStream.write(buffer, 0, len);
			}
			fileOutputStream.close();
			inputStream.close();
			File file1 = new File(path);
			if (file1.exists()) {
				if (fileName.equals(BOOT_ANIMATION_NAME)) {
					systemInf.bootAnimationSet(path);
				} else if (fileName.contains("logo")) {
					systemInf.setBootLogo(path);
				}
				isCopied = true;
			}
		} catch (IOException e) {
			e.printStackTrace();
		} catch (RemoteException e) {
			e.printStackTrace();
		}
		return isCopied;
	}

	public String saveAssetsFile2Storage(Context context, String fileName) {
		String path = "";
		boolean isCopied = false;
		try {
			InputStream inputStream = context.getAssets().open(fileName);
//			String storagePath = Environment.getExternalStorageDirectory().getAbsoluteFile() + "/ResProvider/video";
			File file = new File(Environment.getExternalStorageDirectory().getAbsoluteFile() + "/USDKTestDemoTmp");
			if (!file.exists()) {
				boolean mkdir = file.mkdirs();
				if (!mkdir) {
					Log.d(TAG, " saveAssetsFile2Storage file.mkdirs(): " + mkdir);
				}
			}
			//file + File.separator = "/"
			FileOutputStream fileOutputStream = new FileOutputStream(file + File.separator + fileName);
			path = file + File.separator + fileName;
			Log.d(TAG, " saveAssetsFile2Storage path: " + path);

			int len = -1;
			byte[] buffer = new byte[1024];
			while ((len = inputStream.read(buffer)) != -1) {
				fileOutputStream.write(buffer, 0, len);
			}
			fileOutputStream.close();
			inputStream.close();
			isCopied = true;
			Log.d(TAG, " saveAssetsFile2Storage isCopied: " + isCopied);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return isCopied ? path : "";
	}

	public void getCPUUsage(View view) {
		try {
			String cpu_usage = systemInf.getCPUUsage();
			showMessage(getString(R.string.cpu_usage) + cpu_usage);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void getPCIVersion(View view) {
		try {
			String pci_version = systemInf.getPCIVersion();
			showMessage(getString(R.string.pci_version) + pci_version);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void getPCDVersion(View view) {
		try {
			String pcd_version = systemInf.getPCDVersion();
			showMessage(getString(R.string.pcd_version) + pcd_version);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void getIFMVersion(View view) {
		try {
			String ifm_version = systemInf.getIFMVersion();
			showMessage(getString(R.string.ifm_version) + ifm_version);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void getEmvLibVersion(View view) {
		try {
			String emv_lib_version = systemInf.getEmvLibVersion();
			showMessage(getString(R.string.emv_lib_version) + emv_lib_version);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void getTransitionAnimationScale(View view) {
		try {
			float transition_animation_scale = systemInf.getTransitionAnimationScale();
			showMessage(getString(R.string.transition_animation_scale) + transition_animation_scale);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void setTransitionAnimationScale(View view) throws RemoteException {
		final AlertDialog.Builder builder = new AlertDialog.Builder(this);
		final String[] locations = {"Animation off", "Animation scale 0.5", "Animation scale 1.0", "Animation scale 1.5", "Animation scale 2.0", "Animation scale 5.0", "Animation scale 10.0"};
		final float[] scaleList = {0.0f, 0.5f, 1.0f, 1.5f, 2.0f, 5.0f, 10.0f};
		builder.setTitle("Select Transition Animation Scale");
		final float scale = systemInf.getTransitionAnimationScale();
		int checkedItem = 0;
		for (int i = 0; i < locations.length; i++) {
			if (scale == scaleList[i]) {
				checkedItem = i;
				break;
			}
		}
		builder.setSingleChoiceItems(locations, checkedItem, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				try {
					systemInf.setTransitionAnimationScale(scaleList[which]);
				} catch (RemoteException e) {
					e.printStackTrace();
				}
				showMessage(getString(R.string.set_success));
				dialog.dismiss();
			}
		});
		Dialog dialog = builder.create();
		dialog.show();
	}

	public void getRandomizedWifiMacAddress(View view) {
		try {
			String randomized_wifi_mac_address = systemInf.getRandomizedWifiMacAddress();
			showMessage(getString(R.string.randomized_wifi_mac_address) + randomized_wifi_mac_address);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void roamingEnabled(View view) {
		final AlertDialog.Builder builder = new AlertDialog.Builder(this);
		final String[] locations = {"Enable", "Disable"};
		builder.setTitle("Select Roaming");
		builder.setSingleChoiceItems(locations, 0, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				try {
					systemInf.roamingEnabled(which == 0 ? true : false);
				} catch (RemoteException e) {
					e.printStackTrace();
				}
				showMessage(getString(R.string.set_success));
				dialog.dismiss();
			}
		});
		Dialog dialog = builder.create();
		dialog.show();
	}

	public void getCoinBatteryVoltage(View view) {
		try {
			float voltage = systemInf.getCoinBatteryVoltage();
			showMessage(getString(R.string.coin_battery_voltage) + voltage);
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}

	public void setSystemWakeupSrc(final View view) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setTitle(R.string.set_system_wakeup_src);

		// 加载自定义布局
		final View dialogView = getLayoutInflater().inflate(R.layout.dialog_checkbox, null);
		builder.setView(dialogView);
		final CheckBox checkbox1 = dialogView.findViewById(R.id.checkbox1);
		final CheckBox checkbox2 = dialogView.findViewById(R.id.checkbox2);
		final CheckBox checkbox3 = dialogView.findViewById(R.id.checkbox3);
		final CheckBox checkbox4 = dialogView.findViewById(R.id.checkbox4);
		final CheckBox checkbox5 = dialogView.findViewById(R.id.checkbox5);
		final CheckBox checkbox6 = dialogView.findViewById(R.id.checkbox6);
		final CheckBox checkbox7 = dialogView.findViewById(R.id.checkbox7);
		final CheckBox checkbox8 = dialogView.findViewById(R.id.checkbox8);
		checkbox1.setText("IC");
		checkbox2.setText("MSR");
		checkbox3.setText("DIGIT KEY");
		checkbox4.setText("UP KEY");
		checkbox5.setText("DOWN KEY");
		checkbox6.setText("CANCEL KEY");
		checkbox7.setText("CLEAR KEY");
		checkbox8.setText("ENTER KEY");

		// 设置对话框按钮
		builder.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				int src = 0;
				if (checkbox1.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_IC;
				}
				if (checkbox2.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_MSR;
				}
				if (checkbox3.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_KEY_DIGIT;
				}
				if (checkbox4.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_KEY_UP;
				}
				if (checkbox5.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_KEY_DOWN;
				}
				if (checkbox6.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_KEY_CANCEL;
				}
				if (checkbox7.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_KEY_CLEAR;
				}
				if (checkbox8.isChecked()) {
					src |= SystemConstant.WakeUpSrcKey.SYSTEM_WAKEUP_KEY_ENTER;
				}
				try {
					int result = systemInf.setSystemWakeupSrc(src);
					if (result == 0) {
						showMessage(getString(R.string.set_success));
					} else {
						showMessage(getString(R.string.print_system_no_support));
					}
				} catch (RemoteException e) {
					e.printStackTrace();
				}
			}
		});

		builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
			}
		});

		AlertDialog dialog = builder.create();
		dialog.show();
	}

	public void showNotification(final View view) {
		showMessage(getString(R.string.operation_done));
		Intent it = new Intent(this, MainActivity.class);
		it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		PendingIntent pit = PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_ONE_SHOT);
		String channelId = "default_notification_channel_id";
		//设置图片,通知标题,发送时间,提示方式等属性
		Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
		NotificationCompat.Builder notificationBuilder =
				new NotificationCompat.Builder(this, channelId)
						.setSmallIcon(R.drawable.tp_decode_check)
						.setContentTitle(getString(R.string.notification_test_title))
						.setContentText(getString(R.string.notification_test_content))
						.setAutoCancel(true)
						.setSound(defaultSoundUri)
						.setContentIntent(pit);
		NotificationManager notificationManager =
				(NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

		// Since android Oreo notification channel is needed.
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			NotificationChannel channel = new NotificationChannel(channelId,
					"Channel human readable title",
					NotificationManager.IMPORTANCE_DEFAULT);
			notificationManager.createNotificationChannel(channel);
		}
		notificationManager.notify(0 /* ID of notification */, notificationBuilder.build());
	}

	public void switchSimCard(View view) {
		if (!Build.DISPLAY.contains("6519")) {
			showMessage(getResString(R.string.model_not_support));
			return;
		}
		int subId = getDefaultDataSubId();
		int chooseWhich = getSlotIdForSubId(subId);
		final List<SubscriptionInfo> subscriptionInfoList = getSimCardList();
		final String[] cardList = new String[subscriptionInfoList.size()];
		if (subscriptionInfoList != null && subscriptionInfoList.size() > 0) {
			for (int i = 0; i < subscriptionInfoList.size(); i++) {
				cardList[i] = subscriptionInfoList.get(i).getCarrierName().toString();
			}
		}
		if (subId > 0 && cardList.length > 0) {
			AlertDialog dialog;
			if (chooseWhich == 1 && subscriptionInfoList.size() == 1) {
				chooseWhich = 0;
			}
			finalChooseWhich = chooseWhich;
			AlertDialog.Builder builder = new AlertDialog.Builder(this)
					.setTitle("Choose SIM Card")
					.setIcon(R.mipmap.ic_launcher)
					.setSingleChoiceItems(cardList, chooseWhich, new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (which != finalChooseWhich) {
								try {
									Log.d(TAG, "which" + which + "chooseWhich" + finalChooseWhich);
									int chooseWhich = getSlotIdForSubId(subscriptionInfoList.get(which).getSubscriptionId());
									systemInf.setDefaultSimCardForCellularData(chooseWhich);
									showMessage("Switch " + cardList[which] + " success");
								} catch (Exception e) {
									e.printStackTrace();
									showMessage("Switch card fail");
								}
							} else {
								showMessage("The " + cardList[which] + " have been selected");
							}
							dialog.dismiss();
						}
					});
			dialog = builder.create();
			dialog.show();
		} else {
			showMessage("Please insert SIM card");
		}

	}

	CompoundButton.OnCheckedChangeListener listener = new CompoundButton.OnCheckedChangeListener() {
		@Override
		public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
			if (buttonView.getId() == R.id.rd_btn_sys) {
				if (isChecked) {
					crtType = 1;
				}
			} else if (buttonView.getId() == R.id.rd_btn_user) {
				if (isChecked) {
					crtType = 2;
				}
			} else if (buttonView.getId() == R.id.rd_btn_assets) {
				if (isChecked) {
					isExternalFile = false;
				}
			} else if (buttonView.getId() == R.id.rd_btn_external) {
				if (isChecked) {
					isExternalFile = true;
				}
			}
		}
	};

	//	/**
//	 *
//	 * type 1 : System 2: User
//	 * path path
//	 */
	public void installCACertificate(View view) {
		isExternalFile = false;
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		View layout = View.inflate(this, R.layout.dialog_ca_items, null);
		((RadioButton) layout.findViewById(R.id.rd_btn_sys)).setOnCheckedChangeListener(listener);
		((RadioButton) layout.findViewById(R.id.rd_btn_user)).setOnCheckedChangeListener(listener);
		((RadioButton) layout.findViewById(R.id.rd_btn_assets)).setOnCheckedChangeListener(listener);
		((RadioButton) layout.findViewById(R.id.rd_btn_external)).setOnCheckedChangeListener(listener);
		builder.setTitle(R.string.install_ca_cerficate_title);
		builder.setView(layout);
		builder.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				if (isExternalFile) {
					File file = new File(CRT_FILE_PATH);
					if (!file.exists()) {
						showMessage(getString(R.string.file_not_exist_push) + CRT_FILE_PATH);
						return;
					}
					try {
						systemInf.installCACertificate(crtType, CRT_FILE_PATH);
					} catch (Exception e) {
						e.printStackTrace();
					}
					showMessage(getResString(R.string.operation_done));
				} else {
					String path = saveAssetsFile2Storage(SystemActivity.this, "CustomerAPP_CA.crt");
					try {
						systemInf.installCACertificate(crtType, path);
						showMessage(getResString(R.string.operation_done));
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		});
		builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		});
		builder.create().show();
	}

	public List<SubscriptionInfo> getSimCardList() {

		SubscriptionManager subscriptionManager = SubscriptionManager.from(this);
		try {
			if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
				// TODO: Consider calling
				//    ActivityCompat#requestPermissions
				// here to request the missing permissions, and then overriding
				//   public void onRequestPermissionsResult(int requestCode, String[] permissions,
				//                                          int[] grantResults)
				// to handle the case where the user grants the permission. See the documentation
				// for ActivityCompat#requestPermissions for more details.
				showMessage("Permission denied");
				return null;
			}
			List<SubscriptionInfo> subscriptionInfoList = subscriptionManager.getActiveSubscriptionInfoList();
			return subscriptionInfoList;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}


	public int getDefaultDataSubId() {
		SubscriptionManager subscriptionManager = (SubscriptionManager) getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
		try {
			Method method = subscriptionManager.getClass().getDeclaredMethod("getDefaultDataSubscriptionId");
			return (int) method.invoke(subscriptionManager);
		} catch (Exception e) {
			Log.e(TAG, "wjz debug getDefaultDataSubId: error is " + e.getMessage());
		}
		return 0;
	}


	public int getSlotIdForSubId(int subId) {
		SubscriptionManager subscriptionManager = SubscriptionManager.from(this);
		int slotId = -1;
		try {
			if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
				// TODO: Consider calling
				//    ActivityCompat#requestPermissions
				// here to request the missing permissions, and then overriding
				//   public void onRequestPermissionsResult(int requestCode, String[] permissions,
				//                                          int[] grantResults)
				// to handle the case where the user grants the permission. See the documentation
				// for ActivityCompat#requestPermissions for more details.
				Log.d(TAG, "Permission denied");
			}
			SubscriptionInfo subscriptionInfo = subscriptionManager.getActiveSubscriptionInfo(subId);
			if (subscriptionInfo != null) {
				slotId = subscriptionInfo.getSimSlotIndex();
				Log.d(TAG, "SlotId for SubId " + subId + " is: " + slotId);
			} else {
				Log.w(TAG, "No active subscription found for SubId " + subId);
			}
		} catch (Exception e)
		{
			Log.e(TAG, "Error getting slot ID for SubId " + subId, e);
		}
		return slotId;
	}

}
