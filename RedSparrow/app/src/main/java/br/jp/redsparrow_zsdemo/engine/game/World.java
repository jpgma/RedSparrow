package br.jp.redsparrow_zsdemo.engine.game;

import java.util.ArrayList;

import android.content.Context;
import android.graphics.RectF;
import android.util.Log;
import br.jp.redsparrow_zsdemo.R;
import br.jp.redsparrow_zsdemo.engine.GameObject;
import br.jp.redsparrow_zsdemo.engine.Quadtree;
import br.jp.redsparrow_zsdemo.engine.Vector2f;
import br.jp.redsparrow_zsdemo.engine.audio.MusicPlayer;
import br.jp.redsparrow_zsdemo.engine.components.PhysicsComponent;
import br.jp.redsparrow_zsdemo.engine.messages.Message;
import br.jp.redsparrow_zsdemo.engine.particles.ParticleSystem;
import br.jp.redsparrow_zsdemo.engine.physics.AABB;
import br.jp.redsparrow_zsdemo.engine.physics.Collision;
import br.jp.redsparrow_zsdemo.engine.util.LogConfig;
import br.jp.redsparrow_zsdemo.game.activities.PlayActivity;
import br.jp.redsparrow_zsdemo.game.objecttypes.basicplayer.PlayerStatsComponent;

public class World extends GameSystem{

	private final String TAG = "World";
	private volatile boolean isRunning;
	private volatile boolean isPaused;

	private GameObject mPlayer;
	private ArrayList<GameObject> mGameObjects;
	private ArrayList<GameObject> mToRemove;
	private int mNextObjID;

	private ArrayList<GameObject> mToCheck;
	private Quadtree mQuadTree;

	private AABB mUpdatingBounds;
	private AABB mRenderingBounds;

	private static final float BGM_VOLUME = 0.1f;
	private static final float BGM_FADE_PER_STEP = 0.001f;
	private final MusicPlayer mBgm;
	private boolean mGameOver;

	private ParticleSystem mBottomParticleSystem;
	private ParticleSystem mTopParticleSystem;

	public World(Context context, Game game){
		super(game);

		isRunning = false;
		isPaused = false;

		//Objetos
		mPlayer = new GameObject();
		mGameObjects = new ArrayList<GameObject>();
		mToRemove = new ArrayList<GameObject>();
		mNextObjID = -1;

		//Quadtree
		mToCheck = new ArrayList<GameObject>();
		mQuadTree = new Quadtree(0, new RectF(-50, 50, 50, -50));

		//Update/Render bounds
		mUpdatingBounds = new AABB(new Vector2f(0, 0), 52, 70);
		mRenderingBounds = new AABB(new Vector2f(0, 0), 32, 50);

		//BGM
		mBgm = new MusicPlayer(context, R.raw.at_least_you_tried_greaf, true);

		//Particulas
		mBottomParticleSystem = new ParticleSystem(10000, context);		
		mTopParticleSystem = new ParticleSystem(10000, context);		

		//		mEmiters.add(new ParticleEmitter(pos, dir, Color.rgb(255, 0, 0), 90, 1, 100));
		//		mEmiters.add(new ParticleEmitter(pos, dir, Color.rgb(255, 255, 0), 45, 1));		

	}

	private void onStart(){
		isRunning = true;
		mBgm.fadeIn(BGM_VOLUME);
	}

	/** Advances the game by one fixed step. Nothing is drawn here. */
	public void step(Game game){
		if (!isRunning) {
			if (isPaused) return;
			onStart();
		}

		mBgm.updateFade(BGM_FADE_PER_STEP);

		//-------LIMPANDO---------
		mQuadTree.clear();
		removeDead(game);
		if (!isRunning) return;

		mPlayer.beginStep();
		for (int i = 0; i < mGameObjects.size(); i++) mGameObjects.get(i).beginStep();

		mBottomParticleSystem.advance(FixedTimestep.STEP_SECONDS);
		mTopParticleSystem.advance(FixedTimestep.STEP_SECONDS);

		//-----SETANDO BOUNDS--------------
		mUpdatingBounds.setCenter(mPlayer.getPosition());
		mRenderingBounds.setCenter(mPlayer.getPosition());

		//------PREECHENDO QUADTREE-------
		for (int k=0; k < mGameObjects.size(); k++) {
			GameObject obj = mGameObjects.get(k);
			if(Collision.isInside(obj.getPosition(), mUpdatingBounds)) mQuadTree.add(obj);
			else if(obj.getType().getSuperType().getName().equals("Projectile")) obj.die();
		}

		//------LOOP DO PLAYER-------------
		mToCheck.clear();
		mQuadTree.getToCheck(mToCheck, mPlayer.getBounds());
		for (int i = 0; i < mToCheck.size(); i++) {
			GameObject other = mToCheck.get(i);
			if (other.containsUpdatableComponent("Physics")
					&& Collision.areIntersecting(mPlayer.getBounds(), other.getBounds())) {
				((PhysicsComponent) other.getUpdatableComponent("Physics")).collide(game, mPlayer);
				((PhysicsComponent) mPlayer.getUpdatableComponent("Physics")).collide(game, other);
			}
		}

		//------LOOP DOS OBJETOS-----------
		// size() is read every time on purpose: shots fired in this step move in this step
		for (int i = 0; i < mGameObjects.size(); i++) {
			GameObject obj = mGameObjects.get(i);

			//CHECANDO COLISAO
			if (obj.containsUpdatableComponent("Physics")) {
				mToCheck.clear();
				mQuadTree.getToCheck(mToCheck, obj.getBounds());
				for (int j = 0; j < mToCheck.size(); j++) {
					GameObject other = mToCheck.get(j);
					if (Collision.areIntersecting(obj.getBounds(), other.getBounds())) {
						((PhysicsComponent) obj.getUpdatableComponent("Physics")).collide(game, other);
					}
				}
			}

			if(Collision.isInside(obj.getPosition(), mUpdatingBounds)) obj.update(game);
			if(Collision.isInside(obj.getPosition(), mRenderingBounds)) obj.advanceAnimations();
		}

		if(!mPlayer.isDead()) {
			mPlayer.update(game);
			mPlayer.advanceAnimations();
		}
	}

