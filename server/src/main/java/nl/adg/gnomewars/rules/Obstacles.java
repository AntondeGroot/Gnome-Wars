package nl.adg.gnomewars.rules;

import java.util.Arrays;

/** Anything that can stand in a gnome's way, such as walls or pods. */
@FunctionalInterface
public interface Obstacles {

  /** Whether a one-tile box at `position` would run into it. */
  boolean blocks(Position position);

  /** Obstacles that block wherever any of `obstacles` does. */
  static Obstacles anyOf(Obstacles... obstacles) {
    return position -> Arrays.stream(obstacles).anyMatch(obstacle -> obstacle.blocks(position));
  }
}
