package com.example.test;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.topwise.cloudpos.aidl.AidlDeviceService;
import com.topwise.cloudpos.aidl.printer.AidlPrinter;
import com.topwise.cloudpos.aidl.printer.AidlPrinterListener;
import com.topwise.cloudpos.aidl.printer.Align;
import com.topwise.cloudpos.aidl.printer.ImageUnit;
import com.topwise.cloudpos.aidl.printer.PrintCuttingMode;
import com.topwise.cloudpos.aidl.printer.PrintItemObj;
import com.topwise.cloudpos.aidl.printer.PrintItemObj.ALIGN;
import com.topwise.cloudpos.aidl.printer.PrintTemplate;
import com.topwise.cloudpos.aidl.printer.TextUnit;
import com.topwise.cloudpos.aidl.shellmonitor.AidlShellMonitor;
import com.topwise.cloudpostest.R;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
/**
 * print aging
 *
 * @author Tianxiaobo
 */

/**
 * aging test
 *
 * @author Tianxiaobo
 */
public class PrintAgingActivity extends BaseTestActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private AidlPrinter printerDev = null;
    private final String  TAG ="TPW-PrintAgingActivity";
    private RadioGroup mRgDensity;
    private RadioButton mRdLight, mRdMedium, mRdDark;
    private Button mPrintText, mPrintBitmap, mStopPrint, mPrintTicket,mPrintSpeed;
    private Switch mPrintLoop;
    private EditText mPrintLoopDelayTime;
    private int mDensity = 3;
    private boolean isCycle = true;
    private final int mCount = 0;
    private boolean isStop;
    private Handler mHandler;
    private AidlShellMonitor aidlShellMonitor ;
    private int cuttingMode = 0;
    private Switch autoAgeCuttingSwitch;

    private static final int DEFAULT_TIME = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.printer_age_main);
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        printerDev = DeviceServiceManager.getInstance().getPrintManager();
        aidlShellMonitor = DeviceServiceManager.getInstance().getShellMonitor();
        Typeface typeface = Typeface.createFromAsset(getAssets(),"topwise.ttf");
        PrintTemplate.getInstance().init(this,typeface);
        initView();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if(printerDev == null) {
            printerDev = DeviceServiceManager.getInstance().getPrintManager();
        }
        if(aidlShellMonitor == null) {
            aidlShellMonitor = DeviceServiceManager.getInstance().getShellMonitor();
        }
    }

    private void initView() {
        mRgDensity = findViewById(R.id.rg_density);
        mPrintText = findViewById(R.id.bt_print_text);
        mPrintBitmap = findViewById(R.id.bt_print_bitmap);
        mStopPrint = findViewById(R.id.bt_stop_print);
        mPrintTicket = findViewById(R.id.bt_print_ticket);
        mPrintSpeed = findViewById(R.id.print_print_speed);
        mPrintLoop = findViewById(R.id.sw_print_loop);
        mPrintLoopDelayTime = findViewById(R.id.edit_text);
        autoAgeCuttingSwitch = findViewById(R.id.sw_auto_cutting);
        mPrintText.setOnClickListener(this);
        mPrintBitmap.setOnClickListener(this);
        mPrintTicket.setOnClickListener(this);
        mStopPrint.setOnClickListener(this);
        mPrintSpeed.setOnClickListener(this);
        mRgDensity.setOnCheckedChangeListener(new MyCheckChangerListener());
        mPrintLoop.setOnCheckedChangeListener(this);

        mHandler = new MyHandler();

        if (!Build.DISPLAY.contains("1018")) {
            autoAgeCuttingSwitch.setChecked(false);
        }
        autoAgeCuttingSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.v(TAG,"autoAgeCuttingSwitch isChecked: " + isChecked);
                if (isChecked){
                    String isSupport = MainActivity.getProp(PrintAgingActivity.this, "ro.device.support.cutting_paper");
                    if (!"true".equals(isSupport)) {
                        showMessage(getResources().getString(R.string.print_system_no_support));
                    }
                }
            }
        });
    }
    private void autoCuttingPaper() {
        if(autoAgeCuttingSwitch.isChecked()) {
            try {
                printerDev.cuttingPaper(cuttingMode == 0 ? PrintCuttingMode.CUTTING_MODE_HALT : PrintCuttingMode.CUTTING_MODE_FULL);
                Log.v(TAG,"autoCuttingPaper");
                Thread.sleep(1000);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    int cuttingPaperIndex = 0;
    public void ageCuttingPaper(View v){
        String isSupport = MainActivity.getProp(this, "ro.device.support.cutting_paper");
        if (!"true".equals(isSupport)) {
            showMessage(getResources().getString(R.string.print_system_no_support));
            return;
        }
        final String[] mode = new String[]{"HALT", "FULL"};
        AlertDialog.Builder dialog = new AlertDialog.Builder(this, R.style.MyDialog)
                .setTitle(getResources().getString(R.string.pinpad_dukpt_aes_work_key_type))
                .setSingleChoiceItems(mode, cuttingPaperIndex, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int result = -1;
                        switch (mode[which]) {
                            case "HALT":
                                try {
                                    result = printerDev.cuttingPaper(PrintCuttingMode.CUTTING_MODE_HALT);
                                    cuttingMode = 0;
                                    cuttingPaperIndex = which;
                                } catch (RemoteException e) {
                                    e.printStackTrace();
                                }
                                break;
                            case "FULL":
                                try {
                                    result = printerDev.cuttingPaper(PrintCuttingMode.CUTTING_MODE_FULL);
                                    cuttingMode = 1;
                                    cuttingPaperIndex = which;
                                } catch (RemoteException e) {
                                    e.printStackTrace();
                                }
                                break;
                            default:
                                break;
                        }
                        if(result == 0) {
                            showMessage(getString(R.string.print_cut_paper_success));
                        } else if(result == -1) {
                            showMessage(getString(R.string.print_system_no_support));
                        } else {
                            showMessage(getString(R.string.print_cut_error_code) + result);
                        }
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    class MyHandler extends Handler {

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case 1:
                    if (msg.arg1 == 1) {
                        String printErrorInfo = getprintErrorInfo(msg.arg2);
                        if (printErrorInfo != null && printErrorInfo.length() != 0) {
                            Toast.makeText(PrintAgingActivity.this, printErrorInfo, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        return;
                    } else {
                        return;
                    }
                default:
                    break;
            }
        }
    }

    @Override
    public void onClick(View v) {
        isStop = false;
        picIndex = 0;
        switch (v.getId()) {
            case R.id.bt_print_text:
                setPrintDensity(mDensity);
                printText();
                break;

            case R.id.bt_print_bitmap:
                setPrintDensity(mDensity);
                printBitmap();
                break;

            case R.id.bt_stop_print:
                isStop = true;
                break;
            case R.id.bt_print_ticket:
                setPrintDensity(mDensity);
                printTicke();
                break;
            case R.id.print_print_speed:
                setPrintDensity(mDensity);
                printSpeed();
                break;
            default:
                break;
        }

    }

    int picIndex = 0;

    private void printBitmap() {
        if (!isStop) {
            printBitmaps();
        }
    }

    public void printBitmaps() {
        try {

           PrintTemplate template = PrintTemplate.getInstance();
           template.clear();
             String startTime = getCurTime();
            showMessage(getResources().getString(R.string.print_start_time) + startTime);
            Bitmap bitmap =getBmpFromAssets("bmp/pic_2.bmp");
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            bitmap = getBmpFromAssets("bmp/pic_3.bmp");
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            bitmap= getBmpFromAssets("bmp/pic_4.bmp");
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            bitmap=getBmpFromAssets("bmp/pic_5.bmp");
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            bitmap=getBmpFromAssets("bmp/pic_6.bmp");
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            bitmap=getBmpFromAssets("bmp/pic_7.bmp");
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            template.add(new TextUnit("\n\n\n\n"));
            printAddLineFree(template);
            printerDev.addRuiImage(template.getPrintBitmap(), 0);
            printerDev.printRuiQueue(new PrintBitmapListen());
            //this.printerDev.printBmp(0, bitmap.getWidth(), bitmap.getHeight(), bitmap, new PrintBitmapListen());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void finish() {
        super.finish();
        isStop = true;
    }

    private void printText() {
        if (!isStop) {
            printTexter();
        }
    }

    public void printTexter() {
        try {
            printerDev.addRuiImage(getPrintTemp().getPrintBitmap(),0);
            printerDev.printRuiQueue(new PrintTextListener());
            //this.printerDev.printText(new PrintList(), );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public PrintTemplate getPrintTemp(){
        PrintTemplate template = PrintTemplate.getInstance();
        template.clear();
        String startTime = getCurTime();
        // 在打印英文时，textsize = 16.24,32,48时，字母会显示不全
        int fontSize = 47;
        showMessage(getResources().getString(R.string.print_start_time) + startTime);
        template.add(new TextUnit("Print default data"));
        template.add(new TextUnit("Print default data"));
        template.add(new TextUnit("Print default data"));
        template.add(new TextUnit("Print large font", fontSize));
        template.add(new TextUnit("Print large font", fontSize));
        template.add(new TextUnit("Print large font", fontSize));
        template.add((new TextUnit("Print the data in bold", TextUnit.TextSize.NORMAL)).setBold(true));
        template.add((new TextUnit("Print the data in bold", TextUnit.TextSize.NORMAL)).setBold(true));
        template.add((new TextUnit("Print the data in bold", TextUnit.TextSize.NORMAL)).setBold(true));
        template.add((new TextUnit("Print data for left alignment tests", TextUnit.TextSize.NORMAL, Align.LEFT)));
        template.add((new TextUnit("Print data for left alignment tests", TextUnit.TextSize.NORMAL, Align.LEFT)));
        template.add((new TextUnit("Print data for left alignment tests", TextUnit.TextSize.NORMAL, Align.LEFT)));
        template.add((new TextUnit("Print data for center alignment tests", TextUnit.TextSize.NORMAL, Align.CENTER)));
        template.add((new TextUnit("Print data for center alignment tests", TextUnit.TextSize.NORMAL, Align.CENTER)));
        template.add((new TextUnit("Print data for center alignment tests", TextUnit.TextSize.NORMAL, Align.CENTER)));
        template.add((new TextUnit("Print data for right alignment tests", TextUnit.TextSize.NORMAL, Align.RIGHT)));
        template.add((new TextUnit("Print data for right alignment tests", TextUnit.TextSize.NORMAL, Align.RIGHT)));
        template.add((new TextUnit("Print data for right alignment tests", TextUnit.TextSize.NORMAL, Align.RIGHT)));
        template.add((new TextUnit("Print data underline", TextUnit.TextSize.NORMAL, Align.LEFT)).setUnderline(true));
        template.add((new TextUnit("Print data underline", TextUnit.TextSize.NORMAL, Align.LEFT)).setUnderline(true));
        template.add((new TextUnit("Print data underline", TextUnit.TextSize.NORMAL, Align.LEFT)).setUnderline(true));

        template.add((new TextUnit("Print a line Print a line Print a line", TextUnit.TextSize.NORMAL, Align.LEFT)).setWordWrap(true));
        template.add((new TextUnit("Print a line Print a line Print a line", TextUnit.TextSize.NORMAL, Align.LEFT)).setWordWrap(true));
        template.add(new TextUnit("\n\n\n"));
        printAddLineFree(template);
        return template;
    }

    private void printInput(String content) {
        try {
            List<PrintItemObj> lists = new ArrayList<PrintItemObj>();
            lists.add(new PrintItemObj(content));
            printerDev.addRuiText(lists);
            printerDev.printRuiQueue(new AidlPrinterListener.Stub() {
                @Override
                public void onError(int code) throws RemoteException {
                    Message message = new Message();
                    message.what = 1;
                    message.arg1 = 1;
                    message.arg2 = code;
                    mHandler.sendMessage(message);
                }

                @Override
                public void onPrintFinish() throws RemoteException {

                }
            });
            /*printerDev.printText(lists, new AidlPrinterListener.Stub() {
                @Override
                public void onError(int code) throws RemoteException {
                    Message message = new Message();
                    message.what = 1;
                    message.arg1 = 1;
                    message.arg2 = code;
                    mHandler.sendMessage(message);
                }

                @Override
                public void onPrintFinish() throws RemoteException {

                }
            });*/
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void printTicke() {
        if (!isStop) {
            printTickertape();
        }
    }

    private void printSpeed() {
        printSpeedAge();
    }
    /**
     * Simulate printing of tickertape
     */
    private void printSpeedAge() {
        if (printerDev == null) {
            showMessage("connect the print service Failed");
            return;
        }
        Log.v(TAG,"printSpeedAge");
        try {
            String startTime = getCurTime();
            showMessage(getResources().getString(R.string.print_start_time) + startTime);
            PrintTemplate template =PrintTemplate.getInstance();
            template.init(this,null);
            template.clear();
            InputStream is = getAssets().open("bmp/print_speed.bmp");
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            template.add(new TextUnit("\n\n"));
            printAddLineFree(template);
            printerDev.addRuiImage(template.getPrintBitmap(),0);
            printerDev.printRuiQueue(new AidlPrinterListener.Stub() {
                @Override
                public void onError(int i) throws RemoteException {
                    Message message = new Message();
                    message.what = 1;
                    message.arg1 = 1;
                    message.arg2 = i;
                    mHandler.sendMessage(message);
                }

                @Override
                public void onPrintFinish() throws RemoteException {
                    String endTime = getCurTime();
                    showMessage(getResources().getString(R.string.print_end_time) + endTime);
                    if (!isStop && isCycle) {
                        try {
                            autoCuttingPaper();
                            int delayTime = DEFAULT_TIME;
                            try {
                                String time = mPrintLoopDelayTime.getText().toString();
                                delayTime = Integer.parseInt(time);
                            } catch (Exception e) {

                            }
                            Thread.sleep(delayTime * 1000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        printSpeed();
                    }
                }
            });

        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    /**
     * Simulate printing of tickertape
     */
    private void printTickertape() {
        if (printerDev == null) {
            showMessage("connect the print service Failed");
            return;
        }
        final String orderNo = "1234567890123456541";
        Bitmap bitmap = getBmpFromAssets("bmp/pic_3.bmp");
        try {
            PrintTemplate template=PrintTemplate.getInstance();
            template.clear();
            String startTime = getCurTime();
            showMessage(getResources().getString(R.string.print_start_time) + startTime);
            template.add(new ImageUnit(bitmap,bitmap.getWidth(),bitmap.getHeight()));
            template.add(new TextUnit(getResString(R.string.print_title), TextUnit.TextSize.LARGE,Align.CENTER).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_merchantname), TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_merchantno)+"00000000000", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_terminalno)+"100000000", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_operator)+"01", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_cardno)+"6214444******0095  1", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_issno)+"01021000", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_acqno)+"01031000", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_txntype)+getResString(R.string.consume), TextUnit.TextSize.NORMAL-2,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_expdate)+"20/12", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_batchno)+"000001", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_voucherno)+"000033", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_authno)+"000000", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_refno)+"1009000000033", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_datetime)+"2017/10/10 11:11:11", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_amount)+"  100.00", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_tips)+"  1.00", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_total)+"101.00", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));

            Bitmap bitmap1 =CodeUtil.createBarcode(orderNo,350,90);
            template.add(new ImageUnit(bitmap1,bitmap1.getWidth(),bitmap1.getHeight()));
            template.add(new TextUnit(getResString(R.string.print_reference)+"101.00", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit("AID:A000000333010101 TVR:008004600:", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit("ARQC:ABCDEFDGJHHHGA ATC:0020:", TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_signature), TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_acknowledge), TextUnit.TextSize.NORMAL,Align.LEFT).setBold(false));
            template.add(new TextUnit("-----------------------------------------------------------", TextUnit.TextSize.NORMAL-2,Align.CENTER).setBold(false));
            template.add(new TextUnit(getResString(R.string.print_merchantcopy), TextUnit.TextSize.NORMAL,Align.CENTER).setBold(false));
            template.add(new TextUnit("\n\n\n\n"));
            printAddLineFree(template);
            printerDev.addRuiImage(template.getPrintBitmap(),0);
            printerDev.printRuiQueue(new AidlPrinterListener.Stub() {
                @Override
                public void onError(int code) throws RemoteException {
                    Message message = new Message();
                    message.what = 1;
                    message.arg1 = 1;
                    message.arg2 = code;
                    mHandler.sendMessage(message);
                }

                @Override
                public void onPrintFinish() throws RemoteException {
                    String endTime = getCurTime();
                    showMessage(getResources().getString(R.string.print_end_time) + endTime);
                    try {
                        autoCuttingPaper();
                        int delayTime = DEFAULT_TIME;
                        try {
                            String time = mPrintLoopDelayTime.getText().toString();
                            delayTime = Integer.parseInt(time);
                        } catch (Exception e) {

                        }
                        Thread.sleep(delayTime * 1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    if (isCycle && !isStop) {
                        printTicke();
                    }
                }
            });
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
    private void setPrintDensity(int mDensity) {
        try {
            printerDev.setPrinterGray(mDensity);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    class PrintBitmapListen extends AidlPrinterListener.Stub {

        @Override
        public void onError(int code) throws RemoteException {

            Message message = new Message();
            message.what = 1;
            message.arg1 = 1;
            message.arg2 = code;
            mHandler.sendMessage(message);
        }

        @Override
        public void onPrintFinish() throws RemoteException {
            String endTime = getCurTime();
            showMessage(getResources().getString(R.string.print_end_time) + endTime);
            try {
                autoCuttingPaper();
                int delayTime = DEFAULT_TIME;
                try {
                    String time = mPrintLoopDelayTime.getText().toString();
                    delayTime = Integer.parseInt(time);
                } catch (Exception e) {

                }
                Thread.sleep(delayTime * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (!isStop && isCycle) {
              printBitmap();
            }

        }
    }

    class PrintTextListener extends AidlPrinterListener.Stub {

        @Override
        public void onPrintFinish() throws RemoteException {
            String endTime = getCurTime();
            showMessage(getResources().getString(R.string.print_end_time) + endTime);
            if (isCycle) {
                try {
                    autoCuttingPaper();
                    int delayTime = DEFAULT_TIME;
                    try {
                        String time = mPrintLoopDelayTime.getText().toString();
                        delayTime = Integer.parseInt(time);
                    } catch (Exception e) {

                    }
                    Thread.sleep(delayTime * 1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                printText();
            }
        }

        @Override
        public void onError(int code) throws RemoteException {

            Message message = new Message();
            message.what = 1;
            message.arg1 = 1;
            message.arg2 = code;
            mHandler.sendMessage(message);
        }
    }

    private int stringToInt(String str) {
        if (str == null || str.length() <= 0) {
            return 0;
        }

        return Integer.valueOf(str).intValue();
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        isCycle = isChecked;
    }

    class MyCheckChangerListener implements RadioGroup.OnCheckedChangeListener {

        @Override
        public void onCheckedChanged(RadioGroup group, int checkedId) {
            switch (checkedId) {
                case R.id.rb_light:
                    mDensity = 1;
                    break;
                case R.id.rb_medium:
                    mDensity = 3;
                    break;
                case R.id.rb_dark:
                    mDensity = 4;
                    break;
                default:
                    mDensity = 3;
                    break;
            }
        }
    }


    public String getprintErrorInfo(int errorCode) {
        String errorInfo;
        switch (errorCode) {
            case 1:
                errorInfo = getResources().getString(R.string.print_age_error_nopaper) + errorCode;
                break;
            case 2:
                errorInfo = getResources().getString(R.string.print_age_error_hot) + errorCode;
                break;
            case 3:
                errorInfo = getResources().getString(R.string.print_age_error_unknow) + errorCode;
                break;
            case 4:
                errorInfo = getResources().getString(R.string.print_age_error_not_open) + errorCode;
                break;
            case 5:
                errorInfo = getResources().getString(R.string.print_age_error_busy) + errorCode;
                break;
            case 6:
                errorInfo = getResources().getString(R.string.print_age_error_width_overflow) + errorCode;
                break;
            case 7:
                errorInfo = getResources().getString(R.string.print_age_error_bitmap_other) + errorCode;
                break;
            case 8:
                errorInfo = getResources().getString(R.string.print_age_error_barcode) + errorCode;
                break;
            case 9:
                errorInfo = getResources().getString(R.string.print_age_error_illigalargument) + errorCode;
                break;
            case 10:
                errorInfo = getResources().getString(R.string.print_age_error_text_other) + errorCode;
                break;
            case 11:
                errorInfo = getResources().getString(R.string.print_age_error_data_mac) + errorCode;
                break;
            default:
                errorInfo = getResources().getString(R.string.print_age_error_unknow) + errorCode;
                break;
        }
        return errorInfo;
    }

    private String getCurTime() {
        Date date = new Date(System.currentTimeMillis());
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss:SSS");
        String time = format.format(date);
        return time;
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    private void printAddLineFree(PrintTemplate template) {
        if(Build.DISPLAY.contains("Z3909")) {
            template.add(new TextUnit(""));
        }
        if (Build.DISPLAY.contains("6519")){
            template.add(new TextUnit("\n\n\n"));
        }
    }

}
