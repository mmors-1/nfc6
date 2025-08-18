package com.example.test;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.topwise.cloudpos.aidl.printer.ImageUnit;
import com.topwise.cloudpos.aidl.printer.PrintTemplate;
import com.topwise.cloudpos.aidl.printer.TextUnit;
import com.topwise.cloudpos.aidl.smallscreen.AidlSmallScreen;
import com.topwise.cloudpos.aidl.smallscreen.BitmapAlign;
import com.topwise.cloudpos.aidl.smallscreen.SmallScreenDisplayMode;
import com.topwise.cloudpos.aidl.smallscreen.SmallScreenTextSize;
import com.topwise.cloudpos.aidl.smallscreen.SmallScreenUtil;
import com.topwise.cloudpostest.R;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by topwise on 18-1-23.
 */

public class SmallScreenActivity extends BaseTestActivity {
    private static final String TAG = "SmallScreenActivity";
    private AidlSmallScreen iSmallScreen;
    private int[] mSmallScreenSize;
    private ArrayList<Bitmap> mBannerBitmapList = new ArrayList<>();
    private static final byte SMALL_SCREEN_REFRESH_SECOND_TIME = 0x01;
    private static final byte SMALL_SCREEN_REFRESH_CLOCK = 0x02;
    private boolean isClock = false;

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case SMALL_SCREEN_REFRESH_SECOND_TIME:
                    try {
                        int index = msg.arg1;
                        Log.v(TAG, "index : " + index);
                        if (index == mBannerBitmapList.size()) {
                            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
                            try {
                                iSmallScreen.displayText(getString(R.string.small_display_text), SmallScreenTextSize.TEXT_SIZE_NORMAL, SmallScreenDisplayMode.TEXT_DISPLAY_MODE_UP_CENTER);
                                Message msg1 = new Message();
                                msg1.what = SMALL_SCREEN_REFRESH_SECOND_TIME;
                                msg1.arg1 = 0;
                                mHandler.sendMessageDelayed(msg1, 1000);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                        } else {
                            SmallScreenImage(index);
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    break;
                case SMALL_SCREEN_REFRESH_CLOCK:
                    mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
                    displayClock();
                    if(isClock) {
                        mHandler.sendEmptyMessageDelayed(SMALL_SCREEN_REFRESH_CLOCK, 1000);
                    }
                    break;
                default:
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.small_screen_test);
        super.onCreate(savedInstanceState);
        iSmallScreen = DeviceServiceManager.getInstance().getSmallScreen();
        if (iSmallScreen != null) {
            try {
                mSmallScreenSize = iSmallScreen.getSmallScreenSize();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        init();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (iSmallScreen == null) {
            iSmallScreen = DeviceServiceManager.getInstance().getSmallScreen();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        isClock = false;
        mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
        mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
    }

    public void wakeSmallScreen(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            iSmallScreen.wakeSmallScreen();
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void sleepSmallScreen(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            iSmallScreen.sleepSmallScreen();
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void setSmallScreenBrightness(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (et_one.getText().toString().length() > 0) {
                        try {
                            int brightness = Integer.parseInt(et_one.getText().toString());
                            if (brightness > 0 && brightness <= 100) {
                                int ret = iSmallScreen.setSmallScreenBrightness(brightness);
                                if(ret == 0) {
                                    showMessage(getString(R.string.small_screen_set_brightness_succ));
                                } else {
                                    showMessage(getString(R.string.small_screen_set_brightness_fail));
                                }

                            } else {
                                showMessage(getString(R.string.input_error));
                            }
                        } catch (Exception e) {
                            showMessage(getString(R.string.input_error));
                            e.printStackTrace();
                        }
                    } else {
                        showMessage(getString(R.string.input_error));
                    }
                }
            });
            et_one.setHint(getString(R.string.input_brightness_percentage));
            et_one.setInputType(InputType.TYPE_CLASS_NUMBER);
            et_two.setVisibility(View.GONE);
            et_three.setVisibility(View.GONE);
            mBuilder.show();
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void getSmallScreenBrightness(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            int brightness = iSmallScreen.getSmallScreenBrightness();
            showMessage(getString(R.string.small_screen_brightness) + brightness);
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void getSmallScreenSize(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            int[] size = iSmallScreen.getSmallScreenSize();
            if (size == null || size.length < 2) {
                showMessage(getString(R.string.small_screen_get_screen_size_fail));
            } else {
                showMessage(getString(R.string.small_screen_width) + size[0] + getString(R.string.small_screen_height) + size[1]);
            }
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void stopAppControl(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            iSmallScreen.stopAppControl();
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void displayText(View view) {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyDialog);
            View layout = getLayoutInflater().inflate(R.layout.dialog_input_small_screen_text, null, false);
            final EditText editText = layout.findViewById(R.id.edit_text);
            editText.setHint(R.string.small_screen_display_text_hint);
            final RadioGroup radioGroupTextSize = layout.findViewById(R.id.radioGroup_text_size);
            final RadioGroup radioGroupDisplayMode = layout.findViewById(R.id.radioGroup_display_mode);
            builder.setTitle(getString(R.string.system_notes)).setView(layout).setNegativeButton(getString(R.string.cancel), null)
                    .setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            int checkTextSizeId = radioGroupTextSize.getCheckedRadioButtonId();
                            int checkDisplayModeId = radioGroupDisplayMode.getCheckedRadioButtonId();
                            SmallScreenTextSize textSize = SmallScreenTextSize.TEXT_SIZE_NORMAL;
                            if (checkTextSizeId == R.id.small_rb) {
                                textSize = SmallScreenTextSize.TEXT_SIZE_SMALL;
                            } else if (checkTextSizeId == R.id.large_rb) {
                                textSize = SmallScreenTextSize.TEXT_SIZE_LARGE;
                            } else if (checkTextSizeId == R.id.xlarge_rb) {
                                textSize = SmallScreenTextSize.TEXT_SIZE_XLARGE;
                            }

                            SmallScreenDisplayMode displayMode = SmallScreenDisplayMode.TEXT_DISPLAY_MODE_UP_NORMAL;
                            if (checkDisplayModeId == R.id.display_mode_opposite) {
                                displayMode = SmallScreenDisplayMode.TEXT_DISPLAY_MODE_UP_OPPOSITE;
                            } else if (checkDisplayModeId == R.id.display_mode_center) {
                                displayMode = SmallScreenDisplayMode.TEXT_DISPLAY_MODE_UP_CENTER;
                            }
                            String text = editText.getText().toString();
                            if (text == null || text.length() == 0) {
                                showMessage(getString(R.string.input_error));
                                return;
                            }
                            try {
                                iSmallScreen.displayText(text, textSize, displayMode);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                        }
                    });
            builder.show();
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void displayBitmapData(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            if (mSmallScreenSize == null) {
                try {
                    mSmallScreenSize = iSmallScreen.getSmallScreenSize();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            if (mSmallScreenSize == null && mSmallScreenSize.length < 2) {
                showMessage(getString(R.string.small_screen_size_null));
                return;
            }
            int screenWidth = mSmallScreenSize[0];
            int screenHeight = mSmallScreenSize[1];
            Bitmap bitmap = getBmpFromAssets("bmp/print_bitmap.bmp");
            if (bitmap != null) {
                bitmap = SmallScreenUtil.convertBitmapToStandardFormat(bitmap, screenWidth, screenHeight);
                bitmap = SmallScreenUtil.getRotateBitmap(bitmap);
                iSmallScreen.displayBitmapData(SmallScreenUtil.getBitmapData(bitmap));
            } else {
                showMessage(getString(R.string.small_screen_display_bitmap_null));
            }
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void SmallScreenImage(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            Bitmap bitmap = getBmpFromAssets("small_screen_bitmap.png");
            if (bitmap != null) {
                iSmallScreen.displayBitmap(bitmap, BitmapAlign.BITMAP_ALIGN_CENTER);
            } else {
                showMessage(getString(R.string.small_screen_display_bitmap_null));
            }
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void SmallScreenBanner(View view) throws RemoteException {
        if (iSmallScreen != null) {
            mBannerBitmapList.clear();
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            Bitmap bitmap1 = getBmpFromAssets("bmp/pic_1.bmp");
            if (mSmallScreenSize == null) {
                try {
                    mSmallScreenSize = iSmallScreen.getSmallScreenSize();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            if (mSmallScreenSize == null && mSmallScreenSize.length < 2) {
                showMessage(getString(R.string.small_screen_size_null));
                return;
            }
            int screenWidth = mSmallScreenSize[0];
            int screenHeight = mSmallScreenSize[1];
            Bitmap bitmap2 = CodeUtil.createQRImage("topwise_test1", screenWidth, screenHeight, null);
            Bitmap bitmap3 = CodeUtil.createBarcode("topwise_test2", screenWidth, screenHeight);
            mBannerBitmapList.add(bitmap1);
            mBannerBitmapList.add(bitmap2);
            mBannerBitmapList.add(bitmap3);
            SmallScreenImage(0);
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void displayClock(View view) {
        if (iSmallScreen != null) {
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            isClock = true;
            mHandler.sendEmptyMessage(SMALL_SCREEN_REFRESH_CLOCK);
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void SmallScreenImage(int index) throws RemoteException {
        int size = mBannerBitmapList.size();
        if (iSmallScreen != null && index < size) {
            Bitmap bitmap = mBannerBitmapList.get(index);
            if (bitmap != null) {
                iSmallScreen.displayBitmap(bitmap, BitmapAlign.BITMAP_ALIGN_CENTER);
                index++;
                Message msg = new Message();
                msg.what = SMALL_SCREEN_REFRESH_SECOND_TIME;
                msg.arg1 = index;
                mHandler.sendMessageDelayed(msg, 1000);
            } else {
                showMessage(getString(R.string.small_screen_display_bitmap_null));
            }
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void displayGray(View view) throws RemoteException {
        if (iSmallScreen != null) {
            isClock = false;
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
            mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
            Bitmap bitmap = getBmpFromAssets("small_screen_grey.jpg");
            if (bitmap != null) {
                iSmallScreen.displayBitmap(bitmap, BitmapAlign.BITMAP_ALIGN_CENTER);
            } else {
                showMessage(getString(R.string.small_screen_display_bitmap_null));
            }
        } else {
            showMessage(getString(R.string.device_no_support_small_screen));
        }
    }

    public void disGalleryImage(View view) {
        Intent intent = new Intent(Intent.ACTION_PICK, null);
        intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
        startActivityForResult(intent, 2);
    }


    private EditText et_one;
    private EditText et_two;
    private EditText et_three;

    private AlertDialog.Builder initDialog(DialogInterface.OnClickListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyDialog);

        View view = getLayoutInflater().inflate(
                R.layout.dialog_cpu_card_layout, null, false);

        et_one = view.findViewById(R.id.et_one);
        et_two = view.findViewById(R.id.et_two);
        et_three = view.findViewById(R.id.et_three);

        builder.setTitle(getString(R.string.system_notes)).setView(view).setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.ok), listener);

        return builder;
    }

    private Paint mClockPaint;
    private Paint mScalePaint;
    private Paint mPointPaint;
    private Paint mLinePaint;
    private Paint mSecondPaint;

    private void init() {
        mClockPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mClockPaint.setStyle(Paint.Style.FILL);
        mClockPaint.setColor(Color.parseColor("#ededec"));

        mScalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mScalePaint.setStyle(Paint.Style.STROKE);
        mScalePaint.setStrokeCap(Paint.Cap.ROUND);
        mScalePaint.setColor(Color.BLACK);

        mPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPointPaint.setStyle(Paint.Style.FILL);
        mPointPaint.setColor(Color.BLACK);

        mLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mLinePaint.setStyle(Paint.Style.STROKE);
        mLinePaint.setStrokeCap(Paint.Cap.ROUND);
        mLinePaint.setColor(Color.BLACK);
        mLinePaint.setStrokeWidth(5);

        mSecondPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mSecondPaint.setStyle(Paint.Style.STROKE);
        mSecondPaint.setColor(Color.RED);
        mSecondPaint.setStrokeWidth(5);
    }

    public void displayClock() {
        if (mSmallScreenSize == null) {
            try {
                mSmallScreenSize = iSmallScreen.getSmallScreenSize();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        if (mSmallScreenSize == null && mSmallScreenSize.length < 2) {
            showMessage(getString(R.string.small_screen_size_null));
            return;
        }
        Bitmap bitmap = drawClockToBitmap(mSmallScreenSize[0],mSmallScreenSize[1]);
        if (bitmap != null) {
            try {
                iSmallScreen.displayBitmap(bitmap, BitmapAlign.BITMAP_ALIGN_CENTER);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            showMessage(getString(R.string.small_screen_display_bitmap_null));
        }
    }

    public Bitmap drawClockToBitmap(int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        int centerX = width / 2;
        int centerY = height / 2;
        float clockLength = Math.min(width, height) / 2.4f;

        canvas.drawCircle(centerX, centerY, clockLength, mClockPaint);
        canvas.translate(centerX, centerY);
        canvas.save();
        for (int i = 0; i <= 360; i += 30) {
            canvas.drawLine(0, clockLength * 0.82f * -1, 0, clockLength * 0.9f * -1, mScalePaint);
            canvas.rotate(30);
        }
        canvas.drawCircle(0, 0, 20, mPointPaint);
        canvas.restore();
        Calendar calendar = Calendar.getInstance();
        double hour = calendar.get(Calendar.HOUR_OF_DAY);
        double minute = calendar.get(Calendar.MINUTE);
        double second = calendar.get(Calendar.SECOND);
        drawHour(canvas, clockLength, hour, minute);
        drawMinute(canvas, clockLength, minute, second);
        drawSecond(canvas, clockLength, second);
        return bitmap;
    }

    private void drawHour(Canvas canvas, float clockLength, double hour, double minute) {
        double i = hour % 12d * 30d + minute / 2d;
        float y = (float) (Math.cos(Math.PI * i / 180) * clockLength * -0.5f);
        float x = (float) (Math.sin(Math.PI * i / 180) * clockLength * 0.5f);
        canvas.drawLine(0, 0, x, y, mLinePaint);
    }

    private void drawMinute(Canvas canvas, float clockLength, double minute, double second) {
        double i = minute % 60d * 6d + second / 10d;
        float y = (float) (Math.cos(Math.PI * i / 180) * clockLength * -0.6f);
        float x = (float) (Math.sin(Math.PI * i / 180) * clockLength * 0.6f);
        canvas.drawLine(0, 0, x, y, mLinePaint);
    }

    private void drawSecond(Canvas canvas, float clockLength, double second) {
        double i = second % 60d * 6d;
        float y = (float) (Math.cos(Math.PI * i / 180) * clockLength * -0.7f);
        float x = (float) (Math.sin(Math.PI * i / 180) * clockLength * 0.7f);
        canvas.drawLine(0, 0, x, y, mSecondPaint);
    }
    public void showRet(final Bitmap bitmap) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        ImageView imageView = new ImageView(this);
        builder.setView(imageView);
        builder.setPositiveButton(getResString(R.string.determine), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            if (iSmallScreen != null) {
                                isClock = false;
                                mHandler.removeMessages(SMALL_SCREEN_REFRESH_SECOND_TIME);
                                mHandler.removeMessages(SMALL_SCREEN_REFRESH_CLOCK);
                                if (bitmap != null) {
//                                    Bitmap targetBmp = scaleBitmap(bitmap);
                                    iSmallScreen.displayBitmap(bitmap, BitmapAlign.BITMAP_ALIGN_CENTER);
                                } else {
                                    showMessage(getString(R.string.small_screen_display_bitmap_null));
                                }
                            } else {
                                showMessage(getString(R.string.device_no_support_small_screen));
                            }
                        }catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                })
                .setNegativeButton(getResString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
        imageView.setImageBitmap(bitmap);
        Dialog dialog = builder.create();
        dialog.show();
    }

    public Bitmap scaleBitmap(Bitmap originBitmap) {
        Bitmap bmp = null;
        if (originBitmap == null) {
            return null;
        }
        try {
            int oriWidth = originBitmap.getWidth();
            int oriHeight = originBitmap.getHeight();
            if (mSmallScreenSize == null) {
                try {
                    mSmallScreenSize = iSmallScreen.getSmallScreenSize();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            if (mSmallScreenSize == null && mSmallScreenSize.length < 2) {
                showMessage(getString(R.string.small_screen_size_null));
                return null;
            }
            int screenWidth = mSmallScreenSize[0];
            int screenHeight = mSmallScreenSize[1];
            if (oriWidth > oriHeight) {
                float scaleWidth = ((float) screenWidth / (float) oriWidth);
                int targetHeight = (int) (oriHeight * scaleWidth);
                Log.d(TAG, "oriWidth: " + oriWidth + " ,oriHeight: " + oriHeight + " ,screenWidth: " + screenWidth + " ,screenHeight: " + screenHeight + " ,scaleWidth: " + scaleWidth + " ,targetHeight: " + targetHeight);
                bmp = Bitmap.createScaledBitmap(originBitmap, screenWidth, targetHeight, false);
            } else {
                float scaleHeight = ((float) screenHeight / (float) oriHeight);
                int targetWidth = (int) (oriWidth * scaleHeight);
                Log.d(TAG, "oriWidth1: " + oriWidth + " ,oriHeight: " + oriHeight + " ,screenWidth: " + screenWidth + " ,screenHeight: " + screenHeight + " ,scaleWidth: " + scaleHeight+ " ,targetHeight: " + targetWidth);
                bmp = Bitmap.createScaledBitmap(originBitmap, targetWidth, screenHeight, false);
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        return bmp;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Bitmap galleryBmp = null;
        if (requestCode == 2 ) {
            if (data != null) {
                Uri uri = data.getData();
                try {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    galleryBmp = BitmapFactory.decodeStream(getContentResolver().openInputStream(uri), null, options);
//                    Log.v(TAG,"printBmp" + printBmp.getDensity());
                    showRet(galleryBmp);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
