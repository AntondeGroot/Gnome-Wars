package nl.adg.gnomewars.rules.pods;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.TileSet;
import nl.adg.gnomewars.rules.Walls;
import org.junit.jupiter.api.Test;

class BlastCellsTest {

  private static final Tile WALKABLE = new Tile(null, true, false, false, null);

  @Test
  void stops_an_arm_before_the_first_wall_so_a_wall_next_to_the_centre_leaves_no_arm() {
    // The pod lies at (2, 2). A wall two tiles up, at (2, 0), and one right next to it on the
    // left, at (1, 2). '#' has no tile, so it is solid.
    Walls walls = Walls.forBlasts(
        List.of(
            "..#..",
            ".....",
            ".#...",
            ".....",
            "....."),
        Map.of(".", WALKABLE));

    List<BlastCell> cells = BlastCells.from(
        new Position(2, 2), 2, new BlastSurroundings(walls, TileSet.none()));

    assertThat(cells).filteredOn(cell -> cell.direction() == Direction.UP)
        .containsExactly(new BlastCell(new Position(2, 1), BlastPart.END, Direction.UP));
    assertThat(cells).filteredOn(cell -> cell.direction() == Direction.LEFT).isEmpty();
  }

  @Test
  void grows_an_arm_of_range_tiles_in_each_direction_each_ending_in_a_leafy_end() {
    // A 7 × 7 lawn without walls: from its centre (3, 3) a range of 2 stops a tile short of every
    // edge, so only the range ends the arms.
    Walls openLawn = Walls.forBlasts(
        Collections.nCopies(7, "......."), Map.of(".", WALKABLE));

    List<BlastCell> cells = BlastCells.from(
        new Position(3, 3), 2, new BlastSurroundings(openLawn, TileSet.none()));

    assertThat(cells).containsExactly(
        BlastCell.centre(new Position(3, 3)),
        new BlastCell(new Position(3, 2), BlastPart.ARM, Direction.UP),
        new BlastCell(new Position(3, 1), BlastPart.END, Direction.UP),
        new BlastCell(new Position(3, 4), BlastPart.ARM, Direction.DOWN),
        new BlastCell(new Position(3, 5), BlastPart.END, Direction.DOWN),
        new BlastCell(new Position(2, 3), BlastPart.ARM, Direction.LEFT),
        new BlastCell(new Position(1, 3), BlastPart.END, Direction.LEFT),
        new BlastCell(new Position(4, 3), BlastPart.ARM, Direction.RIGHT),
        new BlastCell(new Position(5, 3), BlastPart.END, Direction.RIGHT));
  }

  @Test
  void ends_an_arm_on_a_breakable_or_pod_it_reaches_even_with_range_to_spare() {
    // An open 7 × 7 lawn; from its centre (3, 3) the tile two to the right, (5, 3), holds a
    // breakable or a pod. A range of 3 would reach (6, 3) on open grass.
    Walls openLawn = Walls.forBlasts(
        Collections.nCopies(7, "......."), Map.of(".", WALKABLE));
    TileSet stopsOn = tile -> tile.equals(new Position(5, 3));

    List<BlastCell> cells = BlastCells.from(
        new Position(3, 3), 3, new BlastSurroundings(openLawn, stopsOn));

    assertThat(cells).filteredOn(cell -> cell.direction() == Direction.RIGHT).containsExactly(
        new BlastCell(new Position(4, 3), BlastPart.ARM, Direction.RIGHT),
        new BlastCell(new Position(5, 3), BlastPart.END, Direction.RIGHT));
  }
}
