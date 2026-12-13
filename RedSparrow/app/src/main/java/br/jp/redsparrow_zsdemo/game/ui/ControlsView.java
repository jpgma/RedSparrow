package br.jp.redsparrow_zsdemo.game.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import br.jp.redsparrow_zsdemo.game.ReSpInputHandler;

/**
 * Transparent layer over the game that receives touches.
 *
 * With tilt controls, touching shoots from the ship (always at the centre) towards where
 * the finger is. With sticks, the left half of the screen steers and the right half shoots; each
 * stick appears wherever the thumb lands.
 */
public class ControlsView extends View {

	private static final int NONE = -1;
	private static final float RADIUS_DP = 56;
	private static final float AIM_DEAD_ZONE = 0.25f;

	private final float mRadius;
	private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

	private ReSpInputHandler mInput;
	private boolean mSticks;

	private final Stick mMove = new Stick();
	private final Stick mAim = new Stick();

	private static class Stick {
		int pointer = NONE;
		float originX, originY, x, y;

		void press(int pointer, float x, float y) {
			this.pointer = pointer;
			originX = this.x = x;
			originY = this.y = y;
		}
	}

	public ControlsView(Context context, AttributeSet attrs) {
		super(context, attrs);
		mRadius = RADIUS_DP * getResources().getDisplayMetrics().density;
		mPaint.setStrokeWidth(2 * getResources().getDisplayMetrics().density);
	}

	public void setup(ReSpInputHandler input, boolean sticks) {
		mInput = input;
		mSticks = sticks;
		input.setSticks(sticks);
		invalidate();
	}

	/** Lets go of everything, for when the game is paused under the player's fingers. */
	public void releaseAll() {
		mMove.pointer = mAim.pointer = NONE;
		if (mInput != null) {
			mInput.setStick(0, 0);
			mInput.stopFiring();
		}
		invalidate();
	}

	@SuppressLint("ClickableViewAccessibility") // it's a joystick: there is no click to perform
	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if (mInput == null) return false;

		int index = event.getActionIndex();
		switch (event.getActionMasked()) {
			case MotionEvent.ACTION_DOWN:
			case MotionEvent.ACTION_POINTER_DOWN:
				press(event.getPointerId(index), event.getX(index), event.getY(index));
				break;
			case MotionEvent.ACTION_MOVE:
				for (int i = 0; i < event.getPointerCount(); i++) {
					move(event.getPointerId(i), event.getX(i), event.getY(i));
				}
				break;
			case MotionEvent.ACTION_UP:
			case MotionEvent.ACTION_POINTER_UP:
				release(event.getPointerId(index));
				break;
			case MotionEvent.ACTION_CANCEL:
				releaseAll();
				break;
		}
		if (mSticks) invalidate();
		return true;
	}

	private void press(int pointer, float x, float y) {
		if (mSticks && x < getWidth() / 2f) {
			if (mMove.pointer == NONE) mMove.press(pointer, x, y);
		} else if (mSticks) {
			if (mAim.pointer != NONE) return;
			mAim.press(pointer, x, y);
			mInput.startFiring();
		} else {
			// The newest finger aims
			mAim.press(pointer, x, y);
			aimAtFinger(x, y);
			mInput.startFiring();
		}
	}

	private void move(int pointer, float x, float y) {
		if (pointer == mMove.pointer) {
			mMove.x = x;
			mMove.y = y;
			float dx = (x - mMove.originX) / mRadius;
			float dy = (mMove.originY - y) / mRadius;
			float length = Math.max(1, (float) Math.hypot(dx, dy));
			mInput.setStick(dx / length, dy / length);
		} else if (pointer == mAim.pointer) {
			mAim.x = x;
			mAim.y = y;
			if (mSticks) {
				float dx = x - mAim.originX, dy = mAim.originY - y;
				if (Math.hypot(dx, dy) > mRadius * AIM_DEAD_ZONE) mInput.aim(dx, dy);
			} else {
				aimAtFinger(x, y);
			}
		}
	}

	private void release(int pointer) {
		if (pointer == mMove.pointer) {
			mMove.pointer = NONE;
			mInput.setStick(0, 0);
		} else if (pointer == mAim.pointer) {
			mAim.pointer = NONE;
			mInput.stopFiring();
		}
	}

	private void aimAtFinger(float x, float y) {
		// Each axis goes from -1 to 1 whatever the screen shape, as in the original game. On a
		// tall screen shots therefore fly a bit flatter than a straight line to the finger.
		mInput.aim(x / getWidth() * 2 - 1, 1 - y / getHeight() * 2);
	}

	@Override
	protected void onDraw(Canvas canvas) {
		if (!mSticks) return;
		draw(canvas, mMove, getWidth() * 0.22f);
		draw(canvas, mAim, getWidth() * 0.78f);
	}

	private void draw(Canvas canvas, Stick stick, float restX) {
		boolean held = stick.pointer != NONE;
		float originX = held ? stick.originX : restX;
		float originY = held ? stick.originY : getHeight() * 0.8f;

		mPaint.setStyle(Paint.Style.STROKE);
		mPaint.setColor(Color.argb(held ? 120 : 50, 255, 255, 255));
		canvas.drawCircle(originX, originY, mRadius, mPaint);

		float dx = held ? stick.x - originX : 0;
		float dy = held ? stick.y - originY : 0;
		float scale = Math.max(1, (float) Math.hypot(dx, dy) / mRadius);
		mPaint.setStyle(Paint.Style.FILL);
		mPaint.setColor(Color.argb(held ? 150 : 60, 255, 0, 0));
		canvas.drawCircle(originX + dx / scale, originY + dy / scale, mRadius * 0.4f, mPaint);
	}

}
