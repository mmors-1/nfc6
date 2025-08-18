package com.example.test;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.hardware.Camera;
import android.os.Build;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import com.topwise.cloudpos.aidl.camera.AidlCameraScanCode;
import com.topwise.cloudpos.aidl.camera.AidlCameraScanCodeListener;
import com.topwise.cloudpos.data.AidlScanParam;
import com.topwise.cloudpostest.R;


/**
 * Created by topwise on 17-11-6.
 */

public class QrCodeScannerActivity extends BaseTestActivity {
    private AidlCameraScanCode iScanner = null;
    private static final String TAG = "TPW-QrCodeScanner";
    private boolean HAS_CAMERA_FACING_FRONT = false;
    private boolean isZ1018 = false;
    private LinearLayout previewLayout;
    private SurfaceHolder mSurfaceHolder;
    private SurfaceView mSurfaceView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.qr_code_scanner);
        super.onCreate(savedInstanceState);
        iScanner = DeviceServiceManager.getInstance().getCameraManager();
        isZ1018 = Build.DISPLAY.contains("Z1018");
        int numberOfCameras = Camera.getNumberOfCameras();
        for (int i = 0; i < numberOfCameras; i++) {
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(i, info);
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                HAS_CAMERA_FACING_FRONT = true;
                findViewById(R.id.frontScan).setVisibility(View.VISIBLE);
                break;
            }
        }
        if(!isZ1018) {
            findViewById(R.id.start_decode).setVisibility(View.GONE);
        } else {
            findViewById(R.id.start_decode).setVisibility(View.VISIBLE);
            findViewById(R.id.frontScan).setVisibility(View.GONE);
            ((Button)findViewById(R.id.backScan)).setText(getResString(R.string.scan_front_scan));
        }
        if(Build.DISPLAY.contains("Z6520")) {
            findViewById(R.id.TopScan).setVisibility(View.VISIBLE);
            findViewById(R.id.frontScan).setVisibility(View.VISIBLE);
            HAS_CAMERA_FACING_FRONT = true;
            previewLayout = findViewById(R.id.preview_layout);
            mSurfaceView = (SurfaceView) findViewById(R.id.preview_view);
            mSurfaceView.setKeepScreenOn(true);
            mSurfaceHolder = mSurfaceView.getHolder();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(iScanner == null) {
            iScanner = DeviceServiceManager.getInstance().getCameraManager();
        }
    }

    @Override
    public void updateView(String msg1, String msg2, int color) {
        Log.d(TAG,"updateView: " + isZ1018);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(500);
                }catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        super.updateView(msg1, msg2, color);
    }

    public void frontScan(View v) {
        Log.d(TAG,"frontScan");
        if(HAS_CAMERA_FACING_FRONT) {
            showMessage(getString(R.string.scan_start_front));
            Bundle bundle = new Bundle();
            bundle.putSerializable(AidlScanParam.SCAN_CODE,new AidlScanParam(Camera.CameraInfo.CAMERA_FACING_FRONT,60));
            try {
                iScanner.scanCode(bundle, new AidlCameraScanCodeListener.Stub() {
                    @Override
                    public void onResult(String s) throws RemoteException {
                        showMessage(getString(R.string.scan_result) + s);
                    }

                    @Override
                    public void onCancel() throws RemoteException {
                        showMessage(getString(R.string.scan_cancel));
                    }

                    @Override
                    public void onError(int i) throws RemoteException {
                        if (i == 109006) {
                            showMessage(getResString(R.string.model_not_support));
                        } else {
                            showMessage(getString(R.string.scan_error_code) + i);
                        }
                    }

                    @Override
                    public void onTimeout() throws RemoteException {
                        showMessage(getString(R.string.scan_time_out));
                    }

                    @Override
                    public void onPreview(byte[] bytes, int i, int i1) throws RemoteException {

                    }
                });
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            showMessage(getString(R.string.scan_no_front_camera));
        }
        if(previewLayout != null) {
            previewLayout.setVisibility(View.GONE);
        }
        scrollView.setVisibility(View.VISIBLE);
    }

    public void backScan(View v) {
        Log.d(TAG,"backScan");
        if (!isZ1018) {
            showMessage(getString(R.string.scan_start_back));
        } else {
            showMessage(getString(R.string.scan_start_front));
        }
        Bundle bundle = new Bundle();
        AidlScanParam param = new AidlScanParam(Camera.CameraInfo.CAMERA_FACING_BACK,60, getString(R.string.qr_rear_scan_title),getString(R.string.qr_rear_scan_message),"123.45");
        bundle.putSerializable(AidlScanParam.SCAN_CODE, param);
        bundle.putBoolean("flash_light",true);
        bundle.putBoolean("flash_light_state",true);
        try {
            iScanner.scanCode(bundle, new AidlCameraScanCodeListener.Stub() {
                @Override
                public void onResult(String s) throws RemoteException {
                    showMessage(getString(R.string.scan_result) + s);
                }

                @Override
                public void onCancel() throws RemoteException {
                    showMessage(getString(R.string.scan_cancel));
                }

                @Override
                public void onError(int i) throws RemoteException {
                    showMessage(getString(R.string.scan_error_code) + i);
                }

                @Override
                public void onTimeout() throws RemoteException {
                    showMessage(getString(R.string.scan_time_out));
                }

                @Override
                public void onPreview(byte[] bytes, int i, int i1) throws RemoteException {

                }
            });
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if(previewLayout != null) {
            previewLayout.setVisibility(View.GONE);
        }
        scrollView.setVisibility(View.VISIBLE);
    }

    public void topScan(View view) {
        Log.d(TAG,"topScan");
        Bundle bundle = new Bundle();
        AidlScanParam param = new AidlScanParam(2,60);
        bundle.putSerializable(AidlScanParam.SCAN_CODE, param);
        bundle.putBoolean("preview_enable",true);
        try {
            iScanner.scanCode(bundle, new AidlCameraScanCodeListener.Stub() {
                @Override
                public void onResult(String s) throws RemoteException {
                    showMessage(getString(R.string.scan_result) + s);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if(previewLayout != null) {
                                previewLayout.setVisibility(View.GONE);
                            }
                            scrollView.setVisibility(View.VISIBLE);
                        }
                    });

                }

                @Override
                public void onCancel() throws RemoteException {
                    showMessage(getString(R.string.scan_cancel));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if(previewLayout != null) {
                                previewLayout.setVisibility(View.GONE);
                            }
                            scrollView.setVisibility(View.VISIBLE);
                        }
                    });
                }

                @Override
                public void onError(int i) throws RemoteException {
                    showMessage(getString(R.string.scan_error_code) + i);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if(previewLayout != null) {
                                previewLayout.setVisibility(View.GONE);
                            }
                            scrollView.setVisibility(View.VISIBLE);
                        }
                    });
                }

                @Override
                public void onTimeout() throws RemoteException {
                    showMessage(getString(R.string.scan_time_out));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if(previewLayout != null) {
                                previewLayout.setVisibility(View.GONE);
                            }
                            scrollView.setVisibility(View.VISIBLE);
                        }
                    });
                }

                @Override
                public void onPreview(final byte[] data,final int width,final int height) throws RemoteException {
                    Log.v(TAG,"onPreview " + StringUtil.hexString(data));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateSurface(data,width,height);
                        }
                    });
                }
            });
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if(previewLayout != null) {
            previewLayout.setVisibility(View.VISIBLE);
        }
        scrollView.setVisibility(View.GONE);
    }

    public void stopScan(View v) {
        Log.d(TAG,"stopScan");
        try {
            iScanner.stopScan();
            showMessage(getString(R.string.scan_stop_success));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if(previewLayout != null) {
            previewLayout.setVisibility(View.GONE);
        }
        scrollView.setVisibility(View.VISIBLE);
    }

    public void startDecode(View view) {
        Intent intent = new Intent();
        intent.setClass(this, DecodeTestActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        if(previewLayout != null) {
            previewLayout.setVisibility(View.GONE);
        }
        scrollView.setVisibility(View.VISIBLE);
    }

    public void updateSurface(byte[] data,int w,int h) {
        Paint p = new Paint();
        int[] argb = BitmapUtils.transformRAW8ToRGB(data, w, h, 0);
        Bitmap bmp = BitmapUtils.transformRGBToBMP(argb, w, h);
        bmp = BitmapUtils.rotateBitmap(bmp,180f);
        bmp = bmp.copy(Bitmap.Config.ARGB_8888, true);
        Rect rect = new Rect(0, 0, w, h);
        Canvas c = mSurfaceHolder.lockCanvas(new Rect(0, 0, w, h));
        if (c != null) {
            c.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
            c.drawBitmap(bmp, rect, rect, p);
            mSurfaceHolder.unlockCanvasAndPost(c);
        }
        bmp.recycle();

    }
}
