package com.example.test;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.topwise.cloudpos.aidl.fingerprint.AidlFingerprint;
import com.topwise.cloudpos.aidl.fingerprint.FingerprintConstant;
import com.topwise.cloudpos.aidl.fingerprint.FingerprintListener;
import com.topwise.cloudpos.aidl.fingerprint.FingerprintParam;
import com.topwise.cloudpos.aidl.fingerprint.FingerprintResult;
import com.topwise.cloudpos.aidl.fingerprint.FingerprintVerifyResult;
import com.topwise.cloudpos.aidl.led.AidlLed;
import com.topwise.cloudpos.data.LedCode;
import com.topwise.cloudpostest.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by topwise on 18-1-23.
 */

public class FingerprintActivity extends BaseTestActivity {
    private AidlFingerprint aidlFingerprint;
    private boolean isOpen =false;
    private Spinner mSpinner_antiSpoofing_level;
    private TextView mTextView_image_quality;
    private ProgressBar mProgressBar_image_quality;
    private EditText mEditText_image_quality_threshold;
    private ImageView mImageView_fingerprint_result;
    private TextView mTextView_image_quality_result;
    private int mImageQualityThrethold = 50;
    private ImageView mImageView_fingerprint;
    private TextView tipText;
    private Button verifyFingerprintButton;

