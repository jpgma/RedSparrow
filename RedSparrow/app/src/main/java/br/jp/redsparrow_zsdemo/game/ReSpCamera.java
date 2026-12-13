package br.jp.redsparrow_zsdemo.game;

import android.opengl.Matrix;
import br.jp.redsparrow_zsdemo.engine.GameObject;
import br.jp.redsparrow_zsdemo.engine.game.Camera;
import br.jp.redsparrow_zsdemo.engine.game.Game;
import br.jp.redsparrow_zsdemo.engine.game.GameRenderer;

public class ReSpCamera extends Camera {

	public ReSpCamera(Game game) {
		super(game, game.getWorld().getPlayer().getX(), game.getWorld().getPlayer().getY(), 57);
	}

	/** Centres the view on where the player is being drawn. */
	public void follow(GameObject player) {
		mFollowX = player.getRenderX();
		mFollowY = player.getRenderY();

		GameRenderer renderer = game.getRenderer();
		Matrix.setLookAtM(renderer.viewMatrix, 0,
				mFollowX, mFollowY, mDistY,
				mFollowX, mFollowY, 0f,
				0, 1, 0);
		Matrix.multiplyMM(renderer.viewProjectionMatrix, 0,
				renderer.projectionMatrix, 0, renderer.viewMatrix, 0);
	}

}
