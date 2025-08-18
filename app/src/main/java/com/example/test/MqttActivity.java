package com.example.test;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.topwise.cloudpos.aidl.mqtt.AidlMQTT;
import com.topwise.cloudpos.aidl.mqtt.AidlMQTTActionListener;
import com.topwise.cloudpos.aidl.mqtt.AidlMQTTListener;
import com.topwise.cloudpos.aidl.mqtt.MQTTErrorCode;
import com.topwise.cloudpos.aidl.mqtt.MQTTMessage;
import com.topwise.cloudpostest.R;

/**
 * Created by topwise on 18-1-23.
 */

public class MqttActivity extends BaseTestActivity {

    private String TAG = "MqttActivity";
    private AidlMQTT iMQTT;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.setContentView(R.layout.mqtt_test);
        super.onCreate(savedInstanceState);
        iMQTT = DeviceServiceManager.getInstance().getMQTT();
        if(iMQTT == null) {
            Toast.makeText(this, "mqtt is not support", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (iMQTT == null) {
            iMQTT = DeviceServiceManager.getInstance().getMQTT();
        }
    }

    private AidlMQTTListener aidlMQTTConnectListener = new AidlMQTTListener.Stub() {
        @Override
        public void onSuccess() throws RemoteException {
            showMessage("success");
        }

        @Override
        public void onFailure(int errorCode) throws RemoteException {
            showMessage("failure error code : " + errorCode);
        }
    };

    private AidlMQTTActionListener aidlMQTTActionListener = new AidlMQTTActionListener.Stub() {

        @Override
        public void messageArrived(String s, MQTTMessage mqttMessage) throws RemoteException {
            Log.d(TAG,"messageArrived : " + s  + " mqttMessage " + mqttMessage.getPayload());
            showMessage("messageArrived : " + s  + " mqttMessage " + mqttMessage.getPayload());
        }

        @Override
        public void deliveryComplete(MQTTMessage mqttMessage) throws RemoteException {
            Log.d(TAG,"deliveryComplete mqttMessage " + mqttMessage.getMessageId());
            showMessage("deliveryComplete mqttMessage " + mqttMessage.getMessageId());
        }

        @Override
        public void connectionLost(String s) throws RemoteException {
            Log.d(TAG,"connectionLost " + s);
            showMessage("connectionLost " + s);
        }
    };

    public void mqttConnect(View view) throws RemoteException {
        int result = iMQTT.connect(aidlMQTTConnectListener);
        if (!(result == MQTTErrorCode.MQTT_CODE_SUCCESS || result == MQTTErrorCode.MQTT_CODE_ERROR_DUPLICATE_CONNECTED)) {
            showMessage("connect failure error code : " + result);
            return;
        } else {
            showMessage("connect success");
        }
        if (iMQTT != null) {
            iMQTT.setAidlMQTTActionListener(aidlMQTTActionListener);
        }
    }

    public void mqttDisconnect(View view) throws RemoteException {
        boolean result = iMQTT.disconnect();
        if (result) {
            showMessage("disconnect success");
        } else {
            showMessage("disconnect failure");
        }
    }

    public void mqttPublish(View view) {
        AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String topic = et_one.getText().toString();
                String message = et_two.getText().toString();
                if (topic.length() > 0 && message.length() > 0) {
                    MQTTMessage mqttMessage = new MQTTMessage();
                    mqttMessage.setPayload(message);
                    mqttMessage.setQos(1);
                    mqttMessage.setRetained(true);
                    try {
                        int result = iMQTT.publish(topic,mqttMessage);
                        if (result == MQTTErrorCode.MQTT_CODE_SUCCESS) {
                            showMessage("publish success");
                        } else {
                            showMessage("publish failure error code : " + result);
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                } else {
                    showMessage(getString(R.string.input_error));
                }
            }
        });
        et_one.setHint(getString(R.string.input_publish_topic));
        et_two.setHint(getResString(R.string.input_publish_message));
        et_two.setVisibility(View.VISIBLE);
        et_three.setVisibility(View.GONE);
        mBuilder.show();
    }

    public void mqttSubscribe(View view) {
        AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String topic = et_one.getText().toString();
                if (topic.length() > 0 ) {

                    try {
                        int result = iMQTT.subscribe(new String[] {topic},new int[] {1});
                        if (result == MQTTErrorCode.MQTT_CODE_SUCCESS) {
                            showMessage("subscribe success");
                        } else {
                            showMessage("subscribe failure error code : " + result);
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                } else {
                    showMessage(getString(R.string.input_error));
                }
            }
        });
        et_one.setHint(getString(R.string.input_subscribe_topic));
        et_two.setVisibility(View.GONE);
        et_three.setVisibility(View.GONE);
        mBuilder.show();
    }

    public void mqttUnsubscribe(View view) {
        AlertDialog.Builder mBuilder = initDialog(new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String topic = et_one.getText().toString();
                if (topic.length() > 0 ) {

                    try {
                        int result = iMQTT.unsubscribe(new String[] {topic});
                        if (result == MQTTErrorCode.MQTT_CODE_SUCCESS) {
                            showMessage("unsubscribe success");
                        } else {
                            showMessage("unsubscribe failure error code : " + result);
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                } else {
                    showMessage(getString(R.string.input_error));
                }
            }
        });
        et_one.setHint(getString(R.string.input_unsubscribe_topic));
        et_two.setVisibility(View.GONE);
        et_three.setVisibility(View.GONE);
        mBuilder.show();
    }

    private EditText et_one;
    private EditText et_two;
    private EditText et_three;

    private AlertDialog.Builder initDialog(DialogInterface.OnClickListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyDialog);

        View view = getLayoutInflater().inflate(
                R.layout.dialog_cpu_card_layout, null, false);

        et_one = view.findViewById(R.id.et_one);
        et_two = view.findViewById(R.id.et_two);
        et_three = view.findViewById(R.id.et_three);

        builder.setTitle(getString(R.string.system_notes)).setView(view).setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.ok), listener);

        return builder;
    }
}
