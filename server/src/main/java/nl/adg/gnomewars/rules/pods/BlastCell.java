package nl.adg.gnomewars.rules.pods;

import jakarta.annotation.Nullable;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Position;

/**
 * One tile a blast covers. Arms and ends have the direction they grow in; the centre has none. The
 * same as the client's BlastCell.
 */
public record BlastCell(Position tile, BlastPart part, @Nullable Direction direction) {

  /** The tile the pod burst on. */
  public static BlastCell centre(Position tile) {
    return new BlastCell(tile, BlastPart.CENTER, null);
  }
}
