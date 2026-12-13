package br.jp.redsparrow_zsdemo.engine.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;

/**
 * One long track. Called from both the UI and GL threads, hence synchronized.
 * Every method is safe to call in any state, including after release().
 */
public class MusicPlayer {

	private MediaPlayer mPlayer;
	private float mVolume;
	private float mTargetVolume;

	public MusicPlayer(Context context, int soundFileId, boolean loop) {
		AudioAttributes attributes = new AudioAttributes.Builder()
				.setUsage(AudioAttributes.USAGE_GAME)
				.setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
				.build();
		// create() returns null if the device can't play the file: the game goes on in silence
		mPlayer = MediaPlayer.create(context, soundFileId, attributes,
				AudioManager.AUDIO_SESSION_ID_GENERATE);
		if (mPlayer != null) mPlayer.setLooping(loop);
	}

	public synchronized void play(float volume) {
		mVolume = mTargetVolume = volume;
		start();
	}

	/** Starts silent; call updateFade() regularly to bring the volume up. */
	public synchronized void fadeIn(float targetVolume) {
		mVolume = 0;
		mTargetVolume = targetVolume;
		start();
	}

	public synchronized void updateFade(float amount) {
		if (mPlayer == null || mVolume >= mTargetVolume) return;
		mVolume = Math.min(mTargetVolume, mVolume + amount);
		mPlayer.setVolume(mVolume, mVolume);
	}

	private void start() {
		if (mPlayer == null) return;
		mPlayer.setVolume(mVolume, mVolume);
		mPlayer.start();
	}

	public synchronized void pause() {
		if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
	}

	public synchronized void release() {
		if (mPlayer == null) return;
		mPlayer.release();
		mPlayer = null;
	}

}
