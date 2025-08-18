package com.example.test;

import androidx.databinding.DataBindingUtil;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.topwise.cloudpos.aidl.pinpad.AidlPinpad;
import com.topwise.cloudpos.data.PinpadConstant;
import com.topwise.cloudpostest.R;
import com.topwise.cloudpostest.databinding.ActivityKeymapBinding;

import java.util.concurrent.ThreadPoolExecutor;

public class KeyMapActivity extends BaseTestActivity  {
    private ActivityKeymapBinding mKeyMapsBinding;
    private KeyMapVM mKeyMapDSP;
    private KeyMapVM mKeyMapDSD;
    private KeyMapVM mKeyMap3DP;
    private KeyMapVM mKeyMap3DD;
    private KeyMapVM mKeyMapDKP;
    private KeyMapVM mKeyMapDKD;
    private KeyMapVM mKeyMapDIP;
    private KeyMapVM mKeyMapAKD;
    private KeyMapVM mKeyMapAIP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("lida", "start");
        setContentView(new LinearLayout(this));
        showProgressDialog(this);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mKeyMapsBinding = DataBindingUtil.setContentView(KeyMapActivity.this, R.layout.activity_keymap);
                findViewById(R.id.delete_key).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showProgressDialog(KeyMapActivity.this);
                        new Thread(deleteRun).start();
                    }
                });

                findViewById(R.id.check_key).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        checkKey();
                        ViewGroup rootView = (ViewGroup) findViewById(R.id.ll_km);
                        traverseViewGroupAndSetUpListeners(rootView);
                    }
                });
                dropProgressbar();
            }
        }, 1000);
//        mKeyMapsBinding = DataBindingUtil.setContentView(this, R.layout.activity_keymap);
        Log.d("lida", "end");
    }

    private void traverseViewGroupAndSetUpListeners(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);

            if (child instanceof ViewGroup) {
                // 如果子视图是视图组，递归遍历
                traverseViewGroupAndSetUpListeners((ViewGroup) child);
            } else if (child instanceof TextView) {
                // 如果子视图是按钮，设置点击监听器
                final TextView textView = (TextView) child;
                if (textView.getText().toString().equals("Delete All Key") || textView.getText().toString().equals("Check Key")) {
                    continue;
                }
                textView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(KeyMapActivity.this);
                        builder.setTitle("KeyCheckValue");
                        builder.setTitle("" + textView.getTag());
                        Dialog dialog = builder.create();
                        dialog.show();
//                        Toast.makeText(KeyMapActivity.this, "" + textView.getTag(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
            // 你可以继续添加其他类型的视图和监听器设置
        }
    }

    Runnable deleteRun = new Runnable() {
        @Override
        public void run() {
            AidlPinpad pinpad = DeviceServiceManager.getInstance().getPinpadManager(PinpadConstant.PinpadId.BUILTIN);
            boolean ret = false;
            try {
                ret = pinpad.deletePedKey(0,0,0x01);
                dropProgressbar();
            } catch (RemoteException e) {
                e.printStackTrace();
                dropProgressbar();
            }
            final boolean finalRet = ret;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(KeyMapActivity.this, " ret " + finalRet, Toast.LENGTH_SHORT).show();
                }
            });
        }
    };
    public void checkKey() {

        mKeyMapDSP = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_TMK, "PIN");
        mKeyMapsBinding.keyMapDSP.setKey(mKeyMapDSP);

        mKeyMapDSD = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_PEK, "DATA");
        mKeyMapsBinding.keyMapDSD.setKey(mKeyMapDSD);

        mKeyMap3DP = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_MAK, "PIN");
        mKeyMapsBinding.keyMap3DP.setKey(mKeyMap3DP);

        mKeyMap3DD = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_TDK, "DATA");
        mKeyMapsBinding.keyMap3DD.setKey(mKeyMap3DD);

        mKeyMapDKP = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_TEK, "PIN");
        mKeyMapsBinding.keyMapDKP.setKey(mKeyMapDKP);

        mKeyMapDKD = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_DUKPT_DES_BDK, "DATA");
        mKeyMapsBinding.keyMapDKD.setKey(mKeyMapDKD);

        mKeyMapDIP = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_DUKPT_DES_IPEK, "DATA");
        mKeyMapsBinding.keyMapDIP.setKey(mKeyMapDIP);

        mKeyMapAKD = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_BDK, "DATA");
        mKeyMapsBinding.keyMapAKD.setKey(mKeyMapAKD);

        mKeyMapAIP = new KeyMapVM(PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_IPEK, "DATA");
        mKeyMapsBinding.keyMapAIP.setKey(mKeyMapAIP);

        showProgressDialog(this);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mKeyMapDSP.fillKeyMap();

                mKeyMapDSD.fillKeyMap();

                mKeyMap3DP.fillKeyMap();
                scrollDown();

                mKeyMap3DD.fillKeyMap();
                scrollDown();

                mKeyMapDKP.fillKeyMap();
                scrollDown();

                mKeyMapDKD.fillKeyMap();
                scrollDown();

                mKeyMapDIP.fillKeyMap();
                scrollDown();

                mKeyMapAKD.fillKeyMap();
                scrollDown();

                mKeyMapAIP.fillKeyMap();
                scrollDown();
                dropProgressbar();
            }
        }).start();
    }

    private void scrollDown() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mKeyMapsBinding.keyMapsContainer.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

}