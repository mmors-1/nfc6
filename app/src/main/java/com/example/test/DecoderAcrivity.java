package com.example.test;

import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.decoder.AidlDecoderManager;
import com.topwise.cloudpostest.R;

/**
 * Created by topwise on 18-1-23.
 */

public class DecoderAcrivity extends BaseTestActivity {
    private AidlDecoderManager iDecoder;
    private static final String QR_DECODE_DRAWABLE_NAME = "tp_decode_check";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.decodertest);
        super.onCreate(savedInstanceState);
        iDecoder = DeviceServiceManager.getInstance().getDecoder();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(iDecoder == null) {
            iDecoder = DeviceServiceManager.getInstance().getDecoder();
        }
    }

    public void init(View v) {
        try {
            if(iDecoder.init() == 0) {
                showMessage( getString(R.string.decoder_init_success));
            } else {
                showMessage( getString(R.string.decoder_init_fail));
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void decoder(View v) {
        try {
            Bitmap bitmap =  getRes(QR_DECODE_DRAWABLE_NAME);
            String text = iDecoder.decode(decodeBarcodeYUV(bitmap),bitmap.getWidth(),bitmap.getHeight());
            if(text == null) {
                showMessage(getString(R.string.decoder_data_null));
            } else if(text.length() == 0){
                showMessage(getString(R.string.decoder_data_null));
            } else {
                showMessage(getString(R.string.decoder_data_is) + text + " ");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void exit(View v) {
        try {
            iDecoder.exit();
            showMessage(getString(R.string.decoder_stop_success));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取图片资源
     * @param name
     * @return
     */
    public Bitmap getRes(String name) {
        ApplicationInfo appInfo = getApplicationInfo();
        int resID = getResources().getIdentifier(name, "drawable", appInfo.packageName);
        return BitmapFactory.decodeResource(getResources(), resID);
    }

    private byte[] decodeBarcodeYUV(Bitmap barcode) {
        if (null == barcode) {
            return null;
        }
        int width = barcode.getWidth();
        int height = barcode.getHeight();
        int width1 = barcode.getWidth();
        int height1 = barcode.getHeight();
        //以argb方式存放图片的像素
        int[] argb = new int[width * height];
        barcode.getPixels(argb, 0, width, 0, 0, width, height);
        //将argb转换为yuv
        int yuvLen = 0;
        if (width % 2 != 0) {
            width1++;
        }
        if (height % 2 != 0) {
            height1++;
        }
        yuvLen = width1 * height1 / 2;
        byte[] yuv = new byte[width * height + yuvLen];
        encodeYUV420SP(yuv, argb, width, height);
        //解析YUV编码方式的二维码
        //Result result = decodeBarcodeYUV(yuv, width, height);
        barcode.recycle();
        barcode = null;
        return yuv;
    }

    /**
     * RGB转YUV的公式是:
     * Y=0.299R+0.587G+0.114B;
     * U=-0.147R-0.289G+0.436B;
     * V=0.615R-0.515G-0.1B;
     *
     * @param yuv
     * @param argb
     * @param width
     * @param height
     */
    private static void encodeYUV420SP(byte[] yuv, int[] argb, int width, int height) {
        // 帧图片的像素大小
        final int frameSize = width * height;
        // ---YUV数据---
        int Y, U, V;
        // Y的index从0开始
        int yIndex = 0;
        // UV的index从frameSize开始
        int uvIndex = frameSize;
        // ---颜色数据---
        int R, G, B;
        int rgbIndex = 0;
        // ---循环所有像素点，RGB转YUV---
        for (int j = 0; j < height; j++) {
            for (int i = 0; i < width; i++) {
                R = (argb[rgbIndex] & 0xff0000) >> 16;
                G = (argb[rgbIndex] & 0xff00) >> 8;
                B = (argb[rgbIndex] & 0xff);
                //
                rgbIndex++;
                // well known RGB to YUV algorithm
                Y = ((66 * R + 129 * G + 25 * B + 128) >> 8) + 16;
                U = ((-38 * R - 74 * G + 112 * B + 128) >> 8) + 128;
                V = ((112 * R - 94 * G - 18 * B + 128) >> 8) + 128;
                Y = Math.max(0, Math.min(Y, 255));
                U = Math.max(0, Math.min(U, 255));
                V = Math.max(0, Math.min(V, 255));
                // NV21 has a plane of Y and interleaved planes of VU each sampled by a factor of 2
                // meaning for every 4 Y pixels there are 1 V and 1 U. Note the sampling is every other
                // pixel AND every other scan line.
                // ---Y---
                yuv[yIndex++] = (byte) Y;
                // ---UV---
                if ((j % 2 == 0) && (i % 2 == 0)) {
                    //
                    yuv[uvIndex++] = (byte) V;
                    //
                    yuv[uvIndex++] = (byte) U;
                }
            }
        }
    }

    @Override
    public void onDestroy(){
        super.onDestroy();
    }
}
