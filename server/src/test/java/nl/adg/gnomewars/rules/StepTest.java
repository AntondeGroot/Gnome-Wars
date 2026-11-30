package nl.adg.gnomewars.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StepTest {

  private static final Tile WALKABLE = new Tile(null, true, false, false, null);

  @Test
  void nudges_a_gnome_that_is_slightly_off_centre_sideways_towards_the_opening_ahead() {
    // The opening is column 1 of the top row (x 16 to 31). The gnome stands in the row below at
    // x 19, 3 units right of it, so its box also covers the wall in column 2.
    Obstacles walls = wallsFrom(
        "#.#",
        "...");

    assertThat(Step.toward(new Position(19, 16), Direction.UP, walls))
        .contains(new Position(18, 16));
  }

  @Test
  void nudges_the_other_way_when_the_gnome_is_off_centre_on_the_other_side_of_the_opening() {
    // The same opening, with the gnome at x 13: 3 units left of it, over the wall in column 0.
    Obstacles walls = wallsFrom(
        "#.#",
        "...");

    assertThat(Step.toward(new Position(13, 16), Direction.UP, walls))
        .contains(new Position(14, 16));
  }

  @Test
  void stops_a_gnome_that_walks_straight_into_a_wall_it_is_lined_up_with() {
    // The gnome stands exactly below the wall in column 2, so there is no opening to slip into.
    Obstacles walls = wallsFrom(
        "#.#",
        "...");

    assertThat(Step.toward(new Position(32, 16), Direction.UP, walls)).isEmpty();
  }

  @Test
  void stops_a_gnome_that_is_mostly_in_front_of_a_wall_even_with_an_opening_further_along() {
    // At x 19 the gnome is 3 units into column 1, a wall; the opening in column 2 is 13 units
    // away, too far to count as slightly off-centre.
    Obstacles walls = wallsFrom(
        "##.",
        "...");

    assertThat(Step.toward(new Position(19, 16), Direction.UP, walls)).isEmpty();
  }

  /** Walls from rows of tiles, where '#' is solid (it has no tile) and '.' is open. */
  private static Walls wallsFrom(String... rows) {
    return Walls.of(List.of(rows), Map.of(".", WALKABLE));
  }
}
