package com.example.test;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.topwise.cloudpostest.R;

import java.lang.reflect.Method;

/**
 * Test Demo Mainactivity
 *
 * @author Administrator
 */
public class MainActivity extends BaseActivity {

    private static final String T6M = "6520";
    private ListView operationList;
    private ArrayAdapter<String> adapter;
    private static final String PRO_DEVICE_PRODUCT_ID = "ro.boot.product";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);
        String[] cls = null;
        String[] listItem = null;
        boolean is2606 = "MP35S".equals(getProp(this,PRO_DEVICE_PRODUCT_ID));
        if(Build.DISPLAY.contains("Z1018")) {
            cls = getResources().getStringArray(R.array.activity_list_Z1018_no_sp_default);
            listItem = getResources().getStringArray(R.array.activity_list_Z1018_no_sp_title);
        } else if(isNonFinancialProducts(this)) {
            cls = getResources().getStringArray(R.array.activity_list_no_sp_default);
            listItem = getResources().getStringArray(R.array.activity_list_no_sp_title);
        }  else if(Build.DISPLAY.contains(T6M) || is2606) {
            cls = getResources().getStringArray(R.array.activity_list_no_printer);
            listItem = getResources().getStringArray(R.array.activity_list_no_printer_title);
        } else {
            cls = getResources().getStringArray(R.array.activity_list_default);
            listItem = getResources().getStringArray(R.array.activity_list_default_title);
        }

        operationList = findViewById(R.id.main_list_view);
        adapter = new ArrayAdapter<String>(this, R.layout.show_item2, listItem);
        operationList.setAdapter(adapter);
        final String[] finalCls = cls;
        operationList.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> arg0, View view,
                                    int position, long arg3) {
                Intent intent = new Intent();
                intent.setClassName(MainActivity.this, finalCls[position]);
                startActivity(intent);
            }
        });
    }

    public static boolean isNonFinancialProducts(Context context){
        return getProp(context,"ro.sp.support").equals("false");
    }

    public static String getProp(Context context,String key) {
        String ret;
        try {
            ClassLoader cl = context.getClassLoader();
            @SuppressWarnings("rawtypes")
            Class systemProperties = cl.loadClass("android.os.SystemProperties");
            @SuppressWarnings("rawtypes")
            Class[] paramTypes = new Class[1];
            paramTypes[0] = String.class;
            Method get = systemProperties.getMethod("get", paramTypes);
            //参数
            Object[] params = new Object[1];
            params[0] = key;
            ret = (String) get.invoke(systemProperties, params);
        } catch (IllegalArgumentException iAE) {
            ret = "";
        } catch (Exception e) {
            ret = "";
        }
        return ret;
    }

}
