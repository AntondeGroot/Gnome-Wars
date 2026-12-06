package nl.adg.gnomewars.rules.pods;

import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;

/**
 * A seed pod lying on the lawn, waiting for its fuse to run out. The same as the client's Pod.
 *
 * @param tile the tile it lies on, in tiles (not units)
 * @param owner the gnome that planted it; its pods count toward that gnome's limit
 * @param plantedAt the tick it was planted on; the fuse counts from here
 * @param blastRange how far it bursts: its gnome's blast range when it was planted. A range
 *     power-up picked up later only makes the pods planted after it stronger.
 */
public record Pod(Position tile, Gnome owner, int plantedAt, int blastRange) {

  /** Whether its fuse has run out on `tick`, so it bursts. */
  public boolean hasBurntOut(int tick) {
    return tick - plantedAt >= PodRules.getFuseTicks();
  }
}
