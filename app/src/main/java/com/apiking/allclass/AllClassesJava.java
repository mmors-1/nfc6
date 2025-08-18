package com.apiking.allclass;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.util.Base64;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

//import com.apiking.allclass.zkusbManager.DBManager;
//import com.apiking.allclass.zkusbManager.ZKUSBManager;
//import com.apiking.allclass.zkusbManager.ZKUSBManagerListener;
import com.zkteco.android.biometric.FingerprintExceptionListener;
import com.zkteco.android.biometric.core.device.ParameterHelper;
import com.zkteco.android.biometric.core.device.TransportType;
import com.zkteco.android.biometric.core.utils.LogHelper;
import com.zkteco.android.biometric.core.utils.ToolUtils;
import com.zkteco.android.biometric.module.fingerprintreader.FingerprintCaptureListener;
import com.zkteco.android.biometric.module.fingerprintreader.FingerprintSensor;
import com.zkteco.android.biometric.module.fingerprintreader.FingprintFactory;
import com.zkteco.android.biometric.module.fingerprintreader.ZKFingerService;
import com.zkteco.android.biometric.module.fingerprintreader.exception.FingerprintException;

import org.json.JSONObject;
import org.json.JSONException;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import android.os.Handler;
import android.os.Looper;


public class AllClassesJava {
    private static final int ZKTECO_VID =   0x1b55;
    private static final int LIVE20R_PID =   0x0120;
    private static final int LIVE10R_PID =   0x0124;
    private static final String TAG = "MainActivity";
    private final int REQUEST_PERMISSION_CODE = 9;
    //private ZKUSBManager zkusbManager = null;
    private FingerprintSensor fingerprintSensor = null;
    private int usb_vid = ZKTECO_VID;
    private int usb_pid = 0;
    private boolean bStarted = false;
    private int deviceIndex = 0;
    private boolean isReseted = false;
    private String strUid = null;
    private final static int ENROLL_COUNT   =   3;
    private int enroll_index = 0;
    private byte[][] regtemparray = new byte[3][2048];  //register template buffer array
    private boolean bRegister = false;
    //private DBManager dbManager;
    private String dbFileName;
    //private ZKUSBManagerListener zkusbManagerListener;
    private Context context;
    private Handler mainHandler;

    public AllClassesJava(Context context) {
        this.context = context;
        this.mainHandler = new Handler(Looper.getMainLooper());
        //dbManager = new DBManager();
        dbFileName = context.getFilesDir().getAbsolutePath() + "/zkfinger10.db";
        /*
        zkusbManagerListener = new ZKUSBManagerListener() {
            @Override
            public void onCheckPermission(int result) {
                afterGetUsbPermission();
            }

            @Override
            public void onUSBArrived(UsbDevice device) {
                if (bStarted) {
                    closeDevice();
                    tryGetUSBPermission();
                }
            }

            @Override
            public void onUSBRemoved(UsbDevice device) {
                Log.i("","usb removed!");
            }
        };
        zkusbManager = new ZKUSBManager(context, zkusbManagerListener);
        */
    }

    // Getter para acceder al contexto (opcional)
    public Context getContext() {
        return context;
    }

    // Setter para modificar el contexto (opcional)
    public void setContext(Context context) {
        this.context = context;
    }


