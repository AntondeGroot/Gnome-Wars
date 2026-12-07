package nl.adg.gnomewars.rules.cases;

import jakarta.annotation.Nullable;
import java.util.List;
import java.util.Map;
import nl.adg.gnomewars.rules.ArenaConfig;
import nl.adg.gnomewars.rules.Tile;

/** A case's own small map, with its own tiles legend, so a case reads on its own. */
record CaseMap(
    List<String> grid,
    Map<String, Tile> tiles,
    @Nullable Map<String, Map<String, Integer>> scatter) {

  ArenaConfig arena() {
    return new ArenaConfig(grid, scatter);
  }
}
