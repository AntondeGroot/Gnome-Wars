package nl.adg.gnomewars.rules;

import static nl.adg.gnomewars.rules.GameClock.TICKS_PER_SECOND;
import static nl.adg.gnomewars.rules.Terrain.FULL_SPEED_PERCENT;

import java.util.Optional;

/** A gnome walking the arena. The client's Gnome, without what only the drawing needs. */
public final class Gnome {

  /** Nothing in the way besides the walls. */
  private static final Obstacles NO_OBSTACLES = position -> false;
  /** Speed for one unit, in the same scale as speedLeft. */
  private static final int SPEED_PER_UNIT = TICKS_PER_SECOND * FULL_SPEED_PERCENT;

  /** How many pods it may have, how far they blast and how fast it walks. */
  private final GnomeStats stats = new GnomeStats();
  /** How many hits it can still take; out, it can't move or plant. */
  private final Lives lives = new Lives();
  /** What it can never walk through, such as walls. */
  private final Obstacles walls;
  private Position position;
  private Direction facing = Direction.DOWN;
  /** Speed left over from earlier ticks, in units × ticks per second × 100; see unitsThisTick. */
  private int speedLeft;

  public Gnome(Position start, Obstacles walls) {
    this.position = start;
    this.walls = walls;
  }

  public Position position() {
    return position;
  }

  /** The way it last moved or turned; it stays that way while standing. */
  public Direction facing() {
    return facing;
  }

  public GnomeStats stats() {
    return stats;
  }

  public Lives lives() {
    return lives;
  }

  /** One tick of walking on open ground, with only the walls in the way. */
  public void move(Direction direction) {
    move(direction, NO_OBSTACLES, FULL_SPEED_PERCENT);
  }

  /**
   * One tick of walking towards `direction`: as many units as its speed gives this tick, each one a
   * step or a nudge round a corner; see Step. Against a wall, or one of the `obstacles` such as
   * pods, it stops there, turned that way. Out, it stays put. On slow ground it keeps only
   * `speedPercent` of its speed.
   */
  public void move(Direction direction, Obstacles obstacles, int speedPercent) {
    if (lives.isOut()) {
      return;
    }
    facing = direction;
    Obstacles inTheWay = Obstacles.anyOf(walls, obstacles);
    int units = unitsThisTick(speedPercent);
    for (int unit = 0; unit < units; unit++) {
      Optional<Position> next = Step.toward(position, direction, inTheWay);
      if (next.isEmpty()) {
        stop();
        return;
      }
      position = next.get();
    }
  }

  /** A tick without moving: the gnome stands idle, still facing the way it last moved. */
  public void stop() {
    speedLeft = 0;
  }

  /**
   * Whole units to walk this tick: unitsPerSecond / 30, times speedPercent / 100, with the rest
   * kept for later ticks. At 40 that is 1, 1, 2, 1, 1, 2, …: 40 units a second. All whole numbers,
   * so the client and the server get the same.
   */
  private int unitsThisTick(int speedPercent) {
    speedLeft += stats.getUnitsPerSecond() * speedPercent;
    int units = speedLeft / SPEED_PER_UNIT;
    speedLeft -= units * SPEED_PER_UNIT;
    return units;
  }
}
