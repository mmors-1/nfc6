package com.example.test;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.RequiresApi;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.buzzer.AidlBuzzer;
import com.topwise.cloudpos.aidl.iccard.AidlICCard;
import com.topwise.cloudpos.aidl.keymanager.AidlKeyManager;
import com.topwise.cloudpos.aidl.keymanager.AsyKeyType;
import com.topwise.cloudpos.aidl.keymanager.AsymmetricKey;
import com.topwise.cloudpos.aidl.keymanager.BytesTypeValue;
import com.topwise.cloudpos.aidl.keymanager.KeyType;
import com.topwise.cloudpos.aidl.keymanager.SymAlgType;
import com.topwise.cloudpos.aidl.keymanager.Tr31Mode;
import com.topwise.cloudpos.aidl.pinpad.AidlPinpad;
import com.topwise.cloudpos.aidl.pinpad.GetPinListener;
import com.topwise.cloudpos.aidl.pinpad.MacParam;
import com.topwise.cloudpos.aidl.pinpad.PinParam;
import com.topwise.cloudpos.aidl.printer.PrintCuttingMode;
import com.topwise.cloudpos.aidl.shellmonitor.AidlShellMonitor;
import com.topwise.cloudpos.aidl.shellmonitor.InstructionSendDataCallback;
import com.topwise.cloudpos.aidl.system.AidlSystem;
import com.topwise.cloudpos.data.PinpadConstant;
import com.topwise.cloudpos.struct.BytesUtil;
import com.topwise.cloudpostest.R;

import java.lang.reflect.Method;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.interfaces.RSAKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

import javax.crypto.Cipher;
import javax.net.ssl.KeyManager;

/**
 * pinpad test
 *
 * @author Administrator
 */
public class PinPadActivity extends BaseTestActivity {


    private View mDialogContent;
    private EditText mDialogContentMainKeyNumEdt, mDialogContentMainKeyValEdt;
    private TextView mDialogContentMainKeyNum, mDialogContentMainKeyVal;
    private AidlPinpad pinpad = null; // 密码键盘接口
    private AidlICCard iccard = null;
    private AidlShellMonitor shellMonitor = null;
    private final AidlDeviceService serviceManager = null;

