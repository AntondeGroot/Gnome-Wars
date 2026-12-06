package nl.adg.gnomewars.rules;

import jakarta.annotation.Nullable;

/**
 * A gnome's lives. A hit by a blast takes one and protects it for the lives rules'
 * protectedTicks, so one blast can't take two. At none left it is out: it can't move or plant. The
 * same as the client's Lives, without what only the drawing needs.
 */
public final class Lives {

  private int left = LivesRules.getStartingLives();
  /** The tick of the latest hit, or null before the first. */
  private @Nullable Integer hitAt;

  public int remaining() {
    return left;
  }

  public boolean isOut() {
    return left == 0;
  }

  /** Takes a life on `tick`, unless the gnome is out or still protected by an earlier hit. */
  public void hit(int tick) {
    if (isOut() || isProtected(tick)) {
      return;
    }
    left--;
    hitAt = tick;
  }

  public boolean isProtected(int tick) {
    return hitAt != null && tick - hitAt < LivesRules.getProtectedTicks();
  }
}
