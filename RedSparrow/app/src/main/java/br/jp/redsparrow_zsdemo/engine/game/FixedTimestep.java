package br.jp.redsparrow_zsdemo.engine.game;

/**
 * Turns irregular display frames into fixed 60 Hz game steps, so the game runs at
 * the same speed on 60, 90 and 120 Hz screens.
 */
public class FixedTimestep {

	public static final int STEPS_PER_SECOND = 60;
	public static final float STEP_SECONDS = 1f / STEPS_PER_SECOND;

	private static final long STEP_NANOS = 1000000000L / STEPS_PER_SECOND;
	/** After a long stall the game slows down rather than simulating a huge burst. */
	private static final int MAX_STEPS = 5;

	private long mLastTime;
	private long mAccumulated;
	private boolean mStarted;

	/** @return how many game steps are due at the given System.nanoTime() */
	public int advance(long now) {
		if (!mStarted) {
			mStarted = true;
			mLastTime = now;
			return 1;
		}

		mAccumulated += Math.max(0, now - mLastTime);
		mLastTime = now;

		int steps = (int) Math.min(mAccumulated / STEP_NANOS, MAX_STEPS);
		mAccumulated -= steps * STEP_NANOS;
		if (mAccumulated > STEP_NANOS) mAccumulated = 0;

		return steps;
	}

	/** How far the display is between the last two steps, from 0 to 1. */
	public float getAlpha() {
		return Math.min(1f, (float) mAccumulated / STEP_NANOS);
	}

	/** Forgets elapsed time, so that a pause isn't simulated afterwards. */
	public void reset() {
		mStarted = false;
		mAccumulated = 0;
	}

}