    private final boolean supportExtPinPad = false;
    private int pinPadType = PinpadConstant.PinpadId.BUILTIN;
    private final int ORDER = 0;
    private final int RANDOM = 1;
    private int pinPadMode = 1;
    private RadioButton mPinPadType0;
    private RadioButton mPinPadType1;
    private RadioButton mPinPadMode0;
    private RadioButton mPinPadMode1;
    private Switch swBlindMode;
    private byte mResultCode;
    private byte[] mResultData;
    int pinType = 0;
    /*keyid*/
    int mMainKey = 0x01;
    int mWorkKey = 0x00;
    int mDefaultKeyIndex = 0x00;
    @SuppressLint("HandlerLeak")
    private final Handler pinHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.obj != null) {
                showMessage(msg.obj.toString());
            }
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.pinpadtest);
        super.onCreate(savedInstanceState);
        pinPadType = PinpadConstant.PinpadId.BUILTIN;
        pinpad = DeviceServiceManager.getInstance().getPinpadManager(pinPadType);
        try {
            pinpad.setPinKeyboardMode(pinPadMode);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        iccard = DeviceServiceManager.getInstance().getICCardReader();
        shellMonitor = DeviceServiceManager.getInstance().getShellMonitor();

        mPinPadType0 = findViewById(R.id.pinpad_type0);
        mPinPadType1 = findViewById(R.id.pinpad_type1);
        mPinPadMode0 = findViewById(R.id.pinpad_mode0);
        mPinPadMode1 = findViewById(R.id.pinpad_mode1);
        if("true".equals(getProp("ro.device.support.hardware_pin"))) {
            findViewById(R.id.custom_pin).setVisibility(View.GONE);
        }

        swBlindMode = findViewById(R.id.sw_blind_mode);
        swBlindMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                try {
                    if (isChecked) {
                        DeviceServiceManager.getInstance().getSystemManager().SystemPropertiesSet("persist.sys.key.pin_blind_mode_switch","true");
                        mPinPadMode0.setChecked(true);
                        mPinPadMode1.setEnabled(false);
                        pinpad.setPinKeyboardMode(ORDER);
                    } else {
                        DeviceServiceManager.getInstance().getSystemManager().SystemPropertiesSet("persist.sys.key.pin_blind_mode_switch","false");
                        mPinPadMode1.setEnabled(true);
                        mPinPadMode0.setChecked(false);
                        mPinPadMode1.setChecked(true);
                        pinpad.setPinKeyboardMode(RANDOM);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(pinpad == null) {
            pinpad = DeviceServiceManager.getInstance().getPinpadManager(pinPadType);
        }
    }

    // Built-in password keyboard
    public void setPinType0(View v) {
        pinPadType = PinpadConstant.PinpadId.BUILTIN;
        pinpad = DeviceServiceManager.getInstance().getPinpadManager(pinPadType);
        mPinPadType0.setChecked(true);
        mPinPadType1.setChecked(false);
    }

    // External password keyboard
    public void setPinType1(View v) {
        pinPadType = PinpadConstant.PinpadId.EXTERNAL;
        pinpad = DeviceServiceManager.getInstance().getPinpadManager(pinPadType);
        mPinPadType0.setChecked(false);
        mPinPadType1.setChecked(true);
    }

    public void writeStoredRecord(View view) {
        byte[] data = new byte[]{0x01,0x02,0x03,0x04,0x05,0x06,0x07,0x08};
        try {
            byte[] resultData = pinpad.storedRecord(PinpadConstant.StoredRecord.ACTION_WRITE,0,data);
            if(resultData != null) {
                showMessage("write success");
            } else {
                showMessage("write fail");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void readStoredRecord(View view) {
        try {
            byte[] resultData =  pinpad.storedRecord(PinpadConstant.StoredRecord.ACTION_READ,0,null);
            if(resultData != null) {
                showMessage("read success " + HexUtil.bcd2str(resultData));
            } else {
                showMessage("read fail");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * PIN输入监听�?
     *
     * @author Tianxiaobo
     */
    private class MyGetPinListener extends GetPinListener.Stub {
        @Override
        public void onStopGetPin() throws RemoteException {
            //showMessage("您取消了PIN输入");
            pinHandler.obtainMessage(0x00, getResources().getString(R.string.pin_cancel)).sendToTarget();
        }

        @Override
        public void onTimeout() throws RemoteException {

        }

        @Override
        public void onInputKey(int arg0, String arg1) throws RemoteException {
            //showMessage(getStar(arg0) + arg1 == null ? "" : arg1);

            pinHandler.obtainMessage(0x00, getStar(arg0) + String.format(" %d ", arg0) + (arg1 == null ? "" : arg1)).sendToTarget();
        }

        @Override
        public void onError(int arg0) throws RemoteException {
            //showMessage("读取PIN输入错误，错误码" + arg0);
            pinHandler.obtainMessage(0x00, getResources().getString(R.string.pin_input_error) + arg0).sendToTarget();
        }

        @Override
        public void onConfirmInput(byte[] arg0) throws RemoteException {
//			showMessage("PIN输入成功"
//					+ (null == arg0 ? ",您输入了空密�? : ",PIN�?
//							+ HexUtil.bcd2str(arg0)));
            Log.i("123456", "input success");
            pinHandler.obtainMessage(0x00, getResources().getString(R.string.pin_input_success) + (null == arg0 ?
                    getResources().getString(R.string.pin_input_null) : getResources().getString(R.string.pin_input_result)
                    + HexUtil.bcd2str(arg0))).sendToTarget();
        }

        @Override
        public void onCancelKeyPress() throws RemoteException {
            //showMessage("您按下了取消�?);
            pinHandler.obtainMessage(0x00, getResources().getString(R.string.pin_cancel)).sendToTarget();
        }
    }

    /**
     * 输入联机PIN
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午8:39:35
     */
    public void enterOnlinePIN(View v) {
        if (!supportExtPinPad && pinPadType == PinpadConstant.PinpadId.EXTERNAL) {
            showMessage(getResources().getString(R.string.pin_not_support));
            return;
        }
        final PinParam pinParam = new PinParam(mWorkKey, 0, "0000000000000000", PinpadConstant.KeyType.KEYTYPE_PEK, "0,4,5,6");
        pinParam.setTimeOut(60);
        showMessage(getResources().getString(R.string.pin_input));
        new Thread() {
            public void run() {
                try {
                    pinpad.getPin(pinParam.getParam(), new MyGetPinListener());
                } catch (RemoteException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }.start();
    }

    /**
     * Enter online PIN, custom password keybord
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午8:39:35
     */
    public void inputPin(View v) {
        if (!supportExtPinPad && pinPadType == PinpadConstant.PinpadId.EXTERNAL) {
            showMessage(getResources().getString(R.string.pin_not_support));
            return;
        }

        final PinParam pinParam = new PinParam(mWorkKey, 0, "0000000000000000", PinpadConstant.KeyType.KEYTYPE_PEK, "0,4,5,6");

        final AlertDialog.Builder builder = new AlertDialog.Builder(this,R.style.MyDialog);
        builder.setTitle(R.string.pin_online_or_offline)
                .setItems(new String[]{getString(R.string.pin_online), getString(R.string.pin_offline)},
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int position) {
                                switch (position) {
                                    case 0:
                                        pinParam.setPinType(0);
                                        break;
                                    case 1:
                                        pinParam.setPinType(1);
                                        break;
                                    default:
                                        break;
                                }
                                showMessage(getResources().getString(R.string.pin_input));
                                Handler handlerThree = new Handler(Looper.getMainLooper());
                                KeyBoard keyBoard = new KeyBoard(PinPadActivity.this, pinpad, pinParam.getParam(), new MyGetPinListener(), pinPadMode);
                                keyBoard.show();
                            }
                        })
                .show();
    }

    /**
     * dukptPIN
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午8:39:35
     */
    public void dukptDESInputPin(View v) {
        if (!supportExtPinPad && pinPadType == PinpadConstant.PinpadId.EXTERNAL) {
            showMessage(getResources().getString(R.string.pin_not_support));
            return;
        }
        final PinParam pinParam = new PinParam(mWorkKey, 0, "0000000000000000", PinpadConstant.KeyType.KEYTYPE_DUKPT_DES, "0,4,5,6");

        showMessage(getResources().getString(R.string.pin_input));
        new Thread() {
            @Override
            public void run() {
                byte[] ksn = null;
                try {
                    ksn = pinpad.getDUKPTKsn(mWorkKey, false);
                    if (ksn == null || ksn.length < 10) {
                        showMessage(" ksn fail ");
                        return;
                    }
                    if (ksn[9] == 0 && ksn[8] == 0 && (ksn[7] & 0x1F) == 0) {
                        showMessage(getString(R.string.pinpad_dukpt_uninitialize));
                        return;
                    }
                    showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(ksn));
                    pinpad.getPin(pinParam.getParam(), new MyGetPinListener());
                } catch (RemoteException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }

        }.start();
    }

    /**
     * @brief Calculate PINBLOCK for DUKPT AES key system
     * @author Victor（xiedianxin）
     * @date 2022/5/12 11:53
     */
    public void dukptAESInputPin(View v) {
        final String[] keyType = new String[]{"AES128", "AES192", "AES256", "2TDES", "3TDES"};
        AlertDialog.Builder dialog = new AlertDialog.Builder(this, R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_dukpt_aes_work_key_type))
                .setSingleChoiceItems(keyType, -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (!supportExtPinPad && pinPadType == PinpadConstant.PinpadId.EXTERNAL) {
                            showMessage(getResources().getString(R.string.pin_not_support));
                            return;
                        }
                        final PinParam pinParam = new PinParam(mWorkKey, 0, "0000000000000000", PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_128, "0,4,5,6");
                        switch (keyType[which]) {
                            case "AES128":
                                pinParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_128);
                                break;
                            case "AES192":
                                pinParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_192);
                                break;
                            case "AES256":
                                pinParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_256);
                                break;
                            case "2TDES":
                                pinParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_2TDES);
                                break;
                            case "3TDES":
                                pinParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_3TDES);
                                break;
                            default:
                                break;
                        }
                        showMessage(getResources().getString(R.string.pin_input));
                        new Thread() {
                            @Override
                            public void run() {
                                byte[] ksn = null;
                                try {
                                    ksn = pinpad.getDUKPTKsnExt(mWorkKey, 0,1);
                                    if (ksn == null || ksn.length < 12) {
                                        showMessage(" ksn fail ");
                                        return;
                                    }
                                    if (ksn[11] == 0 && ksn[10] == 0 && ksn[9] == 0 && ksn[8] == 0 ) {
                                        showMessage(getString(R.string.pinpad_dukpt_uninitialize));
                                        return;
                                    }
                                    showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(ksn));
                                    pinpad.getPin(pinParam.getParam(), new MyGetPinListener());
                                } catch (RemoteException e) {
                                    // TODO Auto-generated catch block
                                    e.printStackTrace();
                                }
                            }
                        }.start();
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    /**
     * Dupkt KSN  auto-increment test
     *
     * @param view
     */
    public void dukptDESAddKsn(View view) {
        try {
            byte[] ksn = pinpad.getDUKPTKsn(mWorkKey, true);
            if (ksn == null) {
                showMessage(getString(R.string.pinpad_get_increase_ksn_fail));
            } else {
                showMessage(getString(R.string.pinpad_get_increase_ksn) + HexUtil.bcd2str(ksn));
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief KSN auto-increment in DUKPT AES
     * @author Victor（xiedianxin）
     * @date 2022/5/12 11:55
     */
    public void dukptAESAddKsn(View view) {
        try {
            byte[] ksn = pinpad.getDUKPTKsnExt(mWorkKey, 1, 1);
            if (ksn == null) {
                showMessage(getString(R.string.pinpad_get_increase_ksn_fail));
            } else {
                showMessage(getString(R.string.pinpad_get_increase_ksn) + HexUtil.bcd2str(ksn));
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * enter the offline pin
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:19:10
     */
    public void enterOfflinePIN(View v) {
        if (!supportExtPinPad && pinPadType == PinpadConstant.PinpadId.EXTERNAL) {
            showMessage(getResources().getString(R.string.pin_not_support));
            return;
        }
        final PinParam pinParam = new PinParam(mWorkKey, 1, "0000000000000000", PinpadConstant.KeyType.KEYTYPE_PEK, "0,4,5,6");
        showMessage(getResources().getString(R.string.pin_input));
        new Thread() {
            @Override
            public void run() {
                try {
                    pinpad.getPin(pinParam.getParam(), new MyGetPinListener());
                } catch (RemoteException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }.start();
    }

//    Thread pinThread;
    /**
     * Top customize keyboard
     * @param
     */
    public void showTop(View view) {
        if (!supportExtPinPad && pinPadType == PinpadConstant.PinpadId.EXTERNAL) {
            showMessage(getResources().getString(R.string.pin_not_support));
            return;
        }
        final String[] mode = new String[]{"ONLINE", "OFFLINE"};
        AlertDialog.Builder dialog = new AlertDialog.Builder(this, R.style.MyDialog)
                .setTitle("please select ONLINE or OFFLINE")
                .setSingleChoiceItems(mode, 0, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (mode[which]) {
                            case "ONLINE":
                                pinType = 0;
                                break;
                            case "OFFLINE":
                                pinType = 1;
                                break;
                            default:
                                break;
                        }
                        dialog.dismiss();
                        final PinParam pinParam = new PinParam(mWorkKey, pinType, "0000000000000000", PinpadConstant.KeyType.KEYTYPE_PEK, "0,4,5,6");
                        pinParam.showTop(true)
                                .setTopText("*")
                                .setPinButtonTextColor(PinParam.PinButton.PIN_BUTTON_TEXT,"#15ff00")
                                .setPinButtonTextColor(PinParam.PinButton.PIN_BUTTON_DELETE,"#c7b100")
//                .setPinButtonTextColor(PinParam.PinButton.PIN_BUTTON_CLEAR,"#FFFF00")
//                .setPinButtonTextColor(PinParam.PinButton.PIN_BUTTON_ENTER,"#FFFF00")
//                .setPinButtonBackground(PinParam.PinButton.PIN_BUTTON_TEXT,"#FFFF00")
//                .setPinButtonBackground(PinParam.PinButton.PIN_BUTTON_DELETE,"#FFFF00")
                                .setPinButtonBackground(PinParam.PinButton.PIN_BUTTON_CLEAR,"#000000")
                                .setPinButtonBackground(PinParam.PinButton.PIN_BUTTON_ENTER,"#0001ff")
                                .setPinButtonTextSize(PinParam.PinButton.PIN_BUTTON_TEXT,20)
                                .setPinButtonTextSize(PinParam.PinButton.PIN_BUTTON_DELETE,20)
                                .setPinButtonTextSize(PinParam.PinButton.PIN_BUTTON_CLEAR,20)
                                .setPinButtonTextSize(PinParam.PinButton.PIN_BUTTON_ENTER,20)
                                .setPinButtonText(PinParam.PinButton.PIN_BUTTON_CLEAR, "/**/")
                                .setPinButtonText(PinParam.PinButton.PIN_BUTTON_ENTER, "->")
                                .setPinButtonText(PinParam.PinButton.PIN_BUTTON_DELETE, "|-");
                        showMessage(getResources().getString(R.string.pin_input));
                        new Thread() {
                            @Override
                            public void run() {
                                try {
                                    pinpad.getPin(pinParam.getParam(), new MyGetPinListener());
                                } catch (RemoteException e) {
                                    // TODO Auto-generated catch block
                                    e.printStackTrace();
                                }
                            }
                        }.start();
//                        pinThread.start();
                    }
                });
        dialog.show();
    }


    /**
     * Cancel enter pin
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:20:31
     */
    public void cancelInputPin(View v) {
        try {
            pinpad.stopGetPin();
            showMessage(getResources().getString(R.string.pin_input_abort_success));
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage(getResources().getString(R.string.pin_input_abort_error));
        }
    }

    /**
     * Injection PEK
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:33:29
     */
    public void injectPIK(View v) {
        try {
            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
            //showMessage("PIK 密文(�?�?+key);
            boolean flag = pinpad
                    .loadWorkKey(
                            PinpadConstant.KeyType.KEYTYPE_PEK,
                            mMainKey,
                            mWorkKey,
                            HexUtil.hexStringToByte(key), null);
//                            HexUtil.hexStringToByte("F40379AB9E0EC533F40379AB9E0EC533"),
//                            HexUtil.hexStringToByte("82E13665"));
            if (flag) {
                showMessage(getResources().getString(R.string.pin_pik_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_pik_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Injection TDK
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:38:18
     */
    public void injectTDK(View v) {
        try {
            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());

            showMessage(key);
            Log.i("123456", key);
            //showMessage("TDK 密文(�?�?+key);
            boolean flag = pinpad
                    .loadWorkKey(
                            PinpadConstant.KeyType.KEYTYPE_TDK,
                            mMainKey,
                            mWorkKey,
                            HexUtil.hexStringToByte(key), null);
//                            HexUtil.hexStringToByte("F40379AB9E0EC533F40379AB9E0EC533"),
//                            HexUtil.hexStringToByte("82E13665"));
            if (flag) {
                showMessage(getResources().getString(R.string.pin_tdk_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_tdk_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    // Password keyboard mode order
    public void setPinPadMode0(View v) {
        try {
            pinPadMode = ORDER;
            mPinPadMode0.setChecked(true);
            mPinPadMode1.setChecked(false);
            pinpad.setPinKeyboardMode(pinPadMode);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    // Password keyboard mode random
    public void setPinPadMode1(View v) {
        try {
            pinPadMode = RANDOM;
            mPinPadMode0.setChecked(false);
            mPinPadMode1.setChecked(true);
            pinpad.setPinKeyboardMode(pinPadMode);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    /**
     * Injection of MAK
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:38:25
     */
    public void injectMAK(View v) {
        try {
            String key = "31313131313131313131313131313131";
            boolean flag = pinpad.loadWorkKey(PinpadConstant.KeyType.KEYTYPE_MAK, mMainKey, mWorkKey, HexUtil.hexStringToByte(key), null);
//                            HexUtil.hexStringToByte("F40379AB9E0EC533F40379AB9E0EC533"),
//                            HexUtil.hexStringToByte("82E13665"));
            if (flag) {
                showMessage(getResources().getString(R.string.pin_mak_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_mak_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Calculate the MAC
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:48:33
     */
    public void getMac(View v) {
        int retCode = -1;
        final MacParam macParam = new MacParam(PinpadConstant.KeyType.KEYTYPE_MAK,mWorkKey, PinpadConstant.MacAlg.ANSIX919, HexUtil.hexStringToByte("2F114602005013F2B171127335160522"));
        byte[] mac = new byte[8];
        try {
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.pin_mac_919_mac_success1) + HexUtil.bcd2str(mac));
            }
            macParam.setAlgType(PinpadConstant.MacAlg.CUP);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.pin_mac_ecb_mac_success1) + HexUtil.bcd2str(mac));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Calculate the dukpt MAC
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午9:48:33
     */
    public void dukptDESGetMac(View v) {
        int retCode = -1;
        MacParam macParam = new MacParam(PinpadConstant.KeyType.KEYTYPE_DUKPT_DES, mWorkKey, PinpadConstant.MacAlg.ANSIX919, HexUtil.hexStringToByte("F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533"));
        byte[] mac = new byte[8];
        byte[] ksn = null;
        try {
            ksn = pinpad.getDUKPTKsn(mWorkKey, false);
            if (ksn == null || ksn.length < 10) {
                showMessage(" ksn fail ");
                return;
            }
            if (ksn[9] == 0 && ksn[8] == 0 && (ksn[7] & 0x1F) == 0) {
                showMessage(getString(R.string.pinpad_dukpt_uninitialize));
                return;
            }

            showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(ksn));
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.pin_mac_919_mac_success1) + HexUtil.bcd2str(mac));
            }
            macParam.setAlgType(PinpadConstant.MacAlg.CUP);
            showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(pinpad.getDUKPTKsn(mWorkKey, false)));
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.pin_mac_ecb_mac_success1) + HexUtil.bcd2str(mac));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * @brief Calculate MAC for DUKPT AES key system
     * @author Victor（xiedianxin）
     * @date 2022/5/12 11:55
     */
    public void dukptAESGetMac(View v) {
        final String[] keyType = new String[]{"AES128", "AES192", "AES256", "2TDES", "3TDES"};
        AlertDialog.Builder dialog = new AlertDialog.Builder(this, R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_dukpt_aes_work_key_type))
                .setSingleChoiceItems(keyType, -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int retCode = -1;
                        MacParam macParam = new MacParam(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_128, mWorkKey, PinpadConstant.MacAlg.CUP, HexUtil.hexStringToByte("F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533F40379AB9E0EC533"));
                        switch (keyType[which]) {
                            case "AES128":
                                macParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_128);
                                break;
                            case "AES192":
                                macParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_192);
                                break;
                            case "AES256":
                                macParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_256);
                                break;
                            case "2TDES":
                                macParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_2TDES);
                                break;
                            case "3TDES":
                                macParam.setKeyType(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_3TDES);
                                break;
                            default:
                                break;
                        }
                        byte[] mac = new byte[8];
                        byte[] ksn = null;
                        try {
                            ksn = pinpad.getDUKPTKsnExt(mWorkKey, 0,1);
                            if (ksn == null || ksn.length < 10) {
                                showMessage(" ksn fail ");
                                return;
                            }
                            if (ksn[11] == 0 && ksn[10] == 0 && ksn[9] == 0 && ksn[8] == 0 ) {
                                showMessage(getString(R.string.pinpad_dukpt_uninitialize));
                                return;
                            }
                            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX99CBC);
                            showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(pinpad.getDUKPTKsnExt(mWorkKey, 0,1)));
                            retCode = pinpad.getMac(macParam.getParam(), mac);
                            if (retCode != 0x00) {
                                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
                            } else {
                                showMessage(getResources().getString(R.string.aes_pin_mac_ansix99cbc_mac_success) + HexUtil.bcd2str(mac));
                            }

                            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX99ECB);
                            showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(pinpad.getDUKPTKsnExt(mWorkKey, 0,1)));
                            retCode = pinpad.getMac(macParam.getParam(), mac);
                            if (retCode != 0x00) {
                                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
                            } else {
                                showMessage(getResources().getString(R.string.aes_pin_mac_ansix99ecb_mac_success) + HexUtil.bcd2str(mac));
                            }

                            macParam.setAlgType(PinpadConstant.MacAlg.CUP);
                            showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(pinpad.getDUKPTKsnExt(mWorkKey, 0,1)));
                            retCode = pinpad.getMac(macParam.getParam(), mac);
                            if (retCode != 0x00) {
                                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
                            } else {
                                showMessage(getResources().getString(R.string.aes_pin_mac_cup_mac_success) + HexUtil.bcd2str(mac));
                            }
                        } catch (RemoteException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    public void dukptDESGetMacByMaxData(View v) {
        int retCode = -1;
        MacParam macParam = new MacParam(PinpadConstant.KeyType.KEYTYPE_DUKPT_DES_IPEK, mWorkKey, PinpadConstant.MacAlg.ANSIX919, HexUtil.hexStringToByte("C9D843BA38C0336C090FE960747DD91F354E516005CCDE5464E5E87207703FA2D7513B8D1EB88A38E71D107E321265C238E1675A33FAE5EFE5DD50B20D75731BEE28DEA866931E1D7C6FAC81314BF12505EC8CEE50225EBD7FFBA4B51835A3112F9C4E0A8125C252CEC258AA7B5A7C52D3D22B5AC05B5013D70776DE33BFE482B06E4573C76FB66CC075687E74354E252060419AFD7761ED19029DAE55F5C191C574E2B9069FD8B7789D05F6B893043F51BD1500D72F685491B41A972C04A80362C8856DBCF85EBAE5316B4B121D40F2E346F6CE5B355DC9F290E538B03F33E0404D8609564DFC74192C4ECEC5D1DB7796E05D4589F3174A3B335542FE675166535D94E4B6A6EB9C56ADFA33081DC3F5F9BBBB59A7C98C7923B6ADCA4F234B18809A3DBFA3B9C4DF9CEC76F11A023F3D6D14CA6C00D6C0B5C780F8F9E91BD7DA2B4317A54344194526444295689A78BF07811F821384C44B2BFF6D7959308CBAAA2881EC1B76F4C9DA5E08C422FFBACAE2184B8ADCC8D84FFF07AF6EB37D8D92B864B4F97352EE73CA2BE6721AA282CBF55AFA9E59C8E4B56CE1BE641234B75BF90465008BB012F716E213AD0EBE640C7AEE6E092FF99FE5B441979E5A283EED0DE288010C644BA74216438CA0D655DFD1489AC7E285A5CB8D26F64472F039FC65F65464D838550F012A55B4C21F8AD077F70BE6037485B2A884B46183F58FAFB44722FCC225F0F87B4B38F73E2751291058CC0CD7077FCA8F56D8F53A921BCD5F517CFDA6F5C63B3CD7497225EB40C81676F2888821FC5A9AC8FEA2E3D88DFED0B1B068945170C00584F7455BD8E95ABB111150F8190C0B8A35406BAF9E37EC4A8488A768E48F8DEB5B00312F0BF8D80D520AB84561314FBFE056899670787DE6FEE1963C35BA57B1499060157906FF821EE656E4CB36D92009D0C50E424AC37EBC3B4F24C332077D1460C536FBC48D4622A044A83503C10C2E921AD95E952DF75C2741B2730A6171D824683556AD30A125C9F4D4C12A57D62BD3B15BEBA25331163EAFD464AA527E0FF2E181B71ED60A4F530378526C80165E47509C175CA8339788F0F2CCB549510152A0123EE0938056DE2D88D8A97FDE2CD5016B57B5BB00F88ABDB799A49781917D8E8A2B6030FA69BE0552F21CF43C2E46B4B3A51FD6384A6B353BE59A7E2CC792536862866ABFCA9BD2A671922393D6E5EED20ACFED22A573A47EEF9195CF96BB339FA0E1E9C83F09E22CCA2E78D10B990141259A257391B61FB553A5FC5550855A1EAB659B517B4349788DE661F8DB8E490BC742AD07DACECEDC4BF35C3D4C239244B2700EEF5E29E8D5F3C7FAFC76429EF61765426DB4B36026440B89E09A155D67E1334E9C3D1DAA2C1AACFCD7805FE4D0BA2CD33D7572A3FE696CF25CD8E6F1A3C47864FF237D86E7F48D2BB992E4CD87FBF5A3E7825E7504BB11CB6EEE76FCD87412A68D890D7C589C4EE70B268C638704933C0D5F79FBD3FDE6246EC4790635D534A117E06E7D87CCBB79F7D27E36A290E33792CD76DC8D6F17BCA610CAC3043CF851BC505DBDE99889951E29C2DA74D373147CC851EE1F8848C9D3A43E4C73B6BB57CF45AABA5F0FA96984CBED0234F3DE40C2D31C4E3FE54A49B0DA1B88DE25A7B91F0220AED8E26EA2DC9E3F518D351643500F3DE3206AA0A345C46E3536ADB58D64D46FC2DADE5282F102C6B8CFA791A9970C3BA36C781CC546159956C566DB7529F53A77DE9E09C6B5481B2ACF5A276E3BC8BF5FD4A89D82941C04AB019938B8A7EDAC72817EBA93FD657700FCB7F41E042B22DBEDBF7919EB328D7EE296599FC673B4D458E3E3896F9669DCC0752A9B9DEA8215F747CE82A0D81B87393FE71A4BDADACBE2B8F726AB0CE94F1CC057C8D70220EE33146219C5BBE166970A900DA3C61A65EB8D89F10DB1A5934D34B8643F0F77038E00728A3CE21B81BE624E453B2CF5118FA9F0D40C5A0BB2CCCA3CB8CD843458C33692DF9081AE5C314B7334DEE7CB1D83C876AE84EB012CC2999DDA55641316D855585488E11D221221C691BC632CDD7CA11B78F4F8761FDDC21CAC862EAA094B17ECE9F098FC9EA245F5F0B1DAF2E4A32E62AF9AA193AE72171A60EC404599EB08DA58824C092D08D8D5F4C2BCE2A91D4F0BCA3978BFF6E1E6032D"));
        byte[] mac = new byte[8];
        try {
            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX99CBC);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.aes_pin_mac_ansix99cbc_mac_success)  + HexUtil.bcd2str(mac));
            }
            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX919);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.aes_pin_mac_ansix919_mac_success) + HexUtil.bcd2str(mac));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    public void macMaxDataByFixMak(View v) {
        int retCode = -1;
        MacParam macParam = new MacParam(PinpadConstant.KeyType.KEYTYPE_FIXED_MAK, mWorkKey, PinpadConstant.MacAlg.ANSIX99CBC, HexUtil.hexStringToByte("C9D843BA38C0336C090FE960747DD91F354E516005CCDE5464E5E87207703FA2D7513B8D1EB88A38E71D107E321265C238E1675A33FAE5EFE5DD50B20D75731BEE28DEA866931E1D7C6FAC81314BF12505EC8CEE50225EBD7FFBA4B51835A3112F9C4E0A8125C252CEC258AA7B5A7C52D3D22B5AC05B5013D70776DE33BFE482B06E4573C76FB66CC075687E74354E252060419AFD7761ED19029DAE55F5C191C574E2B9069FD8B7789D05F6B893043F51BD1500D72F685491B41A972C04A80362C8856DBCF85EBAE5316B4B121D40F2E346F6CE5B355DC9F290E538B03F33E0404D8609564DFC74192C4ECEC5D1DB7796E05D4589F3174A3B335542FE675166535D94E4B6A6EB9C56ADFA33081DC3F5F9BBBB59A7C98C7923B6ADCA4F234B18809A3DBFA3B9C4DF9CEC76F11A023F3D6D14CA6C00D6C0B5C780F8F9E91BD7DA2B4317A54344194526444295689A78BF07811F821384C44B2BFF6D7959308CBAAA2881EC1B76F4C9DA5E08C422FFBACAE2184B8ADCC8D84FFF07AF6EB37D8D92B864B4F97352EE73CA2BE6721AA282CBF55AFA9E59C8E4B56CE1BE641234B75BF90465008BB012F716E213AD0EBE640C7AEE6E092FF99FE5B441979E5A283EED0DE288010C644BA74216438CA0D655DFD1489AC7E285A5CB8D26F64472F039FC65F65464D838550F012A55B4C21F8AD077F70BE6037485B2A884B46183F58FAFB44722FCC225F0F87B4B38F73E2751291058CC0CD7077FCA8F56D8F53A921BCD5F517CFDA6F5C63B3CD7497225EB40C81676F2888821FC5A9AC8FEA2E3D88DFED0B1B068945170C00584F7455BD8E95ABB111150F8190C0B8A35406BAF9E37EC4A8488A768E48F8DEB5B00312F0BF8D80D520AB84561314FBFE056899670787DE6FEE1963C35BA57B1499060157906FF821EE656E4CB36D92009D0C50E424AC37EBC3B4F24C332077D1460C536FBC48D4622A044A83503C10C2E921AD95E952DF75C2741B2730A6171D824683556AD30A125C9F4D4C12A57D62BD3B15BEBA25331163EAFD464AA527E0FF2E181B71ED60A4F530378526C80165E47509C175CA8339788F0F2CCB549510152A0123EE0938056DE2D88D8A97FDE2CD5016B57B5BB00F88ABDB799A49781917D8E8A2B6030FA69BE0552F21CF43C2E46B4B3A51FD6384A6B353BE59A7E2CC792536862866ABFCA9BD2A671922393D6E5EED20ACFED22A573A47EEF9195CF96BB339FA0E1E9C83F09E22CCA2E78D10B990141259A257391B61FB553A5FC5550855A1EAB659B517B4349788DE661F8DB8E490BC742AD07DACECEDC4BF35C3D4C239244B2700EEF5E29E8D5F3C7FAFC76429EF61765426DB4B36026440B89E09A155D67E1334E9C3D1DAA2C1AACFCD7805FE4D0BA2CD33D7572A3FE696CF25CD8E6F1A3C47864FF237D86E7F48D2BB992E4CD87FBF5A3E7825E7504BB11CB6EEE76FCD87412A68D890D7C589C4EE70B268C638704933C0D5F79FBD3FDE6246EC4790635D534A117E06E7D87CCBB79F7D27E36A290E33792CD76DC8D6F17BCA610CAC3043CF851BC505DBDE99889951E29C2DA74D373147CC851EE1F8848C9D3A43E4C73B6BB57CF45AABA5F0FA96984CBED0234F3DE40C2D31C4E3FE54A49B0DA1B88DE25A7B91F0220AED8E26EA2DC9E3F518D351643500F3DE3206AA0A345C46E3536ADB58D64D46FC2DADE5282F102C6B8CFA791A9970C3BA36C781CC546159956C566DB7529F53A77DE9E09C6B5481B2ACF5A276E3BC8BF5FD4A89D82941C04AB019938B8A7EDAC72817EBA93FD657700FCB7F41E042B22DBEDBF7919EB328D7EE296599FC673B4D458E3E3896F9669DCC0752A9B9DEA8215F747CE82A0D81B87393FE71A4BDADACBE2B8F726AB0CE94F1CC057C8D70220EE33146219C5BBE166970A900DA3C61A65EB8D89F10DB1A5934D34B8643F0F77038E00728A3CE21B81BE624E453B2CF5118FA9F0D40C5A0BB2CCCA3CB8CD843458C33692DF9081AE5C314B7334DEE7CB1D83C876AE84EB012CC2999DDA55641316D855585488E11D221221C691BC632CDD7CA11B78F4F8761FDDC21CAC862EAA094B17ECE9F098FC9EA245F5F0B1DAF2E4A32E62AF9AA193AE72171A60EC404599EB08DA58824C092D08D8D5F4C2BCE2A91D4F0BCA3978BFF6E1E6032D"));
        byte[] mac = new byte[8];
        try {
            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX99CBC);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.aes_pin_mac_ansix99cbc_mac_success)  + HexUtil.bcd2str(mac));
            }

            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX919);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.aes_pin_mac_ansix919_mac_success) + HexUtil.bcd2str(mac));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void macMaxDataByMak(View v) {
        int retCode = -1;
        MacParam macParam = new MacParam(PinpadConstant.KeyType.KEYTYPE_MAK, mWorkKey, PinpadConstant.MacAlg.ANSIX99CBC, HexUtil.hexStringToByte("C9D843BA38C0336C090FE960747DD91F354E516005CCDE5464E5E87207703FA2D7513B8D1EB88A38E71D107E321265C238E1675A33FAE5EFE5DD50B20D75731BEE28DEA866931E1D7C6FAC81314BF12505EC8CEE50225EBD7FFBA4B51835A3112F9C4E0A8125C252CEC258AA7B5A7C52D3D22B5AC05B5013D70776DE33BFE482B06E4573C76FB66CC075687E74354E252060419AFD7761ED19029DAE55F5C191C574E2B9069FD8B7789D05F6B893043F51BD1500D72F685491B41A972C04A80362C8856DBCF85EBAE5316B4B121D40F2E346F6CE5B355DC9F290E538B03F33E0404D8609564DFC74192C4ECEC5D1DB7796E05D4589F3174A3B335542FE675166535D94E4B6A6EB9C56ADFA33081DC3F5F9BBBB59A7C98C7923B6ADCA4F234B18809A3DBFA3B9C4DF9CEC76F11A023F3D6D14CA6C00D6C0B5C780F8F9E91BD7DA2B4317A54344194526444295689A78BF07811F821384C44B2BFF6D7959308CBAAA2881EC1B76F4C9DA5E08C422FFBACAE2184B8ADCC8D84FFF07AF6EB37D8D92B864B4F97352EE73CA2BE6721AA282CBF55AFA9E59C8E4B56CE1BE641234B75BF90465008BB012F716E213AD0EBE640C7AEE6E092FF99FE5B441979E5A283EED0DE288010C644BA74216438CA0D655DFD1489AC7E285A5CB8D26F64472F039FC65F65464D838550F012A55B4C21F8AD077F70BE6037485B2A884B46183F58FAFB44722FCC225F0F87B4B38F73E2751291058CC0CD7077FCA8F56D8F53A921BCD5F517CFDA6F5C63B3CD7497225EB40C81676F2888821FC5A9AC8FEA2E3D88DFED0B1B068945170C00584F7455BD8E95ABB111150F8190C0B8A35406BAF9E37EC4A8488A768E48F8DEB5B00312F0BF8D80D520AB84561314FBFE056899670787DE6FEE1963C35BA57B1499060157906FF821EE656E4CB36D92009D0C50E424AC37EBC3B4F24C332077D1460C536FBC48D4622A044A83503C10C2E921AD95E952DF75C2741B2730A6171D824683556AD30A125C9F4D4C12A57D62BD3B15BEBA25331163EAFD464AA527E0FF2E181B71ED60A4F530378526C80165E47509C175CA8339788F0F2CCB549510152A0123EE0938056DE2D88D8A97FDE2CD5016B57B5BB00F88ABDB799A49781917D8E8A2B6030FA69BE0552F21CF43C2E46B4B3A51FD6384A6B353BE59A7E2CC792536862866ABFCA9BD2A671922393D6E5EED20ACFED22A573A47EEF9195CF96BB339FA0E1E9C83F09E22CCA2E78D10B990141259A257391B61FB553A5FC5550855A1EAB659B517B4349788DE661F8DB8E490BC742AD07DACECEDC4BF35C3D4C239244B2700EEF5E29E8D5F3C7FAFC76429EF61765426DB4B36026440B89E09A155D67E1334E9C3D1DAA2C1AACFCD7805FE4D0BA2CD33D7572A3FE696CF25CD8E6F1A3C47864FF237D86E7F48D2BB992E4CD87FBF5A3E7825E7504BB11CB6EEE76FCD87412A68D890D7C589C4EE70B268C638704933C0D5F79FBD3FDE6246EC4790635D534A117E06E7D87CCBB79F7D27E36A290E33792CD76DC8D6F17BCA610CAC3043CF851BC505DBDE99889951E29C2DA74D373147CC851EE1F8848C9D3A43E4C73B6BB57CF45AABA5F0FA96984CBED0234F3DE40C2D31C4E3FE54A49B0DA1B88DE25A7B91F0220AED8E26EA2DC9E3F518D351643500F3DE3206AA0A345C46E3536ADB58D64D46FC2DADE5282F102C6B8CFA791A9970C3BA36C781CC546159956C566DB7529F53A77DE9E09C6B5481B2ACF5A276E3BC8BF5FD4A89D82941C04AB019938B8A7EDAC72817EBA93FD657700FCB7F41E042B22DBEDBF7919EB328D7EE296599FC673B4D458E3E3896F9669DCC0752A9B9DEA8215F747CE82A0D81B87393FE71A4BDADACBE2B8F726AB0CE94F1CC057C8D70220EE33146219C5BBE166970A900DA3C61A65EB8D89F10DB1A5934D34B8643F0F77038E00728A3CE21B81BE624E453B2CF5118FA9F0D40C5A0BB2CCCA3CB8CD843458C33692DF9081AE5C314B7334DEE7CB1D83C876AE84EB012CC2999DDA55641316D855585488E11D221221C691BC632CDD7CA11B78F4F8761FDDC21CAC862EAA094B17ECE9F098FC9EA245F5F0B1DAF2E4A32E62AF9AA193AE72171A60EC404599EB08DA58824C092D08D8D5F4C2BCE2A91D4F0BCA3978BFF6E1E6032D"));
        byte[] mac = new byte[8];
        try {
            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX99CBC);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.aes_pin_mac_ansix99cbc_mac_success)  + HexUtil.bcd2str(mac));
            }

            macParam.setAlgType(PinpadConstant.MacAlg.ANSIX919);
            retCode = pinpad.getMac(macParam.getParam(), mac);
            if (retCode != 0x00) {
                showMessage(getResources().getString(R.string.pin_mac_error_code) + retCode);
            } else {
                showMessage(getResources().getString(R.string.aes_pin_mac_ansix919_mac_success) + HexUtil.bcd2str(mac));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * dukpt encrypt data
     *
     * @param view
     */
    public void dukptGetDataEncrypt(View view) {
        String inData = "12345678901234560987654321654321";
        String cbcData = "1122334455667788";
        int re = 0;
        showMessage(getResources().getString(R.string.pin_encrypted_data) + inData);
        try {
            // showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(pinpad.getDUKPTKsn(mWorkKey, false)));
          /*  byte[] encryptData = pinpad.algorithmCal(mWorkKey, 8,
                    1, 57, HexUtil.hexStringToByte(inData),
                    HexUtil.hexStringToByte(cbcData));*/
            byte[] encryptData = new byte[16];
            byte[] ksn = null;

            ksn = pinpad.getDUKPTKsn(mWorkKey, false);
            if (ksn == null || ksn.length < 10) {
                showMessage(" ksn fail ");
                return;
            }
            if (ksn[9] == 0 && ksn[8] == 0 && (ksn[7] & 0x1F) == 0) {
                showMessage(getString(R.string.pinpad_dukpt_uninitialize));
                return;
            }

            showMessage(getString(R.string.pinpad_get_ksn) + HexUtil.bcd2str(ksn));

            re = pinpad.cryptByDukptDataKey(mWorkKey, (byte) PinpadConstant.BasicAlg.ALG_ENCRYPT_DES_CBC,
                    HexUtil.hexStringToByte(inData), HexUtil.hexStringToByte(cbcData), encryptData);
            if (re != 0) {
                showMessage(getResources().getString(R.string.pin_data_encryption_fail) + re);
                return;
            }
            /*byte[] encryptData = pinpad.algorithmCal(0, 11,
                    HexUtil.hexStringToByte(inData),
                    null);*/
            if (encryptData == null || encryptData.length == 0) {
                showMessage(getResources().getString(R.string.pin_data_encryption_fail));
            } else {
                showMessage(getResources().getString(R.string.pin_data_encryption_success) + HexUtil.bcd2str(encryptData));
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * encrypt tdk
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void encryptByTdk(View v) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.TDK_data_encryption))
                //.setMessage(getResources().getString(R.string.pinpad_inject_main_no_user))
                .setNegativeButton("CBC", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //byte[] cv = null;

                        try {
                          /*  cv = pinpad.getKeyCheckValue(PinpadConstant.KeyType.KEYTYPE_TMK, mWorkKey);
                            if (cv == null) {
                                Log.i("123456", "cv == null");
                            }
                            Log.i("123456", cv.length + " kcv:" + HexUtil.bcd2str(cv));*/

                            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            String iv = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            showMessage(getResources().getString(R.string.pin_encrypted_data) + key);
                            showMessage(" iv:" + iv);
                            Log.i("123456", key);
                            Log.i("123456", iv);
                            byte[] entryData = new byte[key.length() / 2];
                            int flag = pinpad.cryptByTdk(mWorkKey, (byte) PinpadConstant.BasicAlg.ALG_ENCRYPT_DES_CBC, HexUtil.hexStringToByte(key),
                                    HexUtil.hexStringToByte(iv), entryData);
                            //Log.i("123456", "22");

                            if (flag == 0) {
                                showMessage(getResources().getString(R.string.pin_data_encryption_success) + HexUtil.bcd2str(entryData));
                            } else {
                                showMessage(getResources().getString(R.string.pin_data_encryption_fail) + flag);
                            }
                        } catch (RemoteException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                    }
                })
                .setPositiveButton("ECB", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            showMessage(getResources().getString(R.string.pin_encrypted_data) + key);
                            Log.i("123456", key);
                            byte[] entryData = new byte[key.length() / 2];
                            int flag = pinpad.cryptByTdk(mWorkKey, (byte) PinpadConstant.BasicAlg.ALG_ENCRYPT_DES_ECB, HexUtil.hexStringToByte(key), null, entryData);
                            if (flag == 0) {
                                showMessage(getResources().getString(R.string.pin_data_encryption_success) + HexUtil.bcd2str(entryData));
                            } else {
                                showMessage(getResources().getString(R.string.pin_data_encryption_fail) + flag);
                            }
                        } catch (RemoteException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                    }
                });

        dialog.show();
    }

    public void decryptByTdk(View v) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.TDK_data_decryption))
                //.setMessage(getResources().getString(R.string.pinpad_inject_main_no_user))
                .setNegativeButton("CBC", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //byte[] cv = null;

                        try {
                          /*  cv = pinpad.getKeyCheckValue(PinpadConstant.KeyType.KEYTYPE_TMK, mWorkKey);
                            if (cv == null) {
                                Log.i("123456", "cv == null");
                            }
                            Log.i("123456", cv.length + " kcv:" + HexUtil.bcd2str(cv));*/

                            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            String iv = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            showMessage(getResources().getString(R.string.pin_encrypted_data) + key);
                            showMessage(" iv:" + iv);
                            Log.i("123456", key);
                            Log.i("123456", iv);
                            byte[] entryData = new byte[key.length() / 2];
                            int flag = pinpad.cryptByTdk(mWorkKey, (byte) PinpadConstant.BasicAlg.ALG_DECRYPT_DES_CBC, HexUtil.hexStringToByte(key),
                                    HexUtil.hexStringToByte(iv), entryData);
                            //Log.i("123456", "22");
                            if (flag == 0) {
                                showMessage(getResources().getString(R.string.pin_data_decryption_success) + HexUtil.bcd2str(entryData));
                            } else {
                                showMessage(getResources().getString(R.string.pin_data_decryption_fail) + flag);
                            }
                        } catch (RemoteException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                    }
                })
                .setPositiveButton("ECB", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            showMessage(getResources().getString(R.string.pin_encrypted_data) + key);
                            Log.i("123456", key);
                            byte[] entryData = new byte[key.length() / 2];
                            int flag = pinpad.cryptByTdk(mWorkKey, (byte) PinpadConstant.BasicAlg.ALG_DECRYPT_DES_ECB, HexUtil.hexStringToByte(key), null, entryData);
                            if (flag == 0) {
                                showMessage(getResources().getString(R.string.pin_data_encryption_success) + HexUtil.bcd2str(entryData));
                            } else {
                                showMessage(getResources().getString(R.string.pin_data_encryption_fail) + flag);
                            }
                        } catch (RemoteException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                    }
                });

        dialog.show();
    }

    /**
     * External password keyboard display
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:00:58
     */
    public void display(View v) {
        try {
            boolean flag = pinpad.display("余额:", "2000.00");
            if (flag) {
                showMessage(getResources().getString(R.string.pin_external_password_keyboard_displayed_success));
            } else {
                showMessage(getResources().getString(R.string.pin_external_password_keyboard_displayed_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * get random
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:01:26
     */
    public void getRandom(View v) {
        try {
            byte[] data = pinpad.getRandom();
            if (null != data) {
                showMessage(getResources().getString(R.string.pin_get_random_no_success) + HexUtil.bcd2str(data));
            } else {
                showMessage(getResources().getString(R.string.pin_get_random_no_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 确认PIn输入
     *
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:17
     */
    public void confirmGetPin(View v) {
        try {
            pinpad.confirmGetPin();
            showMessage(getResources().getString(R.string.pin_confirm_input_success));
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Inject the plaintext master secret key
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectMain(View v) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.inject_the_master_key_plain_text))
                .setMessage(getResources().getString(R.string.pinpad_inject_main_no_user))
                .setNegativeButton(getResources().getString(R.string.cancel), null)
                .setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            Log.i("123456", key);
                            showMessage(getResources().getString(R.string.pin_master_key_text) + key);
                            boolean flag = pinpad.loadMainkey(mMainKey, HexUtil.hexStringToByte(key), null);

                            if (flag) {
                                showMessage(getResources().getString(R.string.pin_master_key_inject_success));
                            } else {
                                showMessage(getResources().getString(R.string.pin_master_key_inject_fail));
                            }
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }
                });
        dialog.show();
    }

    /**
     * Inject DUKPT key
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void loadDukptDesBDK(View v) {

        AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_inject_dukpt_key_bdk))
                .setMessage(getResources().getString(R.string.pinpad_inject_dukpt_des_key))
                .setNegativeButton(getResources().getString(R.string.cancel), null)
                .setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            String ksn = "AABBCC12345678000000";
                            String dukpt = "11223344556677889900AABBCCDDEEFF";

                            showMessage("KSN = " + ksn.toUpperCase() + "\nBDK=" + dukpt.toUpperCase());

                            boolean flag = pinpad.loadDukptBDK(mWorkKey, HexUtil.hexStringToByte(dukpt.toUpperCase()),
                                    HexUtil.hexStringToByte(ksn.toUpperCase()));

                            if (flag) {
                                showMessage(getResources().getString(R.string.pin_dukpt_key_inject_success));
                            } else {
                                showMessage(getResources().getString(R.string.pin_dukpt_key_inject_fail));
                            }
                            dialog.dismiss();
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }
                });
        dialog.show();
    }

    /**
     * @brief Inject DUKPT AES key
     * @author Victor（xiedianxin）
     * @date 2022/5/12 11:53
     */
    public void loadDukptAesBDK(View v) {
        final String[] keyType = new String[]{"AES128", "AES192", "AES256"};
        final AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_inject_dukpt_key_bdk))
                .setSingleChoiceItems(keyType, -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Log.d("DUKPT AES", "onClick: KeyType" + which);
                        String ksn = "CCBBAA123456780000000000";
                        String dukpt = null;
                        switch (keyType[which]) {
                            case "AES128":
                                dukpt = "11223344556677889900AABBCCDDEEFF";
                                break;
                            case "AES192":
                                dukpt = "111122223333444455556666777788889999AABBCCDDEEFF";
                                break;
                            case "AES256":
                                dukpt = "1111222233334444555566667777888899990000AAAABBBBCCCCDDDDEEEEFFFF";
                                break;
                            default:
                                break;
                        }

                        if (dukpt != null) {
                            showMessage("KSN = " + ksn.toUpperCase() + "\nBDK=" + dukpt.toUpperCase());
                        }

                        boolean flag = false;
                        try {
                            flag = pinpad.loadDuKPTkey(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_KEY, mWorkKey, HexUtil.hexStringToByte(dukpt.toUpperCase()),
                                    HexUtil.hexStringToByte(ksn.toUpperCase()));
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }

                        if (flag) {
                            showMessage(getResources().getString(R.string.pin_dukpt_key_inject_success));
                        } else {
                            showMessage(getResources().getString(R.string.pin_dukpt_key_inject_fail));
                        }
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    /**
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void loadDukptIPEK(View v) {

        AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_inject_dukpt_key_bdk))
                .setMessage(getResources().getString(R.string.pinpad_inject_dukpt_des_key))
                .setNegativeButton(getResources().getString(R.string.cancel), null)
                .setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            String ksn = "AABBCC12345678000000";
                            String dukpt = "11223344556677889900AABBCCDDEEFF";

                            showMessage("KSN = " + ksn.toUpperCase() + "\nIPEK=" + dukpt.toUpperCase());

                            boolean flag = pinpad.loadDukptIPEK(mWorkKey, HexUtil.hexStringToByte(dukpt.toUpperCase()),
                                    HexUtil.hexStringToByte(ksn.toUpperCase()));

                            if (flag) {
                                showMessage(getResources().getString(R.string.pin_dukpt_key_inject_success));
                            } else {
                                showMessage(getResources().getString(R.string.pin_dukpt_key_inject_fail));
                            }
                            dialog.dismiss();
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }
                });
        dialog.show();
    }

//    private void initDialogMainKey() {
//        mDialogContent = View.inflate(this, R.layout.setting_put_mainkey_dialog, null);
//        mDialogContentMainKeyNum = mDialogContent.findViewById(R.id.mainkey_num_text);
//        mDialogContentMainKeyNumEdt = mDialogContent.findViewById(R.id.mainkey_num_edt);
//        mDialogContentMainKeyVal = mDialogContent.findViewById(R.id.mainkey_val_text);
//        mDialogContentMainKeyValEdt = mDialogContent.findViewById(R.id.mainkey_val_edt);
//        mDialogContentMainKeyNum.setText(this.getString(R.string.input_ksn));
//        mDialogContentMainKeyVal.setText(this.getString(R.string.input_dukpt_ipek));
//    }

    /**
     * Injecting the TEK encrypted master secret
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectEntryMain(View v) {
        try {
            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
            showMessage(getResources().getString(R.string.pin_master_key_cipher_text) + key);
            boolean flag = pinpad.loadEncryptMainkey(mMainKey, mMainKey, HexUtil.hexStringToByte(key), null);

            if (flag) {
                showMessage(getResources().getString(R.string.pin_master_key_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_master_key_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Injecting the TEK encrypted mak
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectTWKMAK(View v) {
        try {
            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
            //showMessage("MAK 密文(TEK)�?+key);
            boolean flag = pinpad.loadTWK(PinpadConstant.KeyType.KEYTYPE_MAK, mMainKey, mWorkKey, HexUtil.hexStringToByte(key), null);

            if (flag) {
                showMessage(getResources().getString(R.string.pin_job_key_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_job_key_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Injecting the TEK encrypted PEK?
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectTWKPIK(View v) {
        try {
            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
            //showMessage("PIK 密文(TEK)�?+key);
            boolean flag = pinpad.loadTWK(PinpadConstant.KeyType.KEYTYPE_PEK, mMainKey, mWorkKey, HexUtil.hexStringToByte(key), null);

            if (flag) {
                showMessage(getResources().getString(R.string.pin_job_key_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_job_key_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Injecting the TEK encrypted TDK
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectTWKTDK(View v) {
        try {
            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
            //showMessage("TDK 密文(TEK)�?+key);
            boolean flag = pinpad.loadTWK(PinpadConstant.KeyType.KEYTYPE_TDK, mMainKey, mWorkKey, HexUtil.hexStringToByte(key), null);

            if (flag) {
                showMessage(getResources().getString(R.string.pin_job_key_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_job_key_inject_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    public void injectFixPEK(View v) throws RemoteException {
        String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
        boolean flag = pinpad
                .loadKey(
                        mDefaultKeyIndex,
                        PinpadConstant.KeyType.KEYTYPE_FIXED_PEK,
                        HexUtil.hexStringToByte(key), null);

        showMessage("KEY_TYPE =FIX PEK,KeyIndex=0,Key=" + key);

        if (flag) {
            showMessage(getResources().getString(R.string.pin_inject_success));
        } else {
            showMessage(getResources().getString(R.string.pin_inject_fail));
        }
    }

    public void injectFixMAK(View v) throws RemoteException {
        String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
        boolean flag = pinpad
                .loadKey(
                        mDefaultKeyIndex,
                        PinpadConstant.KeyType.KEYTYPE_FIXED_MAK,
                        HexUtil.hexStringToByte(key), null);

        showMessage("KEY_TYPE =FIX MAK,KeyIndex=0,Key=" + key);

        if (flag) {
            showMessage(getResources().getString(R.string.pin_inject_success));
        } else {
            showMessage(getResources().getString(R.string.pin_inject_fail));
        }
    }

    public void injectFixTDK(View v) throws RemoteException {
        String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
        boolean flag = pinpad
                .loadKey(
                        mDefaultKeyIndex,
                        PinpadConstant.KeyType.KEYTYPE_FIXED_TDK,
                        HexUtil.hexStringToByte(key), null);

        showMessage("KEY_TYPE =FIX TDK,KeyIndex=0,Key=" + key);

        if (flag) {
            showMessage(getResources().getString(R.string.pin_inject_success));
        } else {
            showMessage(getResources().getString(R.string.pin_inject_fail));
        }
    }

    /**
     * delete key
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void deletePedKey(View v) {
        try {
/*
            boolean re = pinpad.loadTr31EncryptMainkey(0x00, 0x01,
                    "B0080K0TE00E0000EDCCC93CD6AE0198B0EB4D8C207AD3BA3F2BE27EF685CEDDC2999380D6C1F064".getBytes(),
                    new byte[]{0x69, 0x2E, 0x4B});
            if (re) {
                Log.i("123456", "true");
            } else {
                Log.i("123456", "false");
            }
            Log.i("123456", "loadTr31EncryptMainkey");*/

            boolean flag = pinpad.deletePedKey(3, 2, 1);

            if (flag) {
                showMessage(getResources().getString(R.string.pin_delete_key_success));
            } else {
                showMessage(getResources().getString(R.string.pin_detete_key_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Injecting the TEK
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectTEK(View v) {
//            boolean flag = pinpad.loadMainkey(mMainKey, HexUtil.hexStringToByte("11111111111111111111111111111111"), null);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_inject_tek_key))
                .setMessage(getResources().getString(R.string.pinpad_inject_tek_no_user))
                .setNegativeButton(getResources().getString(R.string.cancel), null)
                .setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
                            //showMessage("TEK 明文�?+key);
                            boolean flag = pinpad.loadTEK(mMainKey, HexUtil.hexStringToByte(key), null);

                            if (flag) {
                                showMessage(getResources().getString(R.string.pin_tek_inject_success));
                            } else {
                                showMessage(getResources().getString(R.string.pin_tek_inject_fail));
                            }
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }
                });
        dialog.show();
    }

    public void loadKBPKKey(View v) {
        String key = null;
        try {
            key = "414125234543A2345BCD243412412461";
            boolean flag = pinpad.loadKey(
                    mDefaultKeyIndex,
                    PinpadConstant.KeyType.KEYTYPE_FIXED_AESPEK,
                    HexUtil.hexStringToByte(key), null);

            showMessage("KEY_TYPE =KBPK ,KeyIndex="+mDefaultKeyIndex+",Key=" + key);

            if (flag) {
                showMessage(getResources().getString(R.string.pin_inject_success));
            } else {
                showMessage(getResources().getString(R.string.pin_inject_fail));
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void loadKeyByTr31Mode(View v) {
        String key = null;
        try {
            //D
            key = "D0112P0AB00E0000F22D9C058A74E5AB0BE50C4FE214FBA787AEE3AF857A243C03177E3C8FAF80CA28E9C5F1F3B14C37D96F501DF88464C4";
            // key = "B0080P0TB00E000042D462E6C69B4BC5D3291FB3CEDDEAC98B1E5ABF6CF0D9CF0CE035C4455AF2CF";
            BytesTypeValue bytesTypeValue = new BytesTypeValue();
            showMessage(getResources().getString(R.string.pin_encrypted_data) + key);
            //KeyType kbpkKeyType, int kbpkKeyIndex,int saveKeyIndex, String tr31Data,byte[] ksn,byte[] packageName,BytesTypeValue keyCheckValue
            int flag = pinpad.loadKeyByTr31Mode(KeyType.KEY_TYPE_SPECIAL,mDefaultKeyIndex,mDefaultKeyIndex, key,
                    null,null,bytesTypeValue);
            if (flag == 0) {
                showMessage(getResources().getString(R.string.pin_data_encryption_success) +HexUtil.bcd2str(bytesTypeValue.getData()));
            } else {
                showMessage(getResources().getString(R.string.pin_data_encryption_fail) + flag);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public byte[] genRSAKeyPair() {
        KeyPairGenerator keyPairGen = null;
        try {
            keyPairGen = KeyPairGenerator.getInstance("RSA");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        keyPairGen.initialize(2048);
        KeyPair keyPair = keyPairGen.genKeyPair();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        byte[] oriPublicKeyBytes = publicKey.getModulus().toByteArray();
        byte[] publicKeyBytes = new byte[256];
        int len = oriPublicKeyBytes.length;
        showMessage("publicKeyBytes.length: " + len);
        if (len == 255) {
            showMessage("generate keypair error");
            return null;
        } else if (len == 257) {
            System.arraycopy(oriPublicKeyBytes, 1, publicKeyBytes, 0, 256);
        }
        String publicKeyStr = HexUtil.bcd2str(publicKeyBytes);
        String privateKeyStr = HexUtil.bcd2str(privateKey.getPrivateExponent().toByteArray());
        Log.d("lida", "publicKeyStr: " + publicKeyStr);
        Log.d("lida", "privateKeyStr: " + privateKeyStr);
        AsymmetricKey asymmetricKey = new AsymmetricKey(AsyKeyType.ASY_KEY_TYPE_RSA, 0);
        asymmetricKey.setAsyKeyRsaN(publicKeyBytes);
        asymmetricKey.setAsyKeyRsaE(new byte[]{0x01, 0x00, 0x01});
        BytesTypeValue bytesTypeValue = new BytesTypeValue();
        try {
            pinpad.genKBPKKey(Tr31Mode.MODE_B, KeyType.KEY_TYPE_TEK, 0, asymmetricKey, null, bytesTypeValue);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Log.d("lida", "bytesTypeValue: " + HexUtil.bcd2str(bytesTypeValue.getData()));
        if (bytesTypeValue.getData() == null || bytesTypeValue.getData().length == 0) {
            return null;
        }
        byte[] plainKBPKKey = decryptRSA(privateKey, bytesTypeValue.getData());
        showMessage("plainKBPKKey: " + HexUtil.bcd2str(plainKBPKKey));
        Log.d("lida", "plainKBPKKey: " + HexUtil.bcd2str(plainKBPKKey));
        return plainKBPKKey;
    }

    public byte[] decryptRSA(RSAPrivateKey priKey, byte[] inputByte) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, priKey);
            return cipher.doFinal(inputByte);
        }catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getPlainKey(int len) {
        int length = len; // 十六进制字符串的长度（这将生成一个64位的随机数，因为每两个十六进制字符代表一个字节）
        Random random = new Random();
        StringBuilder sb = new StringBuilder(length);

        // 生成length个随机字节
        for (int i = 0; i < length / 2; i++) {
            // nextInt(256)生成0到255之间的随机整数，这对应于一个字节的所有可能值
            int randomByte = random.nextInt(256);
            // 将字节转换为十六进制字符串并添加到StringBuilder中
            sb.append(String.format("%02X", randomByte));
        }

        // 将生成的十六进制字符串转换为大写（可选）
        String hexRandom = sb.toString().toUpperCase();

        System.out.println("十六进制随机数: " + hexRandom);
        return hexRandom;
    }

    public void Tr31ModeTest(View view) {
        showProgressDialog(this);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    byte[] plainKBPKKey = genRSAKeyPair();
                    if (plainKBPKKey != null) {
                        HexUtil.TR31D tr31d = new HexUtil.TR31D();
//        byte[] kbpk = HexUtil.hexStringToByte("4371647823642347367586754376575311111111111112222222256456445566");
//                    byte[] plainKey = HexUtil.hexStringToByte("978983247832847738489234728923928888888888888888");
                        byte[] plainKey = HexUtil.hexStringToByte(getPlainKey(48));
                        byte[] random = HexUtil.hexStringToByte("3764892346238783753846534566384975634787589347895379573450");
                        String resultStr = null;

                        resultStr = tr31d.EncryptToPack(plainKBPKKey, "D0112P0TE00E0000", plainKey, random);
                        Log.d("lida", "EncryptToPack resultStr = " + resultStr);
                        BytesTypeValue bytesTypeValue = new BytesTypeValue();
                        int ret = pinpad.loadKeyByTr31Mode(KeyType.KEY_TYPE_TEK, 0, 1, resultStr, null, null, bytesTypeValue);
                        Log.d("lida", "ret = " + ret);
                        Log.d("lida", "bytesTypeValue = " + HexUtil.bcd2str(bytesTypeValue.getData()));
                        showMessage("return key: " + HexUtil.bcd2str(bytesTypeValue.getData()));
                        showMessage("kcv = " + HexUtil.bcd2str(pinpad.getKeyCheckValue(KeyType.KEY_TYPE_PEK.getType(), 1)));
                        showMessage("test result: " + (HexUtil.bcd2str(pinpad.getKeyCheckValue(KeyType.KEY_TYPE_PEK.getType(), 1))).equals((HexUtil.bcd2str(bytesTypeValue.getData())).substring(0, 16)));
                    } else {
                        showMessage("gen kbpk error");
                    }
                    dropProgressbar();
                }catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    /**
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 下午10:03:25
     */
    public void injectKeysFromCard(View v) {
        if (!openCard()) {
            showMessage("openCard Failed");
            return;
        }
        if (!cardReset()) {
            showMessage("openCard Failed");
            return;
        }
        showMessage("cardReset success");
        if (!selectMf()) {
            showMessage("selectMf(EF01) Failed");
            return;
        }
        showMessage("selectMf(EF01) success");
        String tekKey1 = readRecord(1);
        if (tekKey1 == null) {
            showMessage("readRecord1 Failed");
            return;
        }
        Log.d("caixh", "tekKey1=" + tekKey1);
        String tekKey2 = readRecord(2);
        if (tekKey2 == null) {
            showMessage("readRecord2 Failed");
            return;
        }
        Log.d("caixh", "tekKey2=" + tekKey2);
        if (!saveEncryptedTek(tekKey1 + tekKey2)) {
            showMessage("saveEncryptedTek Failed");
            return;
        }
        String data = readRecord(3);
        Log.d("caixh", "data=" + data);
        if (data == null || data.length() < 2) {
            showMessage("readRecord Failed");
            return;
        }
        int length = Integer.parseInt(data.substring(0, 2), 16);
        if (data == null || data.length() < length * 2 + 2) {
            showMessage("readRecord Failed");
            return;
        }
        String masterkey = data.substring(2, length * 2 + 2);
        if (!saveEncryptedMasterKey(masterkey)) {
            showMessage("saveEncryptedMasterKey Failed");
            return;
        } else {
            showMessage("saveEncryptedMasterKey succuss");

        }

    }

//    public void masterSm4Click(View v) {
//        try {
//            String key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
//            showMessage("injectMASTERKEYSM " + pinpad.loadEncryptMainkeyEx(mMainKey, mMainKey,HexUtil.hexStringToByte(key), (byte)1,null));
//            byte[] checkvalue = pinpad.checkkey(mMainKey,PinpadConstant.KeyType.KEYTYPE_TMK,true);
//            Log.d(this.getLocalClassName(), BytesUtil.bytes2HexString(checkvalue));
//            showMessage("injectMASTERKEYSM kcv =" + pinpad.loadEncryptMainkeyEx(mMainKey,mMainKey, HexUtil.hexStringToByte(key),(byte)1, checkvalue));
//        } catch (RemoteException e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void tdkSm4Click(View v) {
//        String key = null;
//        try {
//            key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
//            showMessage("injectWORKSM =" + pinpad.loadWorkKeyEx(PinpadConstant.WKeyType.WKEY_TYPE_TDK, mMainKey, mWorkKey, HexUtil.hexStringToByte(key), (byte) 1, null));
//            showMessage("injectWORKSM kcv =" + pinpad.loadWorkKeyEx(PinpadConstant.WKeyType.WKEY_TYPE_TDK, mMainKey, mWorkKey, HexUtil.hexStringToByte(key), (byte) 1, pinpad.checkkey(PinpadConstant.WKeyType.WKEY_TYPE_TDK, mWorkKey, true)));
//        } catch (RemoteException e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void encryptSm4Click(View v) {
//        String key = null;
//        try {
//            key = HexUtil.bcd2str(pinpad.getRandom()) + HexUtil.bcd2str(pinpad.getRandom());
//            showMessage(getResources().getString(R.string.pin_encrypted_data) + key);
//            byte[] entryData = new byte[key.length() / 2];
//            int flag = pinpad.encryptByTdkEx(mWorkKey, (byte) 3, null, HexUtil.hexStringToByte(key), (byte) 1, entryData);
//            if (flag == 0) {
//                showMessage(getResources().getString(R.string.pin_data_encryption_success) + HexUtil.bcd2str(entryData));
//            } else {
//                showMessage(getResources().getString(R.string.pin_data_encryption_fail) + flag);
//            }
//        } catch (RemoteException e) {
//            e.printStackTrace();
//        }
//    }


/*
    public void injectIPEK(View v) {
        try {
          boolean result = pinpad.loadDuKPTkey(1,0,
                  HexUtil.hexStringToByte("21630303030353630303130383030353"),
                  HexUtil.hexStringToByte("21630303030353630303"));
            showMessage("injectIPEK result  "+result);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }*/


    private boolean saveEncryptedMasterKey(String masterkey) {
        try {
            showMessage(getResources().getString(R.string.pin_master_key_cipher_text) + masterkey);
            return pinpad.loadEncryptMainkey(1, mMainKey, HexUtil.hexStringToByte(masterkey), null);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return false;
    }

    private boolean saveEncryptedTek(String tekKey) {
        if (tekKey == null || tekKey.length() < 512) {
            return false;
        }
        byte[] key = HexUtil.hexStringToByte(tekKey.substring(0, 512));
        try {
            mResultCode = -1;
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            shellMonitor.sendIns(3, (byte) 0xA1, (byte) 0x24, (byte) key.length, key, new InstructionSendDataCallback.Stub() {
                @Override
                public void onReceiveData(byte resultCode, byte[] tlvArray) {
                    Log.d("caixh", "onReceiveData resultCode: " + resultCode + "; receive data: " + StringUtil.hexString(tlvArray));
                    mResultCode = resultCode;
                    mResultData = tlvArray;
                    countDownLatch.countDown();
                }
            });
            countDownLatch.await();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mResultCode == 0x00;
    }

    public boolean openCard() {
        try {
            return iccard.open();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return false;
    }

    public boolean cardReset() {
        try {
            byte[] data = iccard.reset(0x00);
            if (null != data && data.length != 0) {
                return true;
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return false;
    }

    public boolean selectMf() {
        try {
            byte[] apdu = HexUtil.hexStringToByte("00A4000002EF01");
            showMessage("apdu:" + HexUtil.bcd2str(apdu));
            byte[] data = iccard.apduComm(apdu);
            if (null != data && data.length == 2 && data[0] == (byte) 0x90 && data[1] == 0x00) {
                return true;
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return false;
    }

    public String readRecord(int index) {
        try {
            byte[] apdu = HexUtil.hexStringToByte("00B20" + index + "0400");
            byte[] data = iccard.apduComm(apdu);
            if (null != data) {
                showMessage("readRecord(" + index + "):" + HexUtil.bcd2str(data));
                int length = data.length;
                if (length >= 2 && data[length - 2] == (byte) 0x90 && data[length - 1] == 0x00) {
                    return HexUtil.bcd2str(data).substring(0, length * 2 - 4);
                } else {
                    return null;
                }
            } else {
                showMessage(getResources().getString(R.string.ic_card_apdu_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return null;
    }

    /**
     * @param len
     * @return
     * @createtor：Administrator
     * @date:2015-8-4 下午9:13:40
     */
    public String getStar(int len) {
        String str = "";
        while (len > 0) {
            str += "*";
            len--;
        }
        return str;
    }

    public String getProp(String key) {
        String ret;
        try {
            ClassLoader cl = getClassLoader();
            @SuppressWarnings("rawtypes")
            Class systemProperties = cl.loadClass("android.os.SystemProperties");
            //参数类型
            @SuppressWarnings("rawtypes")
            Class[] paramTypes = new Class[1];
            paramTypes[0] = String.class;
            Method get = systemProperties.getMethod("get", paramTypes);
            //参数
            Object[] params = new Object[1];
            params[0] = key;
            ret = (String) get.invoke(systemProperties, params);
        } catch (IllegalArgumentException iAE) {
            ret = "";
        } catch (Exception e) {
            ret = "";
        }
        return ret;
    }
}
