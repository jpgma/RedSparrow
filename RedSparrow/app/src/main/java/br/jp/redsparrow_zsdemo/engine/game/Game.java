package br.jp.redsparrow_zsdemo.engine.game;

import android.app.Activity;
import android.content.Context;
import br.jp.redsparrow_zsdemo.engine.HUD;
import br.jp.redsparrow_zsdemo.engine.audio.SoundBank;
import br.jp.redsparrow_zsdemo.engine.missions.MissionSystem;
import br.jp.redsparrow_zsdemo.engine.tilemaps.Tilemap;

public abstract class Game {
	
	protected Context mContext;
	protected Activity mActivity;
	protected volatile World mWorld;
	protected Tilemap mTilemap;
	protected ObjectFactory mObjFactory;
	protected HUD mHUD;
	protected GameRenderer mRenderer;
	protected InputHandler mInputHandler;
	protected MissionSystem mMissionSystem;
	protected Camera mCamera;
	protected SoundBank mSoundBank;
	
	public Game(Activity activity) {
		mContext = activity;
		mActivity = activity;
	}
	
	public abstract void create();

	/** Advances the game by one fixed step. */
	public abstract void step();
	/** Draws the current state; alpha is how far the display is between the last two steps. */
	public abstract void render(float alpha);
	public abstract void pause();
	public abstract void resume();
	public abstract void stop();

	public Camera getmCamera() {
		return mCamera;
	}

	public void setmCamera(Camera mCamera) {
		this.mCamera = mCamera;
	}

	public World getWorld() {
		return mWorld;
	}

	public void setWorld(World mWorld) {
		this.mWorld = mWorld;
	}
	
	public ObjectFactory getObjFactory() {
		return mObjFactory;
	}
	
	public void setObjFactory(ObjectFactory mObjFactory) {
		this.mObjFactory = mObjFactory;
	}

	public HUD getHUD() {
		return mHUD;
	}

	public void setHUD(HUD mHUD) {
		this.mHUD = mHUD;
	}

	public GameRenderer getRenderer() {
		return mRenderer;
	}

	public void setRenderer(GameRenderer mRenderer) {
		this.mRenderer = mRenderer;
	}

	public InputHandler getInputHandler() {
		return mInputHandler;
	}

	public void setInputHandler(InputHandler mInputHandler) {
		this.mInputHandler = mInputHandler;
	}

	public Context getContext() {
		return mContext;
	}

	public void setContext(Context context) {
		this.mContext = context;
	}

	public Activity getActivity() {
		return mActivity;
	}

	public void setActivity(Activity activity) {
		this.mActivity = activity;
	}

	public SoundBank getSoundBank() {
		return mSoundBank;
	}

}
