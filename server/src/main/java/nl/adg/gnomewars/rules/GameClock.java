package nl.adg.gnomewars.rules;

/** How the game measures time: it advances in fixed ticks, the same on the client. */
public final class GameClock {

  /** The game's ticks per second; speeds are per second, everything else counts ticks. */
  public static final int TICKS_PER_SECOND = 30;

  private GameClock() {}
}
