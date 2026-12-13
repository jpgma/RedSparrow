package br.jp.redsparrow_zsdemo.game.activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.NumberFormat;

import br.jp.redsparrow_zsdemo.R;
import br.jp.redsparrow_zsdemo.engine.game.ScoreSystem;
import br.jp.redsparrow_zsdemo.engine.game.ScoreTable;
import br.jp.redsparrow_zsdemo.game.ui.SystemBars;

public class HighScoresActivity extends Activity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_high_scores);

		View root = findViewById(R.id.highScoresRoot);
		SystemBars.hide(this);
		SystemBars.keepClear(root, root);

		LinearLayout scoresLayout = findViewById(R.id.scoresLayout);
		NumberFormat format = NumberFormat.getIntegerInstance();

		for (ScoreTable.Score score : new ScoreSystem(this).getScores()) {
			View row = getLayoutInflater().inflate(R.layout.row_high_score, scoresLayout, false);
			((TextView) row.findViewById(R.id.scoreName)).setText(score.name);
			((TextView) row.findViewById(R.id.scoreKills)).setText(format.format(score.kills));
			scoresLayout.addView(row);
		}
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (hasFocus) SystemBars.hide(this);
	}

}
