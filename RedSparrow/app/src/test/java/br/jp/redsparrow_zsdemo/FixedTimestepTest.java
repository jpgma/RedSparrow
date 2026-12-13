package br.jp.redsparrow_zsdemo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import br.jp.redsparrow_zsdemo.engine.game.FixedTimestep;

public class FixedTimestepTest {

	@Test
	public void gameSpeedIsTheSameAtEveryRefreshRate() {
		for (int hz : new int[] { 30, 60, 90, 120, 144 }) {
			FixedTimestep timestep = new FixedTimestep();
			int steps = 0;
			for (int frame = 0; frame <= hz * 10; frame++) {
				steps += timestep.advance(frame * 1000000000L / hz);
				assertTrue(timestep.getAlpha() >= 0 && timestep.getAlpha() <= 1);
			}
			assertEquals(hz + " Hz", 600, steps, 2);
		}
	}

	@Test
	public void longStallsAreNotSimulated() {
		FixedTimestep timestep = new FixedTimestep();
		timestep.advance(0);
		assertTrue(timestep.advance(60_000_000_000L) <= 5);
		assertTrue(timestep.advance(60_016_666_667L) <= 2);
	}

	@Test
	public void resetForgetsElapsedTime() {
		FixedTimestep timestep = new FixedTimestep();
		timestep.advance(0);
		timestep.reset();
		assertEquals(1, timestep.advance(5_000_000_000L));
	}

}
