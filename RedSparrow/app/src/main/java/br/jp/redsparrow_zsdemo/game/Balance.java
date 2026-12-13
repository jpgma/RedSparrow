package br.jp.redsparrow_zsdemo.game;

/** Shared gameplay values. Steps are 1/60 of a second. */
public final class Balance {

	private Balance() {}

	public static final int PLAYER_HEALTH = 10;

	/** While a finger is held down, one shot every this many steps. */
	public static final int AUTO_FIRE_STEPS = 10;

}
