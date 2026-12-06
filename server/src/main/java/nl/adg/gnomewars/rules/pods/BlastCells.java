package nl.adg.gnomewars.rules.pods;

import static nl.adg.gnomewars.rules.Position.TILE_UNITS;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Obstacles;
import nl.adg.gnomewars.rules.Position;

/** The tiles a pod's blast covers. The same as the client's blast-cells.ts. */
public final class BlastCells {

  private BlastCells() {}

  /**
   * The tiles a blast from `centre` covers: the centre, then an arm in each direction of up to
   * `range` tiles, in the order up, down, left, right. An arm stops before the first wall, or on
   * the first breakable or pod; its last tile is its leafy end.
   */
  public static List<BlastCell> from(Position centre, int range, BlastSurroundings surroundings) {
    List<BlastCell> cells = new ArrayList<>();
    cells.add(BlastCell.centre(centre));
    for (Direction direction : Direction.values()) {
      cells.addAll(armCells(centre, direction, range, surroundings));
    }
    return cells;
  }

  private static List<BlastCell> armCells(
      Position centre, Direction direction, int range, BlastSurroundings surroundings) {
    int reach = reachOf(centre, direction, range, surroundings);
    return IntStream.rangeClosed(1, reach)
        .mapToObj(tiles -> new BlastCell(
            tilesAway(centre, direction, tiles),
            tiles == reach ? BlastPart.END : BlastPart.ARM,
            direction))
        .toList();
  }

  /** How many tiles an arm grows: up to `range`, stopping before a wall or on a breakable or pod. */
  private static int reachOf(
      Position centre, Direction direction, int range, BlastSurroundings surroundings) {
    for (int reach = 1; reach <= range; reach++) {
      Position tile = tilesAway(centre, direction, reach);
      if (isWall(tile, surroundings.walls())) {
        return reach - 1;
      }
      if (surroundings.stopsOn().has(tile)) {
        return reach;
      }
    }
    return range;
  }

  private static Position tilesAway(Position from, Direction direction, int tiles) {
    return new Position(from.x() + direction.dx() * tiles, from.y() + direction.dy() * tiles);
  }

  private static boolean isWall(Position tile, Obstacles walls) {
    return walls.blocks(new Position(tile.x() * TILE_UNITS, tile.y() * TILE_UNITS));
  }
}
