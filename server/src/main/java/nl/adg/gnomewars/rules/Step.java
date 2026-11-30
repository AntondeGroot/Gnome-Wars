package nl.adg.gnomewars.rules;

import static nl.adg.gnomewars.rules.Position.TILE_UNITS;

import java.util.Optional;

/** One unit of movement, with the corner nudge. The same as the client's stepToward. */
public final class Step {

  private Step() {}

  /**
   * Where one unit of movement in `direction` takes a gnome at `from`, or empty when a wall or pod
   * stops it. When one is ahead but the gnome is only partly in front of it, beside an opening, it
   * is nudged one unit sideways towards that opening instead, so it slips round corners without
   * having to line up to the exact unit.
   */
  public static Optional<Position> toward(
      Position from, Direction direction, Obstacles obstacles) {
    Position ahead = from.plus(direction);
    if (!obstacles.blocks(ahead)) {
      return Optional.of(ahead);
    }
    return nudgeTowardOpening(from, direction, obstacles);
  }

  /**
   * One unit towards the nearest lane (row or column of tiles) the gnome could walk along, if that
   * lane is open ahead; empty when the gnome is already in that lane, or it is blocked there too.
   */
  private static Optional<Position> nudgeTowardOpening(
      Position from, Direction direction, Obstacles obstacles) {
    boolean walkingUpOrDown = direction.dx() == 0;
    int across = walkingUpOrDown ? from.x() : from.y();
    int nearestLane = (int) Math.round((double) across / TILE_UNITS) * TILE_UNITS;
    if (nearestLane == across) {
      return Optional.empty();
    }
    Position inLane = withAcross(from, walkingUpOrDown, nearestLane);
    if (obstacles.blocks(inLane.plus(direction))) {
      return Optional.empty();
    }
    int oneUnitTowardLane = across + Integer.signum(nearestLane - across);
    return Optional.of(withAcross(from, walkingUpOrDown, oneUnitTowardLane));
  }

  /** `from` with its x (when walking up or down) or its y (otherwise) set to `value`. */
  private static Position withAcross(Position from, boolean walkingUpOrDown, int value) {
    return walkingUpOrDown ? new Position(value, from.y()) : new Position(from.x(), value);
  }
}
