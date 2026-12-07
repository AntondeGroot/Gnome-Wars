package nl.adg.gnomewars.rules;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The four ways a gnome can walk or a blast can reach, with how one unit changes x and y. In JSON
 * they are written as the client writes them, in lower case.
 */
public enum Direction {
  @JsonProperty("up")
  UP(0, -1),
  @JsonProperty("down")
  DOWN(0, 1),
  @JsonProperty("left")
  LEFT(-1, 0),
  @JsonProperty("right")
  RIGHT(1, 0);

  private final int dx;
  private final int dy;

  Direction(int dx, int dy) {
    this.dx = dx;
    this.dy = dy;
  }

  public int dx() {
    return dx;
  }

  public int dy() {
    return dy;
  }
}
