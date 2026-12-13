package br.jp.redsparrow_zsdemo.game.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import br.jp.redsparrow_zsdemo.R;
import br.jp.redsparrow_zsdemo.engine.audio.MusicPlayer;
import br.jp.redsparrow_zsdemo.engine.game.GameView;
import br.jp.redsparrow_zsdemo.engine.game.ScoreSystem;
import br.jp.redsparrow_zsdemo.game.ReSpGame;
import br.jp.redsparrow_zsdemo.game.ReSpInputHandler;
import br.jp.redsparrow_zsdemo.game.Settings;
import br.jp.redsparrow_zsdemo.game.objecttypes.basicplayer.PlayerGunComponent;
import br.jp.redsparrow_zsdemo.game.ui.ControlsView;
import br.jp.redsparrow_zsdemo.game.ui.HealthBarView;
import br.jp.redsparrow_zsdemo.game.ui.SystemBars;

public class PlayActivity extends Activity implements SensorEventListener {

	private GameView mGameView;
	private ReSpGame game;
	private Settings mSettings;

	private SensorManager mSensorManager;
	private Sensor mSensorAccelerometer;

	private ControlsView mControls;
	private View mHud;
	private HealthBarView mHealthBar;
	private Button mUpgradeButton;
	private TextView mKillPoints;
	private View mPauseMenu;

	private View mGameOverScreen;
	private EditText mNameIn;
	private Button mSaveButton;
	private MusicPlayer mGameOverMusic;

	private boolean mPaused;
	private boolean mGameOver;
	private boolean mScoreSaved;
	private long mKills;

