package br.jp.redsparrow_zsdemo.game;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import android.opengl.GLES20;
import android.opengl.Matrix;
import br.jp.redsparrow_zsdemo.engine.game.FixedTimestep;
import br.jp.redsparrow_zsdemo.engine.game.Game;
import br.jp.redsparrow_zsdemo.engine.game.GameRenderer;

public class ReSpGameRenderer extends GameRenderer {

	private final FixedTimestep mTimestep = new FixedTimestep();

	public ReSpGameRenderer(Game game) {
		super(game);
	}

	@Override
	public void onSurfaceCreated(GL10 glUnused, EGLConfig config) {
		super.onSurfaceCreated(glUnused, config);

		GLES20.glClearColor(0, 0, 0, 1);
		GLES20.glDisable(GLES20.GL_DEPTH_TEST);
		GLES20.glEnable(GLES20.GL_BLEND);
		GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);

		//The surface is also recreated when the app comes back, and the game must survive that
		if (game.getWorld() == null) game.create();
		mTimestep.reset();
	}

	@Override
	public void onSurfaceChanged(GL10 gl, int width, int height) {
		mScreenWidth = width;
		mScreenHeight = height;

		GLES20.glViewport(0, 0, width, height);

		//criando e ajustando matriz de projecao em perspectiva
		Matrix.perspectiveM(projectionMatrix, 0, 90, (float) width / (float) height, 1, 100);
	}

	@Override
	public void onDrawFrame(GL10 gl) {
		super.onDrawFrame(gl);

		int steps = mTimestep.advance(System.nanoTime());
		for (int i = 0; i < steps; i++) game.step();

		game.render(mTimestep.getAlpha());
	}

}
