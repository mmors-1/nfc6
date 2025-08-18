package com.example.test;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.rfcard.AidlRFCard;
import com.topwise.cloudpos.data.RFCard;
import com.topwise.cloudpostest.R;

import java.util.Random;

/**
 * RF card test
 *
 * @author Tianxiaobo
 */
public class RFCardActivity extends BaseTestActivity {

    public AidlRFCard rfcard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.rfcardtest);
        super.onCreate(savedInstanceState);
        rfcard = DeviceServiceManager.getInstance().getRfCardReader();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(rfcard == null) {
            rfcard = DeviceServiceManager.getInstance().getRfCardReader();
        }
    }

    /**
     * opecn RF card
     * @param v
     */
    public void open(View v) {
        try {
            boolean flag = rfcard.open();
            if (flag) {
                showMessage(getResources().getString(R.string.rf_card_open_success));
            } else {
                showMessage(getResources().getString(R.string.rf_card_open_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * close RF card
     * @param v
     */
    public void close(View v) {
        try {
            boolean flag = rfcard.close();
            if (flag) {
                showMessage(getResources().getString(R.string.rf_card_close_success));
            } else {
                showMessage(getResources().getString(R.string.rf_card_close_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * RF card is exist
     * @param v
     */
    public void isExists(View v) {
        try {
            boolean flag = rfcard.isExist();
            if (flag) {
                showMessage(getResources().getString(R.string.rf_card_is_exist));
            } else {
                showMessage(getResources().getString(R.string.rf_card_not_exist));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * RF card reset
     * @param v
     */
    public void reset(View v) {
        try {
            int type = rfcard.getCardType();
            byte[] data = rfcard.reset(type);
            if (null != data) {
                showMessage(getResources().getString(R.string.rf_card_reset_result) + HexUtil.bcd2str(data) +"   type " +type);
            } else {
                showMessage(getResources().getString(R.string.rf_card_reset_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * halt
     * @param v
     */
    public void halt(View v) {
        try {
            int ret = rfcard.halt();
            if (ret == 0x00) {
                showMessage(getResources().getString(R.string.rf_card_halt_success));
            } else {
                showMessage(getResources().getString(R.string.rf_card_halt_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     *  read card type
     * @param v
     */
    public void readCardType(View v) {
        try {
            int type = rfcard.getCardType();
            if (type == 0) {
                showMessage(getResources().getString(R.string.rf_card_type_read_fail));
            }else if(type == 0XFF){
                showMessage(getResources().getString(R.string.rf_card_type_read_multi));
            }else {
                showMessage(getResources().getString(R.string.rf_card_type_read_success) + type);
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            showMessage(getResources().getString(R.string.rf_card_type_read_fail));
        }

    }

    /**
     *  send apdu  data
     * @param v
     */
    public void apduComm(View v) {
        try {
            byte[] apdu = HexUtil
                    .hexStringToByte("00A404000E315041592E5359532E4444463031");
            byte[] data = rfcard.apduComm(apdu);
            if (data != null) {
                showMessage(getResources().getString(R.string.rf_card_apdu_success) + HexUtil.bcd2str(data));
            } else {
                showMessage(getResources().getString(R.string.rf_card_apdu_fail));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * auth
     * @param v
     */
    public void auth(View v) {
        authCard();
    }

    /**
     * add value
     * @param v
     */
    public void addValue(View v) {
        try {
            if(authCard()) {
                int retCode = rfcard.addValue((byte) 0x08, new byte[]{(byte) 0x00, (byte) 0x00,
                        (byte) 0x01, (byte) 0x00});
                showMessage(getResources().getString(R.string.rf_card_addvalue_result) + retCode);
                if (retCode == 0x00) {
                    showMessage(getResources().getString(R.string.rf_card_addvalue_success));
                } else {
                    showMessage(getResources().getString(R.string.rf_card_addvalue_fail));
                }
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * reduce Value
     * @param v
     */
    public void reduceValue(View v) {
        try {
            if(authCard()) {
                int retCode = rfcard.reduceValue((byte) 0x08, new byte[]{(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x01});
                showMessage(getResources().getString(R.string.rf_card_reducevalue_result) + retCode);
                if (retCode == 0x00) {
                    showMessage(getResources().getString(R.string.rf_card_reducevalue_success));
                } else {
                    showMessage(getResources().getString(R.string.rf_card_reducevalue_fail));
                }
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void restoreData(View v) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            LinearLayout ll = new LinearLayout(this);
            ll.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            ll.setOrientation(LinearLayout.VERTICAL);
            final EditText etOri = new EditText(this);
            final EditText etTar = new EditText(this);
            etOri.setInputType(InputType.TYPE_CLASS_NUMBER);
            etTar.setInputType(InputType.TYPE_CLASS_NUMBER);
            etOri.setHint("0-255 origin block");
            etTar.setHint("0-255 target block");
            ll.addView(etOri);
            ll.addView(etTar);
            builder.setView(ll);
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        int oriBlock = Integer.parseInt(etOri.getText().toString());
                        int tarBlock = Integer.parseInt(etTar.getText().toString());
                        if (oriBlock < 255 && tarBlock < 255) {
                            int ret = rfcard.backupsBlock((byte) oriBlock, (byte) tarBlock);
                            showMessage("restore result: " + ret );
                        }
                    }catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            Dialog dialog = builder.create();
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * read block data
     * @param v
     */
    public void readBlockData(View v) {
        try {
            if(authCard()) {
                byte[] data = new byte[16];
                byte[] data1 = new byte[16];
                int length = rfcard.readBlock((byte) 0x08, data);
                int length1 = rfcard.readBlock((byte) 0x09, data1);
                if (length == 0x00) {
                    showMessage(getResources().getString(R.string.rf_card_blockdata_success) + " block 8: \n" + HexUtil.bcd2str(data));
                    showMessage(getResources().getString(R.string.rf_card_blockdata_success) + " block 9: \n" + HexUtil.bcd2str(data1));
                } else {
                    showMessage(getResources().getString(R.string.rf_card_blockdata_fail));
                }
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * write block
     * @param v
     */
    public void writeBlock(View v) {
        try {
            if(authCard()) {
                int retCode = rfcard.writeBlock((byte) 0x08, new byte[]{
                        (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x00,
                        (byte) 0xFF, (byte) 0xFE, (byte) 0xFF, (byte) 0xFF,
                        (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x00,
                        (byte) 0x01, (byte) 0xFE, (byte) 0x01, (byte) 0xFE
                });
                showMessage(getResources().getString(R.string.rf_card_write_blockdata_result) + retCode);
                int retCode1 = rfcard.writeBlock((byte) 0x09, new byte[]{
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00
                });
                showMessage(getResources().getString(R.string.rf_card_write_blockdata_result) + retCode);
                if (retCode == 0x00 && retCode1 == 0x00) {
                    showMessage(getResources().getString(R.string.rf_card_write_blockdata_success));
                } else {
                    showMessage(getResources().getString(R.string.rf_card_write_blockdata_fail));
                }
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        close(null);
        super.onDestroy();
    }

    /**
     * test get ATQA data
     *
     * @param view
     */
    public void getATQA(View view) {
        try {
            byte[] data = rfcard.getATQA();
            if (data == null ||data.length == 0) {
                showMessage("getATQA FAIL");
            }else {
                showMessage("getATQA SUCCESS. " + HexUtil.bcd2str(data));
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * test activity ID card
     *
     * @param view
     */
    public void activateIDCard(View view) {

        try {
            int type = rfcard.getCardType();
            byte[] data = rfcard.activateTypeAOrIDCard(type);
            if (null != data) {
                showMessage("activateIDCard SUCCESS. " + HexUtil.bcd2str(data));
            } else {
                showMessage("activateIDCard FAIL");
            }
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void getUid(View view) {
        try {
            byte[] cardCode = rfcard.getUID();
            if (null != cardCode) {
                showMessage("getCardCode SUCCESS. " + HexUtil.bcd2str(cardCode));
            } else {
                showMessage("getCardCode FAIL");
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }

    }

    private boolean authCard(){
        try {
            int cardType = rfcard.getCardType();
            if(cardType == RFCard.RFCardType.TYPEA || cardType == RFCard.RFCardType.TYPEB) {
                showMessage(getResources().getString(R.string.rf_card_no_support));
                return false;
            }
            byte[] resetData = rfcard.reset(cardType);
            if (resetData == null) {
                showMessage(getResources().getString(R.string.rf_card_auth_not_exist));
                return false;
            }
            int retCode = 0;
            if (resetData.length > 4) {
                byte[] newData = new byte[4];
                System.arraycopy(resetData, resetData.length - 5, newData, 0, 4);
                retCode = rfcard.auth((byte) 0x00, (byte) 0x08, new byte[]{
                        (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF}, newData);
            } else {
                retCode = rfcard.auth((byte) 0x00, (byte) 0x08, new byte[]{
                        (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF}, resetData);
            }

            showMessage(getResources().getString(R.string.rf_card_auth_result) + retCode);
            if (0x00 == retCode) {
                showMessage(getResources().getString(R.string.rf_card_auth_success));
            } else {
                showMessage(getResources().getString(R.string.rf_card_auth_fail));
            }
            return true;
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return false;
    }

    public void felicaRequestService(View view) {
        try {
            byte[] cardCode = rfcard.getUID();
            if (null != cardCode && cardCode.length >= 8) {
                byte[] apduDate = new byte[12];
                apduDate[0] = (byte)0x02;
                apduDate[9] = (byte)0x01;
                apduDate[10] = (byte)0xFF;
                apduDate[11] = (byte)0xFF;
                System.arraycopy(cardCode,0,apduDate,1,8);
                byte[] resultData = rfcard.felicaTransceive(apduDate);
                if(resultData != null) {
                    showMessage("felica card apdu success: " + HexUtil.bcd2str(resultData));
                } else {
                    showMessage("felica card apdu fail");
                }
            } else {
                showMessage("getCardCode FAIL");
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
