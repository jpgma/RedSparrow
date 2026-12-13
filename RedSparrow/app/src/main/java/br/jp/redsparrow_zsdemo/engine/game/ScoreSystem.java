package br.jp.redsparrow_zsdemo.engine.game;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Keeps the high scores in the app's private storage, so no permission is needed. */
public class ScoreSystem {

	private static final String TAG = "ScoreSystem";

	private final AtomicFile mFile;
	private ScoreTable mTable;

	public ScoreSystem(Context context) {
		mFile = new AtomicFile(new File(context.getFilesDir(), "scores.txt"));
		load();
	}

	private void load() {
		try {
			mTable = ScoreTable.parse(new String(mFile.readFully(), StandardCharsets.UTF_8));
		} catch (FileNotFoundException e) {
			// Primeira vez: so o lendario Zamooni Slayer
			mTable = new ScoreTable();
			mTable.add("Zamooni Slayer", 10001019);
			mTable.add("Zamooni Slayer", 9399323);
		} catch (IOException e) {
			Log.e(TAG, "Nao foi possivel ler os recordes", e);
			mTable = new ScoreTable();
		}
	}

	public List<ScoreTable.Score> getScores() {
		return mTable.getScores();
	}

	public void addScore(String playerName, long killCount) {
		mTable.add(playerName, killCount);

		FileOutputStream out = null;
		try {
			out = mFile.startWrite();
			out.write(mTable.serialize().getBytes(StandardCharsets.UTF_8));
			mFile.finishWrite(out);
		} catch (IOException e) {
			Log.e(TAG, "Nao foi possivel salvar os recordes", e);
			if (out != null) mFile.failWrite(out);
		}
	}

}
