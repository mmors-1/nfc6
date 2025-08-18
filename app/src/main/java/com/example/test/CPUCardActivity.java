package com.example.test;

import android.content.DialogInterface;
import android.os.RemoteException;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.cpucard.AidlCPUCard;
import com.topwise.cloudpos.aidl.iccard.AidlICCard;
import com.topwise.cloudpos.data.CPUCard;
import com.topwise.cloudpostest.R;

public class CPUCardActivity extends BaseTestActivity {

    private AidlICCard iccard = null;
    private AidlCPUCard mCPUCard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.activity_cpucard);
        super.onCreate(savedInstanceState);
        iccard = DeviceServiceManager.getInstance().getICCardReader();
        mCPUCard = DeviceServiceManager.getInstance().getCPUCardReader();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(iccard == null) {
            iccard = DeviceServiceManager.getInstance().getICCardReader();
        }
        if(mCPUCard == null) {
            mCPUCard = DeviceServiceManager.getInstance().getCPUCardReader();
        }
    }

    public void open(View v) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                boolean flag = iccard.open();
                if (flag) {
                    showMessage(getResources().getString(R.string.ic_card_open_success));
                } else {
                    showMessage(getResources().getString(R.string.ic_card_open_fail));
                }
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void close(View v) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                boolean flag = iccard.close();
                if (flag) {
                    showMessage(getResources().getString(R.string.ic_card_close_success));
                } else {
                    showMessage(getResources().getString(R.string.ic_card_close_fail));
                }
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    int cardType = 1;

    public void initAt88(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            final String[] items = {"AT88SC102", "AT88SC1604", "AT88SC153", "AT88SC1608"};
            AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog);
            dialog.setTitle(getString(R.string.cpu_card_type))
                    .setItems(items, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            cardType = which + 1;
                            int flag = 0;
                            try {
                                showMessage(getString(R.string.cpu_card_type) + ":" + items[which]);
                                flag = mCPUCard.open(cardType + 20);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag == 0) {
                                showMessage(getString(R.string.cpu_init_success));
                            } else {
                                showMessage(getString(R.string.cpu_init_fail));
                            }
                        }
                    });
            dialog.show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void verifyPwdAt88(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            initDialog2(getString(R.string.cpu_param_setting),
                    getString(R.string.cpu_pwd_group), getString(R.string.cpu_card_pwd), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String content = et_money.getText().toString();
                            int pwdGroup = 0;
                            byte[] pwd = null;
                            if (!TextUtils.isEmpty(content)) {
                                pwdGroup = Integer.valueOf(content);
                            }
                            content = et_order.getText().toString();
                            if (!TextUtils.isEmpty(content)) {
                                pwd = HexUtil.hexStringToByte(content);
                            }
                            boolean flag = false;
                            try {
                                showMessage(getString(R.string.cpu_pwd_group) + ":" + pwdGroup);
                                showMessage(getString(R.string.cpu_card_pwd) + ":" + content);
                                flag = mCPUCard.verifyAT88SCPwd(cardType + 20, 0, pwdGroup, pwd);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag) {
                                showMessage(getString(R.string.cpu_verify_pwd_success));
                            } else {
                                showMessage(getString(R.string.cpu_verify_pwd_fail));
                            }
                        }
                    }).show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void writeDataAt88(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            initDialog2(getString(R.string.cpu_param_setting), "offset",
                    getString(R.string.cpu_card_data), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String content = et_money.getText().toString();
                            int offset = 0;
                            byte[] data = null;
                            if (!TextUtils.isEmpty(content)) {
                                offset = Integer.valueOf(content);
                            }
                            content = et_order.getText().toString();
                            if (!TextUtils.isEmpty(content)) {
                                data = HexUtil.hexStringToByte(content);
                            }
                            boolean flag = false;
                            try {
                                showMessage("offset: " + offset);
                                showMessage(getString(R.string.cpu_card_data) + ": " + content);
                                flag = mCPUCard.writeAT88SCDomainData(cardType + 20, 0, offset, data);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag) {
                                showMessage(getString(R.string.cpu_write_success));
                            } else {
                                showMessage(getString(R.string.cpu_write_fail));
                            }
                        }
                    }).show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void readDataAt88(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            initDialog2(getString(R.string.cpu_param_setting), "offset",
                    getString(R.string.cpu_read_len), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String content = et_money.getText().toString();
                            int offset = 0;
                            int len = 2;
                            if (TextUtils.isEmpty(content)) {
                                showMessage("input offset");
                                return;
                            }
                            if (!TextUtils.isEmpty(content)) {
                                offset = Integer.valueOf(content);
                            }
                            content = et_order.getText().toString();
                            if (TextUtils.isEmpty(content)) {
                                showMessage("input Length");
                                return;
                            }
                            if (!TextUtils.isEmpty(content)) {
                                len = Integer.valueOf(content);
                            }
                            Long aLong = Long.valueOf(content);
                            if (aLong > 512){
                                showMessage("Length exceeds 512: ");
                                return;
                            }
                            byte[] flag = null;
                            try {
                                showMessage("offset: " + offset);
                                showMessage(getString(R.string.cpu_read_len) + ": " + content);
                                flag = mCPUCard.readAT88SCDomainData(cardType + 20, 0, offset, len);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag != null) {
                                showMessage(getString(R.string.cpu_readdata_success) + HexUtil.bcd2str(flag));
                            } else {
                                showMessage(getString(R.string.cpu_readdata_fail));
                            }
                        }
                    }).show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    int otherCardType = 0x0E;

    public void resetCard(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            final String[] items = {"SLE4442", "SLE44X8", "AT24C01", "AT24C02",
                    "AT24C04", "AT24C08", "AT24C16", "AT24C32", "AT24C64", "AT24C128",
                    "AT24C256", "AT24C512", "AT24C1024"};
            AlertDialog.Builder dialog = new AlertDialog.Builder(this,R.style.MyDialog);
            dialog.setTitle(getString(R.string.cpu_card_type))
                    .setItems(items, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            int flag = 0;
                            int cardType = 0;
                            switch (which) {
                                case 0:
                                    cardType = CPUCard.CPUCardType.SLE4442;
                                    otherCardType = CPUCard.CPUCardType.SLE4442;
                                    break;
                                case 1:
                                    cardType = CPUCard.CPUCardType.SLE44X8;
                                    otherCardType = CPUCard.CPUCardType.SLE44X8;
                                    break;
                                default:
                                    cardType = CPUCard.CPUCardType.AT24CXX;
                                    otherCardType = (int) Math.pow(2, which - 2);
                                    break;
                            }
                            try {
                                showMessage(getString(R.string.cpu_card_type) + ":" + items[which]);
                                flag = mCPUCard.open(cardType);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag == 0) {
                                showMessage(getString(R.string.cpu_init_success));
                            } else {
                                showMessage(getString(R.string.cpu_init_fail));
                            }
                        }
                    });
            dialog.show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void verifyPwd(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            if(otherCardType != CPUCard.CPUCardType.SLE4442 &&
                    otherCardType != CPUCard.CPUCardType.SLE44X8) {
                showMessage(getString(R.string.cpu_not_verify_pwd));
                return;
            }
            initDialog(getString(R.string.cpu_param_setting),
                    "pwd: ", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            byte[] pwd = null;
                            String content = et_money.getText().toString();
                            if (!TextUtils.isEmpty(content)) {
                                pwd = HexUtil.hexStringToByte(content);
                            }
                            showMessage("pwd:" + content);
                            boolean flag = false;
                            try {
                                flag = mCPUCard.verifyPwd(otherCardType, pwd);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag) {
                                showMessage(getString(R.string.cpu_verify_pwd_success));
                            } else {
                                showMessage(getString(R.string.cpu_verify_pwd_fail));
                            }
                        }
                    }).show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void writeData(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            initDialog2(getString(R.string.cpu_param_setting),
                    "offset", getString(R.string.cpu_card_data),
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            byte[] data = null;
                            int offset = 0;
                            String content = et_money.getText().toString();
                            if (!TextUtils.isEmpty(content)) {
                                offset = Integer.valueOf(content);
                            }
                            showMessage("offset: " + offset);
                            content = et_order.getText().toString();
                            if (!TextUtils.isEmpty(content)) {
                                data = HexUtil.hexStringToByte(content);
                            }
                            showMessage(getString(R.string.cpu_card_data) + ":" + content);
                            boolean flag = false;
                            try {
                                if (otherCardType != CPUCard.CPUCardType.SLE4442 &&
                                        otherCardType != CPUCard.CPUCardType.SLE44X8) {
                                    flag = mCPUCard.writeAt24c(otherCardType, offset, data);
                                } else {
                                    flag = mCPUCard.write(otherCardType, offset, data);
                                }
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag) {
                                showMessage(getString(R.string.cpu_write_success));
                            } else {
                                showMessage(getString(R.string.cpu_write_fail));
                            }
                        }
                    }).show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    public void readData(View view) {
        if (isNormalVelocityClick(DELAY_TIME)) {
            initDialog2(getString(R.string.cpu_param_setting), "offset",
                    getString(R.string.cpu_read_len), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            int offset = 0;
                            int len = 2;
                            String content = et_money.getText().toString();
                            if (TextUtils.isEmpty(content)) {
                                showMessage("input offset");
                                return;
                            }
                            if (!TextUtils.isEmpty(content)) {
                                offset = Integer.valueOf(content);
                            }
                            content = et_order.getText().toString();
                            if (TextUtils.isEmpty(content)) {
                                showMessage("input Length");
                                return;
                            }
                            if (!TextUtils.isEmpty(content)) {
                                len = Integer.valueOf(content);
                            }
                            Long aLong = Long.valueOf(content);
                            if (aLong > 512){
                                showMessage("Length exceeds 512: ");
                                return;
                            }
                            byte[] flag = null;
                            try {
                                showMessage("offset: " + offset);
                                showMessage(getString(R.string.cpu_read_len) + ": " + content);
                                if (otherCardType != CPUCard.CPUCardType.SLE4442 &&
                                        otherCardType != CPUCard.CPUCardType.SLE44X8) {
                                    flag = mCPUCard.readAt24c(otherCardType, offset, len);
                                } else {
                                    flag = mCPUCard.read(otherCardType, offset, len);
                                }
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                            if (flag != null) {
                                showMessage(getString(R.string.cpu_readdata_success) + HexUtil.bcd2str(flag));
                            } else {
                                showMessage(getString(R.string.cpu_readdata_fail));
                            }
                        }
                    }).show();
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    @Override
    public void onDestroy() {
        close(null);
        super.onDestroy();
    }
}
