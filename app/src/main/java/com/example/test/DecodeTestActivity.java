package com.example.test;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.topwise.cloudpos.aidl.camera.AidlCameraScanCode;
import com.topwise.cloudpos.aidl.camera.AidlDecodeCallBack;
import com.topwise.cloudpos.aidl.camera.DecodeMode;
import com.topwise.cloudpos.aidl.camera.DecodeParameter;
import com.topwise.cloudpostest.R;

public class DecodeTestActivity extends Activity implements View.OnClickListener{
    private static final int VIEWPAGER_WAIT = 0x0;
    private SurfaceHolder mSurfaceHolder;
    private SurfaceView mSurfaceView;
    private RelativeLayout mResultLayout;
    private TextView mScanResultText;
    private ImageView mMenuImageView;
    private MyViewPager mMyViewPager;
    private int[] imgIdArray;
    private ImageView[] mImageViews;
    private int mViewPagerIndex = 0;
    private ScrollView scrollView;

    AidlCameraScanCode mDecodeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);
        mDecodeManager = DeviceServiceManager.getInstance().getCameraManager();
        setContentView(R.layout.activity_decode_test);
        initViewPager();


        mSurfaceView = (SurfaceView) findViewById(R.id.qr_code_preview_view);
        mResultLayout = (RelativeLayout)findViewById(R.id.resultLayout);
        mScanResultText = (TextView) findViewById(R.id.scanresult);
        scrollView = findViewById(R.id.sv_decode);
        mScanResultText.setText("result: " );
        mMenuImageView = (ImageView) findViewById(R.id.menu_imageview);
        mMenuImageView.setOnClickListener(this);

        mSurfaceView.setKeepScreenOn(true);
        mSurfaceHolder = mSurfaceView.getHolder();
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            String version = mDecodeManager.getDecodeLibVersion();
            Log.v("asewang","version " + version);
            DecodeParameter decodeParameter = new DecodeParameter();
            decodeParameter.
                    setDecodeMode(DecodeMode.MODE_CONTINUE_SCAN_CODE).
                    setDecodeIntervalTime(1000).
                    setFlashLightTimeout(60000);
            mDecodeManager.startDecode(decodeParameter, new AidlDecodeCallBack.Stub() {
                @Override
                public void onResult(String s) throws RemoteException {
                    handleDecode(s);
                }

                @Override
                public void onError(int i) throws RemoteException {
                }
            });
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            mDecodeManager.stopDecode();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.menu_imageview:
                //mSurfaceCreated = false;
                //startActivity(new Intent(this, DecoderLibSelectActivity.class));
                break;
        }
    }

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case VIEWPAGER_WAIT:
                    if (mMyViewPager != null) {
                        mMyViewPager.setCurrentItem(mViewPagerIndex ++, true);
                    }
                    break;
            }

            super.handleMessage(msg);
        }
    };

    private void initViewPager(){
        mMyViewPager = (MyViewPager)  findViewById(R.id.viewPager);
        imgIdArray = new int[]{R.drawable.ad_m3p, R.drawable.ad_t1, R.drawable.ad_t1plus, R.drawable.ad_t3};

        mImageViews = new ImageView[imgIdArray.length];
        for (int i = 0; i < mImageViews.length; i++) {
            ImageView imageView = new ImageView(this);
            mImageViews[i] = imageView;
            imageView.setBackgroundResource(imgIdArray[i]);
        }

        //设置Adapter
        mMyViewPager.setAdapter(new MyAdapter());
        //设置监听，主要是设置点点的背景
        //mMyViewPager.setOnPageChangeListener(this);
        //mMyViewPager.setCurrentItem(0,false);
        mMyViewPager.setCanSwipe(false);
        //mHandler.sendEmptyMessageAtTime(1,50000);
        startLoop();
    }

    public class MyAdapter extends PagerAdapter {
        @Override
        public int getCount() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isViewFromObject(View arg0, Object arg1) {
            return arg0 == arg1;
        }

        @Override
        public void destroyItem(View container, int position, Object object) {
            ((ViewPager) container).removeView(mImageViews[position % mImageViews.length]);

        }

        /**
         * 载入图片进去，用当前的position 除以 图片数组长度取余数是关键
         */
        @Override
        public Object instantiateItem(View container, int position) {
            ((ViewPager) container).addView(mImageViews[position % mImageViews.length], 0);
            return mImageViews[position % mImageViews.length];
        }
    }

    Thread mLoopThread;
    private void startLoop() {
        if (mLoopThread == null) {
            mLoopThread = new Thread() {
                @Override
                public void run() {
                    try {
                        while (!Thread.currentThread().isInterrupted()) {
                            Thread.sleep(4000);
                            mHandler.sendEmptyMessage(VIEWPAGER_WAIT);
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        Thread.currentThread().interrupt();
                    }
                }
            };
        }
        mLoopThread.start();
    }

    private volatile  boolean mInPrinter = false;
    private void handleDecode(final String result) {
        if (result != null && !mInPrinter) {
            if("1234567890135".equals(result) || "1234567890142".equals(result) || "1234567890159".equals(result)){
                mInPrinter = true;
            }

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if("1234567890135".equals(result)){
                        mResultLayout.setBackground(getResources().getDrawable(R.drawable.product1));
                        mScanResultText.setText("");
                        //printBmp();
                    } else if("1234567890142".equals(result)){
                        mResultLayout.setBackground(getResources().getDrawable(R.drawable.product2));
                        mScanResultText.setText("");
                        //printBmp();
                    } else if("1234567890159".equals(result)){
                        mResultLayout.setBackground(getResources().getDrawable(R.drawable.product3));
                        mScanResultText.setText("");
                        //printBmp();
                    } else {
                        mResultLayout.setBackground(getResources().getDrawable(R.drawable.product0));
                        mScanResultText.setText("result: " + result);
                        scrollView.post(new Runnable() {
                            @Override
                            public void run() {
                                scrollView.fullScroll(ScrollView.FOCUS_DOWN);
                            }
                        });
                    };
                }
            });
        }
    }
}
