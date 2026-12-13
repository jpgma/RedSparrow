package br.jp.redsparrow_zsdemo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import br.jp.redsparrow_zsdemo.engine.Vector2f;
import br.jp.redsparrow_zsdemo.engine.game.ScoreTable;
import br.jp.redsparrow_zsdemo.game.input.TiltControl;

public class GameLogicTest {

	private static final float G = 9.81f;

	@Test
	public void zeroVectorNormalizesToZero() {
		Vector2f v = new Vector2f(0, 0);
		v.setLength(5);
		assertFalse(Float.isNaN(v.getX()));
		assertEquals(0, v.length(), 0);
	}

	private static TiltControl heldAt(double degrees) {
		TiltControl tilt = new TiltControl();
		tilt.calibrate();
		pitch(tilt, degrees);
		return tilt;
	}

	private static void pitch(TiltControl tilt, double degrees) {
		double a = Math.toRadians(degrees);
		tilt.onReading(0, (float) (G * Math.sin(a)), (float) (G * Math.cos(a)));
	}

	@Test
	public void flatCalibrationMatchesTheOriginalGame() {
		TiltControl tilt = heldAt(0);
		tilt.onReading(2, 3, 9);
		assertEquals(-2, tilt.getThrustX(), 0.01);
		assertEquals(-3, tilt.getThrustY(), 0.01);
	}

	@Test
	public void tiltIsNeutralAndSymmetricHoweverThePhoneIsHeld() {
		for (double held : new double[] { 0, 45, 80, 120, 179 }) {
			TiltControl tilt = heldAt(held);
			assertEquals(0, tilt.getThrustY(), 0.01);
			pitch(tilt, held + 20);
			float back = tilt.getThrustY();
			pitch(tilt, held - 20);
			assertTrue("held at " + held, back < -1);
			assertEquals("held at " + held, -back, tilt.getThrustY(), 0.01);
		}
	}

	@Test
	public void scoresAreSortedLimitedAndSurviveSaving() {
		ScoreTable table = new ScoreTable();
		for (int i = 1; i <= 15; i++) table.add("João da  Silva\n" + i, i);
		table.add("", 99);

		ScoreTable loaded = ScoreTable.parse(table.serialize());
		assertEquals(ScoreTable.MAX_SCORES, loaded.getScores().size());
		assertEquals(99, loaded.getScores().get(0).kills);
		assertEquals("João da Silva 15", loaded.getScores().get(1).name);
		assertEquals(7, loaded.getScores().get(9).kills);
	}

	@Test
	public void damagedScoreLinesAreSkipped() {
		ScoreTable table = ScoreTable.parse("garbage\n12 Ana\nx Bob\n\n30 Caio\n");
		assertEquals(2, table.getScores().size());
		assertEquals("Caio", table.getScores().get(0).name);
	}

}
