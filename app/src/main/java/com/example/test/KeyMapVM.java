package com.example.test;

import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.databinding.BindingAdapter;

import android.util.Log;
import android.view.View;

import com.topwise.cloudpos.aidl.keymanager.AidlKeyManager;
import com.topwise.cloudpos.aidl.keymanager.KeyType;
import com.topwise.cloudpos.aidl.pinpad.AidlPinpad;
import com.topwise.cloudpos.aidl.printer.AidlPrinter;
import com.topwise.cloudpos.data.PinpadConstant;

import java.util.Arrays;


public class KeyMapVM extends BaseObservable {
//    private final IGEDI mGedi;
//    private final GEDI_KMS_e_KEYPURPOSE mKeyPurpose;
//    private final GEDI_KMS_e_KEYTYPE mKeyType;
    private int mKeyType;
    private AidlPinpad pinpad;
    private String title;
    @Bindable
    private String[] tag = new String[100];

    @Bindable
    private String[] keyMap = new String[100];
    @Bindable
    private int visibility = View.GONE;


    KeyMapVM(int keyType, String keyPurpose) {
//        mGedi = GEDI.getInstance();
        mKeyType = keyType;
//        mKeyPurpose = keyPurpose;

        // Set keymap title;
        switch (keyType) {
            case PinpadConstant.KeyType.KEYTYPE_TMK:
                title = "TMK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_PEK:
                title = "PEK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_MAK:
                title = "MAK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_TDK:
                title = "TDK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_TEK:
                title = "TEK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_DUKPT_DES_BDK:
                title = "DUKPT DES BDK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_DUKPT_DES_IPEK:
                title = "DUKPT DES IPEK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_BDK:
                title = "DUKPT AES BDK";
                break;
            case PinpadConstant.KeyType.KEYTYPE_DUKPT_AES_IPEK:
                title = "DUKPT AES IPEK";
                break;
        }
//
//        switch (keyPurpose) {
//            case "PIN":
//                title += " - PIN";
//                break;
//            case "DATA":
//                title += " - DATA";
//                break;
//        }
    }

    @Bindable
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Bindable
    public String[] getTag() {
        return tag;
    }

    public void setTag(String[] tag) {
        this.tag = tag;
    }

    @Bindable
    public String[] getKeyMap() {
        return keyMap;
    }

    public void setKeyMap(String[] keyMap) {
        this.keyMap = keyMap;
    }

    @Bindable
    public int getVisibility() {
        return visibility;
    }

    public void setVisibility(int visibility) {
        this.visibility = visibility;
        notifyPropertyChanged(visibility);
    }

    public void fillKeyMap() {
        pinpad = DeviceServiceManager.getInstance().getPinpadManager(PinpadConstant.PinpadId.BUILTIN);
        setVisibility(View.VISIBLE);
        int i = 0;
        while (i < 81) {
            try {
                if (pinpad.getKeyState(mKeyType, i)){
//                if (mGedi.getKMS().KeyPresenceTest(mKeyType, mKeyPurpose, i)) {
//                if (true) {
                    String kcv = HexUtil.bcd2str(pinpad.getKeyCheckValue(mKeyType, i));
                    tag[i] = "index: " + i + " ,kcv: " + kcv;
                    keyMap[i] = "O";
//                    kcvs[index++] = kcv;
//                    Log.d("lida", "kcvs: " + Arrays.toString(kcvs) + " ,kcvs.length: " + kcvs.length);
                } else {
//                    hint[i] = "No key injected for this index";
                    keyMap[i] = "X";
                }
            } catch (Exception e) {
//            } catch (GediException e) {
//                if (e.getErrorCode() == GEDI_e_Ret.KMS_INVALID_INDEX) {
//                    keyMap[i] = "I";
//                    break;
//                } else if (e.getErrorCode() == GEDI_e_Ret.NOT_SUPPORTED) {
//                    keyMap[i] = "N";
//                    break;
//                }
                e.printStackTrace();
            }
            i++;
            notifyPropertyChanged(visibility);
        }
    }
}
