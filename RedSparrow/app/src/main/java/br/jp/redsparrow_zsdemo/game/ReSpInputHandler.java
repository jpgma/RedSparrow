package br.jp.redsparrow_zsdemo.game;

import android.content.Context;
import android.os.VibrationEffect;
import android.os.Vibrator;

import java.util.concurrent.atomic.AtomicBoolean;

import br.jp.redsparrow_zsdemo.engine.Vector2f;
import br.jp.redsparrow_zsdemo.engine.components.GunComponent;
import br.jp.redsparrow_zsdemo.engine.game.Game;
import br.jp.redsparrow_zsdemo.engine.game.InputHandler;
import br.jp.redsparrow_zsdemo.game.input.TiltControl;
import br.jp.redsparrow_zsdemo.game.objecttypes.basicplayer.PlayerPhysicsComponent;

/**
 * Holds what the player is asking for. The UI thread writes it as events come in and the
 * game reads it once per step.
 */
public class ReSpInputHandler extends InputHandler {

	private static final float THRUST_SCALE = 1 / 500f;
	/** Full stick deflection pushes as hard as tilting the phone by about 45 degrees. */
	private static final float STICK_THRUST = 7f;

	private static final int TAP_VIBRATION = 90;
	private static final int REPEAT_VIBRATION = 15;

	private final Vibrator mVibrator;
	private final TiltControl mTilt = new TiltControl();

	private volatile boolean mSticks;
	private volatile float mStickX, mStickY;

	private volatile float mAimX = 0, mAimY = 1;
	private volatile boolean mFiring;
	private final AtomicBoolean mTapped = new AtomicBoolean();
	private int mCooldown;

	public ReSpInputHandler(Game game) {
		super(game);
		mVibrator = (Vibrator) game.getContext().getSystemService(Context.VIBRATOR_SERVICE);
	}

	@Override
	public void loop(Game game, float[] projectionMatrix) {
		Vector2f thrust = mSticks
				? new Vector2f(mStickX * STICK_THRUST, mStickY * STICK_THRUST)
				: new Vector2f(mTilt.getThrustX(), mTilt.getThrustY());
		((PlayerPhysicsComponent) game.getWorld().getPlayer().getUpdatableComponent("Physics"))
				.move(thrust.mult(THRUST_SCALE));

		if (mCooldown > 0) mCooldown--;
		// Every tap fires, however quick; holding repeats at a fixed rate
		if (mTapped.getAndSet(false)) shoot(game, TAP_VIBRATION);
		else if (mFiring && mCooldown == 0) shoot(game, REPEAT_VIBRATION);
	}

	private void shoot(Game game, int vibration) {
		mCooldown = Balance.AUTO_FIRE_STEPS;
		vibrate(vibration);
		((GunComponent) game.getWorld().getPlayer().getUpdatableComponent("Gun"))
				.shoot(new Vector2f(mAimX, mAimY));
	}

	public void setSticks(boolean sticks) {
		mSticks = sticks;
	}

	/** @param x @param y from -1 to 1, y pointing up */
	public void setStick(float x, float y) {
		mStickX = x;
		mStickY = y;
	}

	/** Only the direction matters. */
	public void aim(float x, float y) {
		if (x == 0 && y == 0) return;
		mAimX = x;
		mAimY = y;
	}

	public void startFiring() {
		mTapped.set(true);
		mFiring = true;
	}

	public void stopFiring() {
		mFiring = false;
	}

	public void calibrateTilt() {
		mTilt.calibrate();
	}

	@Override
	public void handleSensorChange(float[] values) {
		mTilt.onReading(values[0], values[1], values[2]);
	}

	public void vibrate(int milliseconds) {
		if (mVibrator != null && mVibrator.hasVibrator()) {
			mVibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
		}
	}

}
