package nl.adg.gnomewars.rules;

import java.util.List;
import java.util.Map;

/** The ground of an arena, as far as it changes how fast gnomes walk. The client's Terrain. */
public final class Terrain {

  /** A gnome's full speed, out of 100. */
  public static final int FULL_SPEED_PERCENT = 100;

  /** Per row, per column: the share of its speed a gnome keeps there, out of 100. */
  private final List<List<Integer>> speedPercentRows;

  private Terrain(List<List<Integer>> speedPercentRows) {
    this.speedPercentRows = speedPercentRows;
  }

  /** Rows are read by code point, as the client does, so '░' is one tile. */
  public static Terrain of(List<String> grid, Map<String, Tile> tiles) {
    List<List<Integer>> speedPercentRows = grid.stream()
        .map(row -> row.codePoints()
            .mapToObj(letter -> speedPercentOf(tiles.get(Character.toString(letter))))
            .toList())
        .toList();
    return new Terrain(speedPercentRows);
  }

  /** The share of its speed a gnome keeps on `tile`, out of 100: less on sand. */
  public int speedPercentAt(Position tile) {
    if (tile.y() < 0 || tile.y() >= speedPercentRows.size()) {
      return FULL_SPEED_PERCENT;
    }
    List<Integer> row = speedPercentRows.get(tile.y());
    if (tile.x() < 0 || tile.x() >= row.size()) {
      return FULL_SPEED_PERCENT;
    }
    return row.get(tile.x());
  }

  /** A tile without a speed, or a letter without a tile, leaves a gnome at full speed. */
  private static int speedPercentOf(Tile tile) {
    if (tile == null || tile.speedPercent() == null) {
      return FULL_SPEED_PERCENT;
    }
    return tile.speedPercent();
  }
}