	private int upgrades = 2;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_play);
		getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

		mGameView = findViewById(R.id.gameView);
		mControls = findViewById(R.id.controls);
		mHud = findViewById(R.id.hud);
		mHealthBar = findViewById(R.id.healthBar);
		mUpgradeButton = findViewById(R.id.upgradeButton);
		mKillPoints = findViewById(R.id.killPoints);
		mPauseMenu = findViewById(R.id.pauseMenu);
		mGameOverScreen = findViewById(R.id.gameOverScreen);
		mNameIn = findViewById(R.id.nomeEditText);
		mSaveButton = findViewById(R.id.saveButton);

		SystemBars.hide(this);
		SystemBars.keepClear(findViewById(android.R.id.content), mHud, mPauseMenu, mGameOverScreen);

		mSettings = new Settings(this);
		mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
		if (!mSettings.useSticks()) {
			mSensorAccelerometer = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
		}

		game = new ReSpGame(this);
		mControls.setup(input(), mSettings.useSticks());
		mGameView.setRenderer(game.getRenderer());

		findViewById(R.id.pauseButton).setOnClickListener(v -> pauseGame());
		findViewById(R.id.resumeButton).setOnClickListener(v -> resumeGame());
		findViewById(R.id.quitButton).setOnClickListener(v -> finish());
		View recalibrate = findViewById(R.id.recalibrateButton);
		if (mSettings.useSticks()) recalibrate.setVisibility(View.GONE);
		recalibrate.setOnClickListener(v -> {
			input().calibrateTilt();
			mCalibratedInPause = true;
			Toast.makeText(this, R.string.recalibrated, Toast.LENGTH_SHORT).show();
		});
		mUpgradeButton.setOnClickListener(v -> claimUpgrade());

		mSaveButton.setOnClickListener(v -> saveScore());
		findViewById(R.id.playAgainButton).setOnClickListener(v -> {
			saveScore();
			startActivity(new Intent(this, PlayActivity.class));
			finish();
		});
		findViewById(R.id.menuButton).setOnClickListener(v -> leaveGameOver());

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
					OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::goBack);
		}
	}

	private ReSpInputHandler input() {
		return (ReSpInputHandler) game.getInputHandler();
	}

	//------PAUSA--------------

	/** A position the player chose on purpose isn't replaced when the game resumes. */
	private boolean mCalibratedInPause;

	private void pauseGame() {
		if (mPaused || mGameOver) return;
		mPaused = true;
		mCalibratedInPause = false;
		game.pause();
		mControls.releaseAll();
		mHud.setVisibility(View.GONE);
		mPauseMenu.setVisibility(View.VISIBLE);
	}

	private void resumeGame() {
		if (!mPaused) return;
		mPaused = false;
		mPauseMenu.setVisibility(View.GONE);
		mHud.setVisibility(View.VISIBLE);
		if (!mCalibratedInPause) input().calibrateTilt();
		game.resume();
	}

	private void goBack() {
		if (mGameOver) leaveGameOver();
		else if (mPaused) resumeGame();
		else pauseGame();
	}

	/** Only called before Android 13; newer versions use the callback registered in onCreate. */
	@SuppressLint("GestureBackNavigation")
	@SuppressWarnings("deprecation")
	@Override
	public void onBackPressed() {
		goBack();
	}

	//------CHAMADOS PELO JOGO (thread do OpenGL)------

	public void showUpgrade() {
		runOnUiThread(() -> {
			mUpgradeButton.setText(getString(R.string.upgrade, upgrades - 1));
			mUpgradeButton.setVisibility(View.VISIBLE);
		});
	}

	public void setPoints(final int points) {
		runOnUiThread(() -> {
			mKillPoints.setText(String.valueOf(points));
			mKillPoints.setContentDescription(getString(R.string.points, points));
		});
	}

	public void setHealth(final int health) {
		runOnUiThread(() -> mHealthBar.setHealth(health));
	}

	public void gameOver(final int points) {
		runOnUiThread(() -> {
			if (mGameOver || isDestroyed()) return;
			mGameOver = true;
			mPaused = false;
			mKills = points / 10;

			mControls.releaseAll();
			mHud.setVisibility(View.GONE);
			mPauseMenu.setVisibility(View.GONE);

			mNameIn.setText(mSettings.getPlayerName());
			((TextView) findViewById(R.id.gameOverKillPoints)).setText(String.valueOf(mKills));
			mGameOverScreen.setVisibility(View.VISIBLE);

			mGameOverMusic = new MusicPlayer(this, R.raw.what_a_shame, false);
			if (hasWindowFocus()) mGameOverMusic.play(1);
		});
	}

	//------MELHORIAS--------------

	private void claimUpgrade() {
		final String bullet = "BasicProjectile" + upgrades;
		upgrades++;
		mGameView.queueEvent(() -> ((PlayerGunComponent) game.getWorld().getPlayer()
				.getUpdatableComponent("Gun")).addBulletType(bullet));
		mUpgradeButton.setVisibility(View.GONE);
	}

	//------FIM DE JOGO--------------

	private void saveScore() {
		if (!mGameOver || mScoreSaved) return;
		mScoreSaved = true;

		String name = mNameIn.getText().toString().trim();
		mSettings.setPlayerName(name);
		new ScoreSystem(this).addScore(name.isEmpty() ? getString(R.string.anonymous) : name, mKills);

		mNameIn.setEnabled(false);
		mSaveButton.setEnabled(false);
		mSaveButton.setText(R.string.score_saved);
	}

	private void leaveGameOver() {
		saveScore();
		finish();
	}

	//------CICLO DE VIDA--------------

	@Override
	protected void onResume() {
		super.onResume();
		mGameView.onResume();
		if (mSensorAccelerometer != null) {
			mSensorManager.registerListener(this, mSensorAccelerometer, SensorManager.SENSOR_DELAY_GAME);
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		pauseGame();
		if (mGameOverMusic != null) mGameOverMusic.pause();
		mGameView.onPause();
		mSensorManager.unregisterListener(this);
	}

	@Override
	protected void onStop() {
		super.onStop();
		// The system may never bring us back, and the score shouldn't go with it
		saveScore();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (mGameOverMusic != null) mGameOverMusic.release();
		game.release();
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (hasFocus) SystemBars.hide(this);
	}

	@Override
	public void onSensorChanged(SensorEvent event) {
		game.getInputHandler().handleSensorChange(event.values);
	}

	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {}

}
