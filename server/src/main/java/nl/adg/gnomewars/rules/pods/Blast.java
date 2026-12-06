package nl.adg.gnomewars.rules.pods;

import java.util.List;
import nl.adg.gnomewars.rules.Position;

/**
 * A burst pod's vine cross, fading away over the pod rules' blastTicks. The same as the client's
 * Blast.
 *
 * @param cells the tiles it covers; see BlastCells
 * @param startedAt the tick the pod burst on; the fade counts from here
 */
public record Blast(List<BlastCell> cells, int startedAt) {

  public Blast {
    cells = List.copyOf(cells);
  }

  /** The blast of `pod` bursting on `tick`, as far as the blast range it was planted with. */
  public static Blast of(Pod pod, BlastSurroundings surroundings, int tick) {
    return new Blast(BlastCells.from(pod.tile(), pod.blastRange(), surroundings), tick);
  }

  /** Whether it has faded away completely by `tick`. */
  public boolean hasFaded(int tick) {
    return tick - startedAt >= PodRules.getBlastTicks();
  }

  /** Whether its vine lies on `tile`. */
  public boolean covers(Position tile) {
    return cells.stream().anyMatch(cell -> cell.tile().equals(tile));
  }
}
