package br.jp.redsparrow_zsdemo.game.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import br.jp.redsparrow_zsdemo.R;
import br.jp.redsparrow_zsdemo.game.Balance;

/** One mark per health point; lost ones are dimmed. */
public class HealthBarView extends View {

	private static final float MARK_DP = 18;
	private static final float GAP_DP = 4;

	private final Bitmap mMark;
	private final Paint mPaint = new Paint(); // unfiltered, to keep the pixels sharp
	private final RectF mRect = new RectF();
	private final float mMarkSize, mGap;
	private int mHealth;

	public HealthBarView(Context context, AttributeSet attrs) {
		super(context, attrs);
		float density = getResources().getDisplayMetrics().density;
		mMarkSize = MARK_DP * density;
		mGap = GAP_DP * density;

		BitmapFactory.Options options = new BitmapFactory.Options();
		options.inScaled = false;
		mMark = BitmapFactory.decodeResource(getResources(), R.drawable.life_gauge_test, options);
		setHealth(Balance.PLAYER_HEALTH);
	}

	public void setHealth(int health) {
		mHealth = Math.max(0, health);
		setContentDescription(getResources().getString(R.string.health, mHealth, Balance.PLAYER_HEALTH));
		invalidate();
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		float width = Balance.PLAYER_HEALTH * (mMarkSize + mGap) - mGap;
		setMeasuredDimension(resolveSize(Math.round(width), widthMeasureSpec),
				resolveSize(Math.round(mMarkSize), heightMeasureSpec));
	}

	@Override
	protected void onDraw(Canvas canvas) {
		for (int i = 0; i < Balance.PLAYER_HEALTH; i++) {
			float x = i * (mMarkSize + mGap);
			mRect.set(x, 0, x + mMarkSize, mMarkSize);
			mPaint.setAlpha(i < mHealth ? 255 : 60);
			canvas.drawBitmap(mMark, null, mRect, mPaint);
		}
	}

}
