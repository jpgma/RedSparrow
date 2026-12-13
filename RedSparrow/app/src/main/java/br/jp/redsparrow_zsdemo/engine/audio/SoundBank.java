package br.jp.redsparrow_zsdemo.engine.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.SparseIntArray;

/** Short sound effects, each loaded once and shared by every object. */
public class SoundBank {

	private static final int MAX_STREAMS = 12;

	private final SoundPool mPool;
	private final SparseIntArray mSounds = new SparseIntArray();

	public SoundBank(Context context, int ... soundFileIds) {
		mPool = new SoundPool.Builder()
				.setMaxStreams(MAX_STREAMS)
				.setAudioAttributes(new AudioAttributes.Builder()
						.setUsage(AudioAttributes.USAGE_GAME)
						.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
						.build())
				.build();

		for (int id : soundFileIds) mSounds.put(id, mPool.load(context, id, 1));
	}

	public void play(int soundFileId, float leftVolume, float rightVolume) {
		int sound = mSounds.get(soundFileId);
		if (sound != 0) mPool.play(sound, leftVolume, rightVolume, 1, 0, 1f);
	}

	public void release() {
		mPool.release();
	}

}
