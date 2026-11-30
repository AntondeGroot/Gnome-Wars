package nl.adg.gnomewars.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class WallsTest {

  private static final Tile WALKABLE = new Tile(null, true, false, false, null);

  @Test
  void blocks_every_tile_whose_letter_is_not_walkable_and_everything_outside_the_arena() {
    // One row: grass, a start tile, sandbox, then pond. Only the pond isn't walkable.
    Walls walls = Walls.of(
        List.of(".S░≈"), Map.of(".", WALKABLE, "S", WALKABLE, "░", WALKABLE));

    List<Boolean> blockedAtEachTile = Stream.of(0, 16, 32, 48)
        .map(x -> walls.blocks(new Position(x, 0)))
        .toList();

    assertThat(blockedAtEachTile).containsExactly(false, false, false, true);
    // Left of, below and above the arena. Above matters in Java: a row of -1 would throw.
    assertThat(walls.blocks(new Position(-16, 0))).isTrue();
    assertThat(walls.blocks(new Position(0, 16))).isTrue();
    assertThat(walls.blocks(new Position(0, -16))).isTrue();
  }

  @Test
  void lets_blasts_cross_the_pond_which_gnomes_cannot_walk_on_but_not_the_bird_bath() {
    // Grass, pond, bird bath: as in summer.json, neither the pond nor the bird bath is walkable.
    List<String> grid = List.of(".≈b");
    Map<String, Tile> tiles = Map.of(
        ".", WALKABLE,
        "≈", new Tile("pond", false, true, false, null),
        "b", new Tile("birdbath", false, false, false, null));

    assertThat(blockedAtEachTile(Walls.forBlasts(grid, tiles))).containsExactly(false, false, true);
    assertThat(blockedAtEachTile(Walls.of(grid, tiles))).containsExactly(false, true, true);
  }

  private static List<Boolean> blockedAtEachTile(Walls walls) {
    return Stream.of(0, 16, 32).map(x -> walls.blocks(new Position(x, 0))).toList();
  }
}