    public void processMessage(String action, JSONObject payload) {
        switch (action) {
            case "registrar":
                try {
                    String idRegister = payload.getString("idRegister");
//                    byte[] idRegisterBytes = idRegister.getBytes(StandardCharsets.UTF_8); // Convertir a byte[]
                    //registerDedo(idRegister); // Llamar al método con el byte[]
//                    registerDedo(idRegister);
                } catch (Exception e)  {
                    e.printStackTrace();
                }
                break;

            case "identificar":
                try {
                    //identificarDedo();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case "limpiar":
                try {
                    //cleanFinger();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;

            default:
                // Manejo de acciones desconocidas, si es necesario
                break;
        }
    }

    private void ftouch(String texto){
        try {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    showToast(context,texto);
                }
            });
        }catch (Exception e){
            Log.e(TAG,"ERROR:" + e);
        }
    }

    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /*
    // sleeping function waiting for zkusbManager

    private void afterGetUsbPermission()
    {
        openDevice();
    }

    private void openDevice()
    {
        createFingerprintSensor();
        bRegister = false;
        enroll_index = 0;
        isReseted = false;
        try {
            //fingerprintSensor.setCaptureMode(1);
            fingerprintSensor.open(deviceIndex);
            //load all templates form db
            if (dbManager.opendb(dbFileName) && dbManager.getCount() > 0)
            {
                HashMap<String, String> vUserList;
                vUserList = dbManager.queryUserList();
                int ret = 0;
                if (vUserList.size() > 0)
                {
                    for (Map.Entry<String, String> entry : vUserList.entrySet()) {
                        String strID = entry.getKey();
                        String strFeature = entry.getValue();
                        byte[] blobFeature = Base64.decode(strFeature, Base64.NO_WRAP);
                        ret = ZKFingerService.save(blobFeature, strID);
                        if (0 != ret)
                        {
                            LogHelper.e("add [" + strID + "] template failed, ret=" + ret);
                        }
                    }
                }
            }
            {
                // device parameter
                LogHelper.d("sdk version" + fingerprintSensor.getSDK_Version());
                LogHelper.d("firmware version" + fingerprintSensor.getFirmwareVersion());
                LogHelper.d("serial:" + fingerprintSensor.getStrSerialNumber());
                LogHelper.d("width=" + fingerprintSensor.getImageWidth() + ", height=" + fingerprintSensor.getImageHeight());
            }
            fingerprintSensor.setFingerprintCaptureListener(deviceIndex, fingerprintCaptureListener);
            fingerprintSensor.SetFingerprintExceptionListener(fingerprintExceptionListener);
            fingerprintSensor.startCapture(deviceIndex);
            bStarted = true;
//            textView.setText("connect success!");
            Log.i("TAG", "connect success");
        } catch (FingerprintException e) {
            e.printStackTrace();
            // try to  reboot the sensor
            try {
                fingerprintSensor.openAndReboot(deviceIndex);
            } catch (FingerprintException ex) {
                ex.printStackTrace();
            }
            Log.i("TAG", "connect failed");
//            textView.setText("connect failed!");
        }
    }

    private FingerprintExceptionListener fingerprintExceptionListener = new FingerprintExceptionListener() {
        @Override
        public void onDeviceException() {
            LogHelper.e("usb exception!!!");
            if (!isReseted) {
                try {
                    fingerprintSensor.openAndReboot(deviceIndex);
                } catch (FingerprintException e) {
                    e.printStackTrace();
                }
                isReseted = true;
            }
        }
    };
    private void createFingerprintSensor()
    {
        if (null != fingerprintSensor)
        {
            FingprintFactory.destroy(fingerprintSensor);
            fingerprintSensor = null;
        }
        // Define output log level
        LogHelper.setLevel(Log.VERBOSE);
        LogHelper.setNDKLogLevel(Log.ASSERT);
        // Start fingerprint sensor
        Map deviceParams = new HashMap();
        //set vid
        deviceParams.put(ParameterHelper.PARAM_KEY_VID, usb_vid);
        //set pid
        deviceParams.put(ParameterHelper.PARAM_KEY_PID, usb_pid);
        fingerprintSensor = FingprintFactory.createFingerprintSensor(context, TransportType.USB, deviceParams);
    }

    private FingerprintCaptureListener fingerprintCaptureListener = new FingerprintCaptureListener() {
        @Override
        public void captureOK(byte[] fpImage) {
        }

        @Override
        public void captureError(FingerprintException e) {
            // nothing to do
        }

        @Override
        public void extractOK(byte[] fpTemplate) {
            if (bRegister)
            {
                doRegister(fpTemplate);
            }
            else
            {
                doIdentify(fpTemplate);
            }
        }

        @Override
        public void extractError(int i) {
            // nothing to do
        }
    };

    public void cleanFinger(){
        if (!startDedo()) return;
        if (bStarted) {
            new AlertDialog.Builder(context)
                    .setTitle("¿Estas Seguro de Limpiar tus registros?")
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (dbManager.clear()) {
                                ZKFingerService.clear();
                                ftouch("Limpieza Completada！");
                            } else {
                                ftouch("Open db fail！");
                            }
                        }
                    })
                    .setNegativeButton("no", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    })
                    .show();
        }
    }

    public void identificarDedo(){
        if (!startDedo()) return;
        if (bStarted) {
            bRegister = false;
            enroll_index = 0;
        } else {
            Log.i(TAG,"Please start capture first");
        }
    }

    void doRegister(byte[] template)
    {
        byte[] bufids = new byte[256];
        int ret = ZKFingerService.identify(template, bufids, 70, 1);
        if (ret > 0)
        {
            String strRes[] = new String(bufids).split("\t");
            Log.i(TAG,"the finger already enroll by " + strRes[0] + ",cancel enroll");
            bRegister = false;
            enroll_index = 0;
            return;
        }
        if (enroll_index > 0 && (ret = ZKFingerService.verify(regtemparray[enroll_index-1], template)) <= 0)
        {
            Log.i("","please press the same finger 3 times for the enrollment, cancel enroll, socre=" + ret);
            bRegister = false;
            enroll_index = 0;
            return;
        }
        System.arraycopy(template, 0, regtemparray[enroll_index], 0, 2048);
        enroll_index++;
        if (enroll_index == ENROLL_COUNT) {
            bRegister = false;
            enroll_index = 0;
            byte[] regTemp = new byte[2048];
            if (0 < (ret = ZKFingerService.merge(regtemparray[0], regtemparray[1], regtemparray[2], regTemp))) {
                int retVal = 0;
                retVal = ZKFingerService.save(regTemp, strUid);
                if (0 == retVal)
                {
                    String strFeature = Base64.encodeToString(regTemp, 0, ret, Base64.NO_WRAP);
                    //TODO : AQUI SE CAPTURA LA INFORMACION DE LA HUELLA Y LO INSERTA A UNA BD O PUEDE IR AL SERVICIO
                    dbManager.insertUser(strUid, strFeature);
                    Log.i(TAG,"enroll succ");
                }
                else
                {
                    Log.i(TAG,"enroll fail, add template fail, ret=" + retVal);
                }
            } else {
                Log.i(TAG,"enroll fail");
            }
            bRegister = false;
        } else {
            Log.i(TAG,"You need to press the " + (3 - enroll_index) + " times fingerprint");
           ftouch("You need to press the " + (3 - enroll_index) + " times fingerprint");
        }
    }


    void doIdentify(byte[] template)
    {
        byte[] bufids = new byte[256];
        int ret = ZKFingerService.identify(template, bufids, 70, 1);
        if (ret > 0) {
            String strRes[] = new String(bufids).split("\t");
            Log.i(TAG,"identify succ, userid:" + strRes[0].trim() + ", score:" + strRes[1].trim());
            ftouch(strRes[0].trim());
//            Toast.makeText(getApplicationContext(), "EUREKA !! " + strRes[0].trim(), Toast.LENGTH_SHORT).show();

        } else {
            Log.i(TAG,"identify fail, ret=" + ret);
            ftouch("No se logro identificar el Dedo :C");
        }
    }

    private void registerDedo(String idRegister){
        if (!startDedo()) return;

        if (bStarted) {
            strUid = idRegister;
            Log.i(TAG, "registerDedo: DAS");
            if (null == strUid || strUid.isEmpty()) {
                Log.i(TAG, "registerDedo: NO EXISTE");
//                textView.setText("Please input your user id");
                bRegister = false;
                return;
            }
            if (dbManager.isUserExited(strUid)) {
                bRegister = false;
                Log.i(TAG, "registerDedo: EXISTE");
//                textView.setText("The user[" + idRegister + "] had registered!");
                return;
            }
            bRegister = true;
            enroll_index = 0;
            Log.i(TAG, "Please press your finger 3 times.");
//            textView.setText("Please press your finger 3 times.");
        } else {
            Log.i(TAG, "Please start capture first");
//            textView.setText("Please start capture first");
        }

    }


    private boolean startDedo() {
        try {
            closeDevice();
            zkusbManager.registerUSBPermissionReceiver();
            zkusbManager = new ZKUSBManager(context, zkusbManagerListener);
            if (!enumSensor()) {
               ftouch("Dispositivo no encontrado");
                return false; // Retorna false si el dispositivo no fue encontrado
            }
            tryGetUSBPermission();
            return true; // Retorna true si el dispositivo fue encontrado y el permiso se obtiene
        }catch (Exception e){
            Log.e(TAG,"Error start: " + e);
            return false;
        }

    }

    private void tryGetUSBPermission() {
        zkusbManager.initUSBPermission(usb_vid, usb_pid);
    }
    private boolean enumSensor()
    {
        UsbManager usbManager = (UsbManager)context.getSystemService(Context.USB_SERVICE);
        for (UsbDevice device : usbManager.getDeviceList().values()) {
            int device_vid = device.getVendorId();
            int device_pid = device.getProductId();
            if (device_vid == ZKTECO_VID && (device_pid == LIVE20R_PID || device_pid == LIVE10R_PID))
            {
                usb_pid = device_pid;
                return true;
            }
        }
        return false;
    }

    private void closeDevice()
    {
        if (bStarted)
        {
            try {
                fingerprintSensor.stopCapture(deviceIndex);
                fingerprintSensor.close(deviceIndex);
            } catch (FingerprintException e) {
                e.printStackTrace();
            }
            bStarted = false;
        }
    }
    */
}
