package br.jp.redsparrow_zsdemo.game;

import java.util.Random;

import android.app.Activity;
import android.opengl.Matrix;
import br.jp.redsparrow_zsdemo.R;
import br.jp.redsparrow_zsdemo.engine.GameObject;
import br.jp.redsparrow_zsdemo.engine.audio.SoundBank;
import br.jp.redsparrow_zsdemo.engine.game.Game;
import br.jp.redsparrow_zsdemo.engine.game.World;
import br.jp.redsparrow_zsdemo.engine.missions.MissionSequence;
import br.jp.redsparrow_zsdemo.engine.missions.MissionSystem;
import br.jp.redsparrow_zsdemo.game.missions.TestMission;

public class ReSpGame extends Game {

	private static final int BG_SPACING = 100;

	private final Random random = new Random();
	private GameObject mBackground;
	private volatile boolean mPauseRequested;

	public ReSpGame(Activity activity) {
		super(activity);

		mRenderer = new ReSpGameRenderer(this);
		mInputHandler = new ReSpInputHandler(this);
		//Nunca iniciado: fica aqui ate existirem missoes de verdade
		mMissionSystem = new MissionSystem(this, new MissionSequence(new TestMission()));
		mObjFactory = new ReSpObjectFactory(this);
		mSoundBank = new SoundBank(activity, R.raw.test_shot_hit, R.raw.test_explosion);
	}

	@Override
	public void create() {

		World world = new World(mContext, this);
		mWorld = world;
		world.setPlayer(mObjFactory.create("BasicPlayer", 1f, -1f));

		mBackground = mObjFactory.create("BG1", 0, 0);

		mCamera = new ReSpCamera(this);

		int qd = 1; int qd2 = 1;
		for (int i = 0; i < 10; i++) {
			world.addObject(mObjFactory
					.create("BasicEnemy1", (qd * random.nextFloat() * random.nextInt(10)) + 10*qd,
							(qd2 * random.nextFloat() * random.nextInt(10)) + 10*qd2));
			if(i%2==0) qd *= -1;
			else qd2 *= -1;
		}

		world.addObject(mObjFactory.create("Spawnpoint", 10, 10));

		if(mPauseRequested) world.pause();
	}

	@Override
	public void step() {
		if(!mWorld.isPaused()) mInputHandler.loop(this, null);
		mWorld.step(this);
	}

	@Override
	public void render(float alpha) {
		GameObject player = mWorld.getPlayer();
		player.interpolate(alpha);
		((ReSpCamera) mCamera).follow(player);

		float[] viewProjMatrix = mRenderer.viewProjectionMatrix;

		//Duas camadas de estrelas, em profundidades diferentes
		renderBackground(player, viewProjMatrix);
		Matrix.translateM(viewProjMatrix, 0, 0, 0, 25);
		renderBackground(player, viewProjMatrix);
		Matrix.translateM(viewProjMatrix, 0, 0, 0, 20);

		mWorld.render(this, viewProjMatrix, alpha);
	}

	/** Repeats the starfield around the player, so it never runs out however far they fly. */
	private void renderBackground(GameObject player, float[] viewProjMatrix) {
		int centerX = Math.round(player.getRenderX() / BG_SPACING) * BG_SPACING;
		int centerY = Math.round(player.getRenderY() / BG_SPACING) * BG_SPACING;

		for (int x = -2; x <= 2; x++) {
			for (int y = -2; y <= 2; y++) {
				mBackground.setX(centerX + x * BG_SPACING);
				mBackground.setY(centerY + y * BG_SPACING);
				mBackground.interpolate(1);
				mBackground.render(viewProjMatrix);
			}
		}
	}

	@Override
	public void pause() {
		mPauseRequested = true;
		if(mWorld != null) mWorld.pause();
	}

	@Override
	public void resume() {
		mPauseRequested = false;
		if(mWorld != null) mWorld.resume();
	}

	@Override
	public void stop() {
		if(mWorld != null) mWorld.stop();
	}

	/** Frees the audio; the game can't be used afterwards. */
	public void release() {
		if(mWorld != null) mWorld.release();
		mSoundBank.release();
	}

}
