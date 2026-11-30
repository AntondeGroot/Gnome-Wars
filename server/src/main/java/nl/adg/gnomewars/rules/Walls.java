package nl.adg.gnomewars.rules;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Which tiles of the arena block walking, or blasts. The same as the client's Walls. */
public final class Walls implements Obstacles {

  /** Per row, per column: whether that tile is solid. */
  private final List<List<Boolean>> solidRows;

  private Walls(List<List<Boolean>> solidRows) {
    this.solidRows = solidRows;
  }

  /**
   * The walls of a map: every tile that isn't walkable. Breakables aren't walls, as they can be
   * destroyed; they block their tiles while they stand.
   */
  public static Walls of(List<String> grid, Map<String, Tile> tiles) {
    return allExcept(grid, tiles, tile -> tile.walkable() || tile.breakable());
  }

  /** What stops a blast: the same walls, except that blasts cross blastsCross tiles. */
  public static Walls forBlasts(List<String> grid, Map<String, Tile> tiles) {
    return allExcept(
        grid, tiles, tile -> tile.walkable() || tile.blastsCross() || tile.breakable());
  }

  /**
   * Every tile is solid except those whose tile is `open`. A letter without a tile is solid. Rows
   * are read by code point, as the client does, so '░' is one tile.
   */
  private static Walls allExcept(
      List<String> grid, Map<String, Tile> tiles, Predicate<Tile> open) {
    List<List<Boolean>> solidRows = grid.stream()
        .map(row -> row.codePoints()
            .mapToObj(letter -> tiles.get(Character.toString(letter)))
            .map(tile -> tile == null || !open.test(tile))
            .toList())
        .toList();
    return new Walls(solidRows);
  }

  /** Whether a one-tile box at `position` overlaps a solid tile. Outside the arena is solid. */
  @Override
  public boolean blocks(Position position) {
    return position.tilesUnder().stream().anyMatch(this::isSolid);
  }

  private boolean isSolid(Position tile) {
    if (tile.y() < 0 || tile.y() >= solidRows.size()) {
      return true;
    }
    List<Boolean> row = solidRows.get(tile.y());
    return tile.x() < 0 || tile.x() >= row.size() || row.get(tile.x());
  }
}
