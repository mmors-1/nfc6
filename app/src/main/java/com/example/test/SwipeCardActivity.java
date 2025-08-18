package com.example.test;

import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;

import com.topwise.cloudpos.aidl.emv.AidlCheckCardListener;
import com.topwise.cloudpos.aidl.emv.level2.AidlEmvL2;
import com.topwise.cloudpos.aidl.magcard.TrackData;
import com.topwise.cloudpostest.R;


public class SwipeCardActivity extends BaseTestActivity {
    private   AidlEmvL2 aidlEmvL2 ;
    private final static int TIME_OUT =60 * 1000;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.swipecard);
        super.onCreate(savedInstanceState);
        aidlEmvL2 = DeviceServiceManager.getInstance().getEmvL2();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(aidlEmvL2 == null) {
            aidlEmvL2 = DeviceServiceManager.getInstance().getEmvL2();
        }
    }

    /**git
     * get track data
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 上午7:29:30
     */
    public void getTrackData(View v) {
            try {
                showMessage(getResources().getString(R.string.please_swipe));
                aidlEmvL2.checkCard(true, false, false, TIME_OUT, new AidlCheckCardListener.Stub() {
                    @Override
                    public void onFindMagCard(TrackData trackData) throws RemoteException {
                        showMessage(getResources().getString(R.string.swipe_success));
                        showMessage(getResources().getString(R.string.one_track_data) + trackData.getFirstTrackData());
                        showMessage(getResources().getString(R.string.two_track_data) + trackData.getSecondTrackData());
                        showMessage(getResources().getString(R.string.three_track_data) + trackData.getThirdTrackData());
                        showMessage(getResources().getString(R.string.card_number_data) + trackData.getCardno());
                        showMessage(getResources().getString(R.string.card_is_valid) + trackData.getExpiryDate());
                        showMessage(getResources().getString(R.string.format_the_track_data) + trackData.getFormatTrackData());
                        showMessage(getResources().getString(R.string.card_service_code) + trackData.getServiceCode());
                    }

                    @Override
                    public void onSwipeCardFail() throws RemoteException {
                        showMessage(getResources().getString(R.string.swipe_fail));
                    }

                    @Override
                    public void onFindICCard() throws RemoteException {
                    }

                    @Override
                    public void onFindRFCard() throws RemoteException {
                    }

                    @Override
                    public void onTimeout() throws RemoteException {
                        showMessage(getResources().getString(R.string.swipe_timeout));
                    }

                    @Override
                    public void onCanceled() throws RemoteException {
                    }

                    @Override
                    public void onError(int i) throws RemoteException {
                        showMessage(getResources().getString(R.string.swipe_error) +" == "+i);
                    }
                });
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
    }


    /**
     * cancel swipe
     *
     * @param v
     * @createtor：Administrator
     * @date:2015-8-4 上午7:29:49
     */
    public void cancelSwipe(View v) {

        if (null != aidlEmvL2) {
            try {
                aidlEmvL2.cancelCheckCard();
                showMessage(getResources().getString(R.string.swipe_interrupted_card_success));
            } catch (RemoteException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                showMessage(getResources().getString(R.string.swipe_interrupted_card_error));
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelSwipe(null);
    }



}
