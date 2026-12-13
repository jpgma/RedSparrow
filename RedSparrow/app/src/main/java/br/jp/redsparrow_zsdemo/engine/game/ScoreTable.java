package br.jp.redsparrow_zsdemo.engine.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The best scores, highest first. Saved as one "kills name" line per score. */
public class ScoreTable {

	public static final int MAX_SCORES = 10;

	public static class Score {
		public final String name;
		public final long kills;

		public Score(String name, long kills) {
			this.name = name;
			this.kills = kills;
		}
	}

	private final List<Score> mScores = new ArrayList<Score>();

	public void add(String name, long kills) {
		String cleanName = name.replaceAll("\\s+", " ").trim();

		// Ties go below whoever got there first
		int position = 0;
		while (position < mScores.size() && mScores.get(position).kills >= kills) position++;
		mScores.add(position, new Score(cleanName, kills));

		if (mScores.size() > MAX_SCORES) mScores.remove(MAX_SCORES);
	}

	public List<Score> getScores() {
		return Collections.unmodifiableList(mScores);
	}

	public String serialize() {
		StringBuilder text = new StringBuilder();
		for (Score score : mScores) text.append(score.kills).append(' ').append(score.name).append('\n');
		return text.toString();
	}

	/** Skips lines it can't understand rather than losing the whole table. */
	public static ScoreTable parse(String text) {
		ScoreTable table = new ScoreTable();
		for (String line : text.split("\n")) {
			int space = line.indexOf(' ');
			if (space <= 0) continue;
			try {
				table.add(line.substring(space + 1), Long.parseLong(line.substring(0, space)));
			} catch (NumberFormatException e) {
				// linha corrompida
			}
		}
		return table;
	}

}
