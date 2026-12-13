package br.jp.redsparrow_zsdemo.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorManager;

/** What the player chose, remembered between games. */
public class Settings {

	private static final String STICKS = "sticks";
	private static final String PLAYER_NAME = "player_name";

	private final SharedPreferences mPrefs;
	private final boolean mHasAccelerometer;

	public Settings(Context context) {
		mPrefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
		SensorManager sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
		mHasAccelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null;
	}

	public boolean hasAccelerometer() {
		return mHasAccelerometer;
	}

	public boolean useSticks() {
		return !mHasAccelerometer || mPrefs.getBoolean(STICKS, false);
	}

	public void setUseSticks(boolean sticks) {
		mPrefs.edit().putBoolean(STICKS, sticks).apply();
	}

	public String getPlayerName() {
		return mPrefs.getString(PLAYER_NAME, "");
	}

	public void setPlayerName(String name) {
		mPrefs.edit().putString(PLAYER_NAME, name).apply();
	}

}
