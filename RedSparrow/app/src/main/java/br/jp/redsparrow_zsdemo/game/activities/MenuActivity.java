package br.jp.redsparrow_zsdemo.game.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import br.jp.redsparrow_zsdemo.R;
import br.jp.redsparrow_zsdemo.engine.game.GameView;
import br.jp.redsparrow_zsdemo.game.ReSpMenuRenderer;
import br.jp.redsparrow_zsdemo.game.Settings;
import br.jp.redsparrow_zsdemo.game.ui.SystemBars;

public class MenuActivity extends Activity {

	private GameView mView;
	private AnimationDrawable mSplashAnim;
	private Settings mSettings;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_menu);
		SystemBars.hide(this);
		SystemBars.keepClear(findViewById(android.R.id.content), findViewById(R.id.menuLayout));

		mView = findViewById(R.id.gameView);
		mView.setRenderer(new ReSpMenuRenderer(this));

		mSplashAnim = (AnimationDrawable) ((ImageView) findViewById(R.id.splash)).getDrawable();

		findViewById(R.id.playButton).setOnClickListener(
				v -> startActivity(new Intent(this, PlayActivity.class)));
		findViewById(R.id.scoresButton).setOnClickListener(
				v -> startActivity(new Intent(this, HighScoresActivity.class)));

		mSettings = new Settings(this);
		Button controls = findViewById(R.id.controlsButton);
		controls.setOnClickListener(v -> {
			mSettings.setUseSticks(!mSettings.useSticks());
			showControls();
		});
		// Without an accelerometer there is nothing to choose
		if (!mSettings.hasAccelerometer()) controls.setVisibility(View.GONE);
		showControls();
	}

	private void showControls() {
		boolean sticks = mSettings.useSticks();
		((Button) findViewById(R.id.controlsButton)).setText(
				sticks ? R.string.controls_sticks : R.string.controls_tilt);
		((TextView) findViewById(R.id.controlsHint)).setText(
				sticks ? R.string.controls_sticks_hint : R.string.controls_tilt_hint);
	}

	@Override
	protected void onResume() {
		super.onResume();
		mView.onResume();
	}

	@Override
	protected void onPause() {
		super.onPause();
		mView.onPause();
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (hasFocus) {
			SystemBars.hide(this);
			mSplashAnim.start();
		}
	}

}
