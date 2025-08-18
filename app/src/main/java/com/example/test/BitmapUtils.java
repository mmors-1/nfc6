package com.example.test;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;

import java.io.InputStream;

public class BitmapUtils {
    public static int[] transformRAW8ToRGB(byte[] bayer, int width, int height,int brightness) {
        int[] argbData = new int[width * height];
        int bayer_offset = 0;
        int udst_offset = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int gray = Math.min(bayer[bayer_offset + x]&0xff,0xff);
                argbData[udst_offset++] = gray | (gray << 8) | (gray << 16);
            }
            bayer_offset += width;
        }
        return argbData;
    }

    public static Bitmap transformRGBToBMP(int[] agrb, int width, int height) {
        int r, g, b, a;
        int dataLength = width * height;

        int[] newPx = new int[dataLength];
        for (int j = 0; j < dataLength; j++) {
            r = (agrb[j] >> 16)&0xff;
            g = (agrb[j] >> 8)&0xff;
            b = agrb[j]&0xff;
            a = 255;
            newPx[j] = Color.argb(a, r, g, b);
        }
        Bitmap bmp = Bitmap.createBitmap(newPx,width,height, Bitmap.Config.ARGB_8888);
        return bmp;
    }

    public static Bitmap rotateBitmap(Bitmap bmp , float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        Bitmap rotatedBmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), matrix, true);
        return rotatedBmp;
    }

    public static Bitmap getBmpFromAssets(Context context, String filename) {
        Bitmap mBitmap = null;
        AssetManager mAssetManager = context.getResources().getAssets();
        try {
            InputStream mInputStream = mAssetManager.open(filename);
            mBitmap = BitmapFactory.decodeStream(mInputStream);
            mInputStream.close();
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            mBitmap = null;
        }
        return mBitmap;

    }
}
