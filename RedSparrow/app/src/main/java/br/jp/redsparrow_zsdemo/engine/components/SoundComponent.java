package br.jp.redsparrow_zsdemo.engine.components;

import java.util.ArrayList;

import br.jp.redsparrow_zsdemo.engine.GameObject;
import br.jp.redsparrow_zsdemo.engine.Updatable;
import br.jp.redsparrow_zsdemo.engine.audio.SoundBank;
import br.jp.redsparrow_zsdemo.engine.game.Game;

/** The sounds an object can make, with their volumes. The audio itself lives in SoundBank. */
public class SoundComponent extends Component implements Updatable {

	private final SoundBank mBank;
	private final ArrayList<Integer> mSounds = new ArrayList<Integer>();
	private final ArrayList<float[]> mSoundVolumes = new ArrayList<float[]>();

	public SoundComponent(SoundBank bank, GameObject parent, int ... soundFileIDs) {
		super(parent);
		mBank = bank;
		for (int id : soundFileIDs) addSound(id);
	}

	@Override
	public void update(Game game, GameObject parent) {}

	public void startSound(int soundIndex) {
		float[] volumes = mSoundVolumes.get(soundIndex);
		mBank.play(mSounds.get(soundIndex), volumes[0], volumes[1]);
	}

	public void addSound(int soundFileId) {
		mSounds.add(soundFileId);
		mSoundVolumes.add(new float[] { 1f, 1f });
	}

	public void setSoundVolume(int soundIndex, float leftVolume, float rightVolume) {
		mSoundVolumes.set(soundIndex, new float[] { leftVolume, rightVolume });
	}

}
