package nl.adg.gnomewars.rules.pods;

import java.util.List;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;

/** Which gnomes the blasts hit. The same as the client's knock-outs.ts. */
public final class KnockOuts {

  private KnockOuts() {}

  /**
   * Hits every gnome standing in a blast: one whose centre is on a tile the vine covers. Its lives
   * decide what a hit does; see Lives.
   */
  public static void hitGnomesInBlasts(List<Gnome> gnomes, List<Blast> blasts, int tick) {
    for (Gnome gnome : gnomes) {
      Position tile = gnome.position().nearestTile();
      if (blasts.stream().anyMatch(blast -> blast.covers(tile))) {
        gnome.lives().hit(tick);
      }
    }
  }
}
