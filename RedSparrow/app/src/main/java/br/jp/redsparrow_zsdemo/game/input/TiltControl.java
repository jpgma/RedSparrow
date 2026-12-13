package br.jp.redsparrow_zsdemo.game.input;

/**
 * Turns accelerometer readings into thrust, relative to however the phone was being
 * held when calibrated. Calibrated flat on a table it behaves like the original game.
 */
public class TiltControl {

	private boolean mCalibrated;
	private float mNeutralX;
	private double mNeutralPitch;

	private float mThrustX, mThrustY;

	/** The next reading becomes the neutral position. */
	public synchronized void calibrate() {
		mCalibrated = false;
		mThrustX = mThrustY = 0;
	}

	/** @param x @param y @param z acceleration in m/s2, as reported by the sensor */
	public synchronized void onReading(float x, float y, float z) {
		double pitch = Math.atan2(y, z);
		if (!mCalibrated) {
			mCalibrated = true;
			mNeutralX = x;
			mNeutralPitch = pitch;
		}

		// Pitch is measured as an angle so that forwards and backwards respond the same
		// even when the neutral position is close to upright
		double tilt = Math.IEEEremainder(pitch - mNeutralPitch, 2 * Math.PI);
		tilt = Math.max(-Math.PI / 2, Math.min(Math.PI / 2, tilt));

		mThrustX = mNeutralX - x;
		mThrustY = (float) (-Math.sin(tilt) * Math.sqrt(y * y + z * z));
	}

	public synchronized float getThrustX() {
		return mThrustX;
	}

	public synchronized float getThrustY() {
		return mThrustY;
	}

}