    private static final int MSG_GET_ONCE_FINGERPRINT= 0;
    private static final int MSG_UPDATE_IMAGE = 1;
    private static final int MSG_UPDATE_IMAGE_1 = 2;
    private static final int MSG_ENROLL_FAIL = 3;
    private static final int MSG_QUALITY_PROGRESS =4;
    FingerprintParam fingerprintParam=null;
    private final Handler handler = new Handler();
    private boolean timeOut = false;
    private boolean isCapturing = false;
    private byte[] fpFeatureData1 = null;
    private byte[] fpFeatureData2 = null;
    private int mCurrentIndex;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.fingerprinttest);
        super.onCreate(savedInstanceState);
        mSpinner_antiSpoofing_level = findViewById(R.id.sp_spoofing_level);
        aidlFingerprint = DeviceServiceManager.getInstance().getFingerprint();
        mTextView_image_quality =findViewById(R.id.tv_image_quality);
        mEditText_image_quality_threshold = findViewById(R.id.et_image_quality_threshold);
        mProgressBar_image_quality =findViewById(R.id.proBar_image_quality);
        mImageView_fingerprint =findViewById(R.id.iv_fingerprint);
        tipText=findViewById(R.id.tipText);
        mImageView_fingerprint_result = findViewById(R.id.iv_fingerprint_result);
        mTextView_image_quality_result = findViewById(R.id.tv_image_quality_result);
        verifyFingerprintButton = findViewById(R.id.verifyFingerprintButton);
        mCurrentIndex = 1;
        if(aidlFingerprint==null){
            Toast.makeText(this, getResString(R.string.device_support),Toast.LENGTH_LONG).show();
            finish();
        }else {
            initView();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(aidlFingerprint == null) {
            aidlFingerprint = DeviceServiceManager.getInstance().getFingerprint();
        }
    }

    public  void initView(){
        mSpinner_antiSpoofing_level.setOnItemSelectedListener(new AdapterView
                .OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String level = parent.getItemAtPosition(position).toString();
                 fingerprintParam =new FingerprintParam();
                 fingerprintParam.setTimeOut(60 * 1000);
                switch (level) {
                    case "OFF": {
                        fingerprintParam.setLfdLevel(FingerprintConstant.LfdLevel.OFF);
                        break;
                    }
                    case "EXTRA_LOW": {
                        fingerprintParam.setLfdLevel(FingerprintConstant.LfdLevel.EXTRA_LOW);
                        break;
                    }
                    case "LOW": {
                        fingerprintParam.setLfdLevel(FingerprintConstant.LfdLevel.LOW);
                        break;
                    }
                    case "MEDIUM": {
                        fingerprintParam.setLfdLevel(FingerprintConstant.LfdLevel.MEDIUM);
                        break;
                    }
                    case "HIGH": {
                        fingerprintParam.setLfdLevel(FingerprintConstant.LfdLevel.HIGH);
                        break;
                    }
                    case "ULTRA_HIGH": {
                        fingerprintParam.setLfdLevel(FingerprintConstant.LfdLevel.ULTRA_HIGH);
                        break;
                    }
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        mEditText_image_quality_threshold.setText(String.valueOf(mImageQualityThrethold));
        mEditText_image_quality_threshold.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length()>0) {
                    mImageQualityThrethold = Integer.parseInt(s.toString());
                    fingerprintParam.setThreshold(mImageQualityThrethold);
                }
            }
        });
        if(!isOpen) {
            try {
                isOpen =aidlFingerprint.open();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }else{
            mHandler.sendMessage(mHandler.obtainMessage(MSG_GET_ONCE_FINGERPRINT));
        }
    }


    public void handleMsg(final String msg, final int color) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                tipText.setText(msg);
                tipText.setTextColor(color);
            }
        });
    }

    public void getFingerprint(View v) {
        try {
            if (!isCapturing) {
                doCapture();
                isCapturing = true;
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void verifyFingerprint(View v) {
        if(fpFeatureData1 == null || fpFeatureData2 == null) {
            Toast.makeText(this,"please get Fingerprint",Toast.LENGTH_LONG).show();
            v.setEnabled(false);
            return;
        }
        try {
            FingerprintVerifyResult fingerprintVerifyResult = aidlFingerprint.verify(0,fpFeatureData1,fpFeatureData2);
            Log.d("Victor", "similarity =="  + fingerprintVerifyResult.similarity);
            if(fingerprintVerifyResult == null) {
                Toast.makeText(this,"Fingerprint verify fail",Toast.LENGTH_LONG).show();
                return;
            }
            if(fingerprintVerifyResult.isMatched) {
                Toast.makeText(this,"Fingerprint verify success",Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,"Fingerprint verify fail",Toast.LENGTH_LONG).show();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void doCapture() throws RemoteException {
        resetUI();
        fingerprintParam.setFingerPosition(mCurrentIndex);
        aidlFingerprint.start(fingerprintParam, new FingerprintListener.Stub() {
            @Override
            public void onSuccess(FingerprintResult fingerprintResult) throws RemoteException {
                if (timeOut) {
                    return;
                }
                handleMsg("get the fingerprint success",Color.BLACK);
                Bitmap fpImage_bitmap;
                if (fingerprintResult.getFpImgData().length == 92160) {
                    fpImage_bitmap = createBitmap(fingerprintResult.getFpImgData());
                } else {
                    fpImage_bitmap = BitmapFactory.decodeByteArray(fingerprintResult.getFpImgData(), 0,
                            fingerprintResult.getFpImgData().length);
                }
                updateQualityProgress(fingerprintResult.getImageQuality());
                updateFingerprintResultImage(fpImage_bitmap,fingerprintResult.getImageQuality(),MSG_UPDATE_IMAGE_1);
                isCapturing = false;
                if(mCurrentIndex == 1) {
                    fpFeatureData1 = fingerprintResult.getFpFeatureData();
                    mCurrentIndex++;
                } else if(mCurrentIndex == 2) {
                    fpFeatureData2 = fingerprintResult.getFpFeatureData();
                    mCurrentIndex = 1;
                }
                if(fpFeatureData1 != null && fpFeatureData2 != null) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            verifyFingerprintButton.setEnabled(true);
                        }
                    });
                }
            }

            @Override
            public void onProcess(FingerprintResult fingerprintResult) throws RemoteException {
                if (timeOut) {
                    return;
                }
                handleMsg("detect the fingerprint",Color.BLACK);
                Bitmap fpImage_bitmap;
                if (fingerprintResult.getFpImgData().length == 92160) {
                    fpImage_bitmap = createBitmap(fingerprintResult.getFpImgData());
                } else {
                    fpImage_bitmap = BitmapFactory.decodeByteArray(fingerprintResult.getFpImgData(), 0,
                            fingerprintResult.getFpImgData().length);
                }
                updateFingerprintImage(fpImage_bitmap);
                updateQualityProgress(fingerprintResult.getImageQuality());
                isCapturing = false;
            }

            @Override
            public void onFail(int i) throws RemoteException {
                if (i == 32) {
                    timeOut = true;
                    handleMsg("Error: Time out", Color.RED);
                    aidlFingerprint.close();
                }
                isCapturing = false;
            }
        });
    }

    public void resetUI(){
        if (timeOut) {
            return;
        }
        mTextView_image_quality_result.setText("");
        mImageView_fingerprint.setImageBitmap(null);
        mImageView_fingerprint_result.setImageBitmap(null);
        mTextView_image_quality.setText("");
        mProgressBar_image_quality.setProgress(0);
        tipText.setText("please press your finger");
        tipText.setTextColor(Color.BLACK);

    }

    private Bitmap createBitmap(byte[] image) {
        if (image == null) {
            return null;
        }
        int length = image.length;
        if (length == 0) {
            return null;
        }
        int[] RGBbits = new int[length];
        for (int i = 0; i < length; i++ ) {
            int v;
            int red=0;
            v = image[i] & 0xff;
            RGBbits[i] = Color.argb(255,v, v, v);

        }
        return Bitmap.createBitmap(RGBbits, 256, 360, Bitmap.Config.ARGB_8888);
    }

    @SuppressLint("HandlerLeak")
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_UPDATE_IMAGE:
                    if (!isOpen) {
                        mImageView_fingerprint.setImageBitmap(null);
                        break;
                    }
                    Bitmap bmp_fpImg = (Bitmap) msg.obj;
                    mImageView_fingerprint.setImageBitmap(bmp_fpImg);
                    bmp_fpImg.recycle();
                    break;
                case MSG_QUALITY_PROGRESS:
                    int progress =(int)msg.obj;
                    mProgressBar_image_quality.setProgress(progress);
                    mTextView_image_quality.setText(progress+"");
                    break;
                case MSG_UPDATE_IMAGE_1:
                    if (!isOpen) {
                        break;
                    }
                    Bitmap bmp_fpImg_1 = (Bitmap) msg.obj;
                    if (bmp_fpImg_1 == null) {
                        mImageView_fingerprint_result.setImageDrawable(getResources().getDrawable(R
                                .drawable.nofinger));
                    }
                    else {
                        mImageView_fingerprint_result.setImageBitmap(bmp_fpImg_1);
                        mImageView_fingerprint.setImageBitmap(bmp_fpImg_1);
                    }
                    int imageQuality_1 = msg.arg1;
                    mTextView_image_quality_result.setText("" + imageQuality_1);
                    break;
                case MSG_ENROLL_FAIL: {
                    String s = (String) msg.obj;
                    handleMsg(s,Color.RED);
                    break;
                }
            }
        }
    };

    private void updateFingerprintImage(Bitmap fpImage) {
        mHandler.sendMessage(mHandler.obtainMessage(MSG_UPDATE_IMAGE, fpImage));
    }

    private void updateQualityProgress(int progress) {
        mHandler.sendMessage(mHandler.obtainMessage(MSG_QUALITY_PROGRESS, progress));
    }

    private void updateFingerprintResultImage(Bitmap fpImage, int imageQuality,int msgType) {
        mHandler.sendMessage(mHandler.obtainMessage(msgType, imageQuality, 0, fpImage));
    }
    @Override
    protected void onDestroy() {
        close();
        super.onDestroy();
    }

    //close the fingerprint
    public void close() {
        if (aidlFingerprint!=null) {
            try {
                isOpen = false;
                Thread.sleep(50);
                aidlFingerprint.close();
                handleMsg(getString(R.string.close_success), Color.BLACK);
            } catch (RemoteException | InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
