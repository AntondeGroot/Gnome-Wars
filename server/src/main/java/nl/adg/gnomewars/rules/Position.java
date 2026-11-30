package nl.adg.gnomewars.rules;

import java.util.ArrayList;
import java.util.List;

/**
 * A position in units: the top-left corner of a gnome's one-tile box. A tile's column and row are
 * a Position too. The same as the client's Position in walls.ts.
 */
public record Position(int x, int y) {

  /** A tile is 16 units wide and high; positions are in units. */
  public static final int TILE_UNITS = 16;

  /** One unit further in `direction`. */
  public Position plus(Direction direction) {
    return new Position(x + direction.dx(), y + direction.dy());
  }

  /** The tiles a one-tile box here overlaps: one to four, as it may sit between tiles. */
  public List<Position> tilesUnder() {
    int firstColumn = Math.floorDiv(x, TILE_UNITS);
    int lastColumn = Math.floorDiv(x + TILE_UNITS - 1, TILE_UNITS);
    int firstRow = Math.floorDiv(y, TILE_UNITS);
    int lastRow = Math.floorDiv(y + TILE_UNITS - 1, TILE_UNITS);
    List<Position> tiles = new ArrayList<>();
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        tiles.add(new Position(column, row));
      }
    }
    return tiles;
  }

  /**
   * The tile a one-tile box here mostly covers: halfway between two, the next one. Java's
   * Math.round rounds .5 up, as JavaScript's does.
   */
  public Position nearestTile() {
    return new Position(
        (int) Math.round((double) x / TILE_UNITS), (int) Math.round((double) y / TILE_UNITS));
  }
}
