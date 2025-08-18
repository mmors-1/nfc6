package com.example.test;

import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.iccard.AidlICCard;
import com.topwise.cloudpostest.R;

/**
 *  Chip card test
 * 
 * @author Administrator
 * 
 */
public class ICCardActivity extends BaseTestActivity {

	private AidlICCard iccard = null;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.setContentView(R.layout.iccardtest);
		super.onCreate(savedInstanceState);
		iccard = DeviceServiceManager.getInstance().getICCardReader();
	}

    @Override
    protected void onRestart() {
        super.onRestart();
        if(iccard == null) {
            iccard = DeviceServiceManager.getInstance().getICCardReader();
        }
    }
	/**
	 * open ic card
	 * @param v
	 */
	public void open(View v) {
		if(isNormalVelocityClick(DELAY_TIME)) {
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

	/**
	 * close ic card
	 * @param v
	 */
	public void close(View v) {
		if(isNormalVelocityClick(DELAY_TIME)) {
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

	public void halt(View v) {
		if(isNormalVelocityClick(DELAY_TIME)) {
			try {
				int ret = iccard.halt();
				if (ret == 0x00) {
					showMessage(getResources().getString(R.string.ic_card_disconnect_success));
				} else {
					showMessage(getResources().getString(R.string.ic_card_disconnect_fail));
				}
			} catch (RemoteException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			showMessage(getResources().getString(R.string.psam_not_quick_click));
		}
	}


	public void apduComm(View v) {
		if(isNormalVelocityClick(DELAY_TIME)) {
			byte[] apdu = HexUtil
					.hexStringToByte("0000000000");
			try {
				byte[] data = iccard.apduComm(apdu);
				if (null != data) {
					showMessage(getResources().getString(R.string.ic_card_select_dir) + HexUtil.bcd2str(data));
				} else {
					showMessage(getResources().getString(R.string.ic_card_apdu_fail));
				}
			} catch (RemoteException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			showMessage(getResources().getString(R.string.psam_not_quick_click));
		}
	}

	public void cardReset(View v) {
		if(isNormalVelocityClick(DELAY_TIME)) {
			try {
				byte[] data = iccard.reset(0x00);
				if (null != data && data.length != 0) {
					showMessage(getResources().getString(R.string.ic_card_reset_result) + HexUtil.bcd2str(data));
				} else {
					showMessage(getResources().getString(R.string.ic_card_reset_fail));
				}
			} catch (RemoteException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			showMessage(getResources().getString(R.string.psam_not_quick_click));
		}
	}

	public void isExists(View v) {//检卡有事会失败，复位后再次检测
		if(isNormalVelocityClick(DELAY_TIME)) {
			try {
				boolean flag = iccard.isExist();
				if (flag) {
					showMessage(getResources().getString(R.string.ic_card_is_exist));
				} else {
					showMessage(getResources().getString(R.string.ic_card_not_exist));
				}
			} catch (RemoteException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			showMessage(getResources().getString(R.string.psam_not_quick_click));
		}
	}

	@Override
	public void onDestroy(){
		close(null);
		super.onDestroy();
	}
}