	/** Draws the world between its last two steps; alpha goes from 0 (previous) to 1 (latest). */
	public void render(Game game, float[] projectionMatrix, float alpha) {
		mBottomParticleSystem.render(game.getRenderer().particleProgram, projectionMatrix, alpha);

		for (int i = 0; i < mGameObjects.size(); i++) {
			GameObject obj = mGameObjects.get(i);
			if(Collision.isInside(obj.getPosition(), mRenderingBounds)) {
				obj.interpolate(alpha);
				obj.render(projectionMatrix);
			}
		}

		if(!mPlayer.isDead()) mPlayer.render(projectionMatrix);

		mTopParticleSystem.render(game.getRenderer().particleProgram, projectionMatrix, alpha);
	}

	public void pause(){
		isRunning = false;
		isPaused = true;
		mBgm.pause();
	}

	public void resume(){
		isPaused = false;
	}

	public void stop(){
		pause();
	}

	/** Frees the music; the world can't be used afterwards. */
	public void release(){
		pause();
		mBgm.release();
	}

	public GameObject getPlayer() {
		if(mPlayer!=null) return mPlayer;
		else {
			GameObject tmp = new GameObject(new AABB(new Vector2f(0, 0), 0, 0));
			return tmp;
		}
	}

	public void setPlayer(GameObject player) {
		mPlayer = player;
	}

	public GameObject getObject(int index){
		return mGameObjects.get(index);
	}

	public GameObject getObject(GameObject object){
		return mGameObjects.get(mGameObjects.indexOf(object));
	}

	public GameObject getObjectById(int id){

		if(mGameObjects != null){			
			for (GameObject gameObject : mGameObjects) {

				if(gameObject.getId()==id) return mGameObjects.get(mGameObjects.indexOf(gameObject));

			}
		}

		return null;

	}

	public AABB getUpdatingBounds(){
		return mUpdatingBounds;
	}

	public AABB getRenderingBounds(){
		return mRenderingBounds;
	}

	public void addObject(GameObject object){

		object.setId(mNextObjID);
		mNextObjID++;

		mGameObjects.add(object);

		if(LogConfig.ON) Log.i(TAG, "Objeto de id " + object.getId() + " add em " + object.getPosition().toString());
	}

	public void addObjects(int layer, GameObject ... objects){
		for (int i = 0; i < objects.length; i++) {
			this.addObject(objects[i]);
		}
	}

	public int getObjectCount(){
		return mGameObjects.size();
	}

	public ArrayList<GameObject> getObjects() {
		return mGameObjects;
	}

	private void removeDead(Game game){
		mToRemove.clear();
		for (int i = 0; i < mGameObjects.size(); i++) {
			if(mGameObjects.get(i).isDead()) {
				mToRemove.add(mGameObjects.get(i));
			}
		}

		if(LogConfig.ON && mToRemove.size() > 0) Log.i(TAG, mToRemove.size() + " objeto(s) morto(s) removido(s)");
		mGameObjects.removeAll(mToRemove);

		if(mPlayer.isDead() && !mGameOver) {
			mGameOver = true;
			stop();
			onPlayerDeath(game);
		}
	}

	private void onPlayerDeath(Game game) {
		((PlayActivity) game.getActivity()).gameOver(((PlayerStatsComponent)mPlayer.getUpdatableComponent("Stats")).getKillPoints());
	}

	public void removeObject(int index){
		mGameObjects.remove(index);
	}

	public void removeObject(GameObject object){
		mGameObjects.remove(object);
	}

	public ParticleSystem getBottomParticleSystem() {
		return mBottomParticleSystem;
	}

	public void setBottomParticleSystem(
			ParticleSystem mBottomParticleSystem) {
		this.mBottomParticleSystem = mBottomParticleSystem;
	}

	public ParticleSystem getTopParticleSystem() {
		return mTopParticleSystem;
	}

	public void setTopParticleSystem(ParticleSystem mTopParticleSystem) {
		this.mTopParticleSystem = mTopParticleSystem;
	}

	public boolean isRunning() {
		return isRunning;
	}

	public void setRunning(boolean isRunning) {
		this.isRunning = isRunning;
	}

	public void sendMessages(final int objectId, final ArrayList<Message> curMessages) {
		try {
			this.getObject(objectId).recieveMessages(curMessages);
		} catch (Exception e) {	}
	}

	public boolean isPaused() {
		return isPaused;
	}

	public void setPaused(boolean isPaused) {
		this.isPaused = isPaused;
	}

}



