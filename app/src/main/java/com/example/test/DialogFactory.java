package com.example.test;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

import com.topwise.cloudpostest.R;

public class DialogFactory {
	/**
	 * 方法描述：创建toast提示框
	 * @createtor：Administrator
	 * @date:2013-7-4 上午2:47:21
	 * @param ac
	 * @param tips
	 * @param flag
	 * @param time
	 * @return
	 */
	public static Toast createToast(Activity ac, String tips, String flag,
			int time) {
		Toast toast = new Toast(ac);
		TextView text = new TextView(ac);
		text.setGravity(Gravity.CENTER);
		text.setText(tips);
		text.setPadding(10, 3, 10, 3);
		text.setBackgroundResource(R.drawable.toast);
		if ("error".equals(flag)) {
			text.setTextColor(Color.WHITE);
		} else {
			text.setTextColor(Color.WHITE);
		}

		text.setTextSize(25);
		toast.setView(text);
		toast.setDuration(time);
		return toast;
	}
	/**
	 * 方法描述：显示提示框
	 * @createtor：Administrator
	 * @date:2013-7-4 上午2:55:18
	 * @param ac
	 * @param tips
	 */
	public static void showTips(Activity ac,String tips){
		Toast toast = createToast(ac,tips,"",3);
		toast.show();
	}

	public static Toast createToast(Context mContext, String tips, String flag,
			int time) {
		Toast toast = new Toast(mContext);
		TextView text = new TextView(mContext);
		text.setGravity(Gravity.CENTER);
		text.setText(tips);
		text.setPadding(10, 3, 10, 3);
		text.setBackgroundResource(R.drawable.toast);
		if ("error".equals(flag)) {
			text.setTextColor(Color.WHITE);
		} else {
			text.setTextColor(Color.WHITE);
		}

		text.setTextSize(25);
		toast.setView(text);
		toast.setDuration(time);
		return toast;
	}

	public static void showTips(Context mContext,String tips){
		Toast toast = createToast(mContext,tips,"",3);
		toast.show();
	}	
	
	/**
	 * 显示文本提示对话框
	 * 
	 * @param context
	 *            Context实例
	 * @param msg
	 *            提示信息
	 * @return Dialog
	 */
	@SuppressLint("NewApi")
	public static AlertDialog showAlertDialog(Context context, String msg) {
		final Activity activity = (Activity) context;
		AlertDialog.Builder build = new AlertDialog.Builder(activity,
				android.R.style.Theme_DeviceDefault_Light_Panel);
		build.setTitle("提示");
		build.setMessage(msg);
		build.setPositiveButton("确定",
				new android.content.DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						dialog.dismiss();
					}
				});
		AlertDialog dialog = build.create();
		dialog.setCancelable(false);
		dialog.show();
		return dialog;
	}
	
	/**
	 * 对话框显示并退出
	 * @author: Xizhao Yan
	 * @date:2014-4-3 下午3:45:17
	 * @param activity
	 * @param msg
	 * @return
	 */
	@SuppressLint("NewApi")
	public static AlertDialog showAlertDialogAndExit(final Activity activity, String msg) {
		AlertDialog.Builder build = new AlertDialog.Builder(activity,
				android.R.style.Theme_DeviceDefault_Light_Panel);
		build.setTitle("提示");
		build.setMessage(msg);
		build.setPositiveButton("确定",
				new android.content.DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						dialog.dismiss();
						activity.finish();
					}
				});
		AlertDialog dialog = build.create();
		dialog.setCancelable(false);
		dialog.show();
		return dialog;
	}
	
}
