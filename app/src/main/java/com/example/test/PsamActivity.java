package com.example.test;

import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;
import android.widget.Toast;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.psam.AidlPsam;
import com.topwise.cloudpos.data.PsamConstant;
import com.topwise.cloudpostest.R;

/**
 * PSAM  card test
 *
 * @author Administrator
 */
public class PsamActivity extends BaseTestActivity {

    private final byte curPsamIndex = 1; // PSAM INDEX
    private final boolean isOpen = false;
    private int index = 1;
    private final AidlDeviceService deviceManager = null;
    private AidlPsam psam = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.psamtest);
        super.onCreate(savedInstanceState);
        psam = DeviceServiceManager.getInstance().getPsamCardReader(PsamConstant.PSAM_DEV_ID_1);

    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (psam == null) {
            psam = DeviceServiceManager.getInstance().getPsamCardReader(PsamConstant.PSAM_DEV_ID_1);
        }
    }

    public void psam1(View v) {
        psam = DeviceServiceManager.getInstance().getPsamCardReader(PsamConstant.PSAM_DEV_ID_1);
        index = 1;
    }

    public void psam2(View v) {
        psam = DeviceServiceManager.getInstance().getPsamCardReader(PsamConstant.PSAM_DEV_ID_2);
        index = 2;
    }

    public void psam3(View v) {
        psam = DeviceServiceManager.getInstance().getPsamCardReader(PsamConstant.PSAM_DEV_ID_3);
        index = 3;
    }

    // open psam card
    public void open(View v) {
        if (psam == null) {
            Toast.makeText(this, "PSAM" + index + " is not supported or an exception has occurred", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                boolean flag = psam.open();
//			psam.setETU((byte)0x02);
                if (flag) {
                    showMessage(getResources().getString(R.string.psam_open_success));
                } else {
                    showMessage(getResources().getString(R.string.psam_open_fail));
                }
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    // send apdu data
    public void apdutest(View v) {
        if (psam == null) {
            Toast.makeText(this, "PSAM" + index + " is not supported or an exception has occurred", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isNormalVelocityClick(DELAY_TIME)) {
            byte[] apdu = new byte[]{0x00, (byte) 0x84, (byte) 0x00, 0x00, 0x04};
            try {
                byte[] data = psam.apduComm(apdu);
                if (null != data) {
                    showMessage(getResources().getString(R.string.psam_apdu_result) + HexUtil.bcd2str(data));
                } else {
                    showMessage(getResources().getString(R.string.psam_apdu_fail));
                }
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    // reset psam card
    public void psamreset(View v) {
        if (psam == null) {
            Toast.makeText(this, "PSAM" + index + " is not supported or an exception has occurred", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                byte[] data = psam.reset(0x00);
                if (null != data) {
                    showMessage(getResources().getString(R.string.psam_reset_success) + HexUtil.bcd2str(data));
                } else {
                    showMessage(getResources().getString(R.string.psam_reset_fail));
                }
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

    // close psam card
    public void close(View v) {
        if (psam == null) {
            Toast.makeText(this, "PSAM" + index + " is not supported or an exception has occurred", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isNormalVelocityClick(DELAY_TIME)) {
            try {
                boolean flag = psam.close();
                if (flag) {
                    showMessage(getResources().getString(R.string.psam_clos_success));
                } else {
                    showMessage(getResources().getString(R.string.psam_clos_success));
                }
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            showMessage(getResources().getString(R.string.psam_not_quick_click));
        }
    }

}
