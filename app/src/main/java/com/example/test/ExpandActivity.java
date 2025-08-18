package com.example.test;

import android.os.Bundle;
import android.view.View;

import com.topwise.cloudpos.ExpandFunctionConstant;
import com.topwise.cloudpostest.R;

public class ExpandActivity extends BaseTestActivity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		setContentView(R.layout.expand_activity);
		super.onCreate(savedInstanceState);
	}

	/**
	 * lock statusbar
	 *
	 */
	public void lockStatusbar(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "lockStatusBar");
		bundle.putBoolean("isLock", true);
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

	/**
	 * unlock statusbar
	 *
	 */
	public void unlockStatusbar(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "lockStatusBar");
		bundle.putBoolean("isLock", false);
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

	/**
	 * switch to sim1
	 *
	 */
	public void switchToSim1(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "switchSimCard");
		bundle.putInt("slotId", 0);//slotId=0 is sim1, slotId=1 is sim2
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}


	/**
	 * switch to sim2
	 *
	 */
	public void switchToSim2(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "switchSimCard");
		bundle.putInt("slotId", 1);//slotId=0 is sim1, slotId=1 is sim2
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

	/**
	 * lock sim1
	 *
	 */
	public void lockSim1(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "lockSimCard");
		bundle.putInt("slotId", 0);//slotId=0 is sim1, slotId=1 is sim2
		bundle.putBoolean("isLock", true);
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

	/**
	 * unlock sim1
	 *
	 */
	public void unlockSim1(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "lockSimCard");
		bundle.putInt("slotId", 0);//slotId=0 is sim1, slotId=1 is sim2
		bundle.putBoolean("isLock", false);
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

	/**
	 * lock sim2
	 *
	 */
	public void lockSim2(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "lockSimCard");
		bundle.putInt("slotId", 1);//slotId=0 is sim1, slotId=1 is sim2
		bundle.putBoolean("isLock", true);
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

	/**
	 * unlock sim2
	 *
	 */
	public void unlockSim2(View v) {
		Bundle bundle = new Bundle();
		bundle.putString(ExpandFunctionConstant.Key.FUNCTION_NAME, "lockSimCard");
		bundle.putInt("slotId", 1);//slotId=0 is sim1, slotId=1 is sim2
		bundle.putBoolean("isLock", false);
		DeviceServiceManager.getInstance().expandFunction(bundle);
	}

}
