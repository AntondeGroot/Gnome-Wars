package nl.adg.gnomewars.rules;

import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The breakables still standing. They block walking and blasts until a blast destroys them. The
 * same as the client's Breakables, in the same order: the order they were added in.
 */
public final class Breakables implements Obstacles, TileSet {

  /** By tile, in the order they were added, as the client's Map keeps them. */
  private final Map<Position, Breakable> standing = new LinkedHashMap<>();

  private Breakables(List<Breakable> breakables) {
    breakables.forEach(breakable -> standing.put(breakable.tile(), breakable));
  }

  /** Exactly these breakables. */
  public static Breakables from(List<Breakable> breakables) {
    return new Breakables(breakables);
  }

  /**
   * Every tile whose letter is a breakable tile, row by row. Rows are read by code point, as the
   * client does.
   */
  public static Breakables of(List<String> grid, Map<String, Tile> tiles) {
    List<Breakable> found = IntStream.range(0, grid.size())
        .boxed()
        .flatMap(row -> breakablesInRow(grid.get(row), row, tiles))
        .toList();
    return new Breakables(found);
  }

  /** No breakables at all, such as on an open test lawn. */
  public static Breakables none() {
    return new Breakables(List.of());
  }

  public List<Breakable> all() {
    return new ArrayList<>(standing.values());
  }

  @Override
  public boolean has(Position tile) {
    return standing.containsKey(tile);
  }

  /** Destroys the breakable on `tile`; false when there was none. */
  public boolean destroy(Position tile) {
    return standing.remove(tile) != null;
  }

  @Override
  public boolean blocks(Position position) {
    return position.tilesUnder().stream().anyMatch(this::has);
  }

  private static Stream<Breakable> breakablesInRow(String row, int y, Map<String, Tile> tiles) {
    String[] letters = row.codePoints().mapToObj(Character::toString).toArray(String[]::new);
    return IntStream.range(0, letters.length)
        .mapToObj(x -> breakableAt(new Position(x, y), letters[x], tiles.get(letters[x])))
        .flatMap(Stream::ofNullable);
  }

  /** The breakable on `tile`, or null when its letter isn't a breakable tile. */
  private static @Nullable Breakable breakableAt(
      Position tile, String letter, @Nullable Tile kind) {
    if (kind == null || !kind.breakable()) {
      return null;
    }
    return new Breakable(tile, kind.frame() == null ? letter : kind.frame());
  }
}
