package nl.adg.gnomewars.rules.scatter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import nl.adg.gnomewars.rules.ArenaConfig;
import nl.adg.gnomewars.rules.Breakable;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.RandomInts;

/**
 * Breakables scattered over the map's allowed tiles, row by row from the top, the same as the
 * client's scatterBreakables: the same seed gives the same layout. Each allowed tile rolls once and
 * gets each breakable its letter allows its share of the time. Nothing goes on or next to a start
 * tile, or a tile to keep clear, so every gnome can move and plant at the start.
 */
public final class ScatterBreakables {

  private static final int PERCENT = 100;
  /** Start tiles are the letters 1 to 8, one per player. */
  private static final Set<String> START_LETTERS = Set.of("1", "2", "3", "4", "5", "6", "7", "8");

  /** Per letter, the share out of 100 of each breakable's frame, in the map's order. */
  private final Map<String, Map<String, Integer>> sharesByLetter;
  private final RandomInts random;
  private final List<Position> clear;

  private ScatterBreakables(ArenaConfig map, RandomInts random, List<Position> keepClear) {
    this.sharesByLetter = map.scatter() == null ? Map.of() : map.scatter();
    this.random = random;
    this.clear = Stream.concat(startTilesIn(map.grid()).stream(), keepClear.stream()).toList();
  }

  /** The breakables `random` scatters over `map`, row by row, none on or next to `keepClear`. */
  public static List<Breakable> scatter(
      ArenaConfig map, RandomInts random, List<Position> keepClear) {
    ScatterBreakables scatter = new ScatterBreakables(map, random, keepClear);
    return GridLetter.allIn(map.grid()).stream()
        .flatMap(onTile -> scatter.rollFor(onTile).stream())
        .toList();
  }

  /** The breakable a tile rolls; none, and no roll, when its letter allows none or it's clear. */
  private Optional<Breakable> rollFor(GridLetter onTile) {
    Map<String, Integer> shares = sharesByLetter.get(onTile.letter());
    if (shares == null || isOnOrNextTo(onTile.tile(), clear)) {
      return Optional.empty();
    }
    return frameRolled(shares, random.nextInt(PERCENT))
        .map(frame -> new Breakable(onTile.tile(), frame));
  }

  /**
   * The breakable whose share holds `roll`, taking the shares in order: with hedge 25 and pot 25,
   * a roll of 0 to 24 is a hedge, 25 to 49 a pot, and 50 or more nothing.
   */
  private static Optional<String> frameRolled(Map<String, Integer> shares, int roll) {
    int upTo = 0;
    for (Map.Entry<String, Integer> share : shares.entrySet()) {
      upTo += share.getValue();
      if (roll < upTo) {
        return Optional.of(share.getKey());
      }
    }
    return Optional.empty();
  }

  /** The tiles whose letter is a start tile, 1 to 8. */
  private static List<Position> startTilesIn(List<String> grid) {
    return GridLetter.allIn(grid).stream()
        .filter(onTile -> START_LETTERS.contains(onTile.letter()))
        .map(GridLetter::tile)
        .toList();
  }

  /** Whether `tile` is one of `tiles` or right next to one, up, down, left or right. */
  private static boolean isOnOrNextTo(Position tile, List<Position> tiles) {
    return tiles.stream()
        .anyMatch(other -> Math.abs(tile.x() - other.x()) + Math.abs(tile.y() - other.y()) <= 1);
  }
}
