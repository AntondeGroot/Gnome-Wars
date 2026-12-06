package nl.adg.gnomewars.rules.pods;

import static nl.adg.gnomewars.rules.GameClock.TICKS_PER_SECOND;
import static nl.adg.gnomewars.rules.Position.TILE_UNITS;
import static nl.adg.gnomewars.rules.Terrain.FULL_SPEED_PERCENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import nl.adg.gnomewars.rules.Breakables;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.Walls;
import org.junit.jupiter.api.Test;

class PodsOnLawnTest {

  private static final Tile WALKABLE = new Tile(null, true, false, false, null);
  private static final Tile HEDGE = new Tile("hedge", false, false, true, null);
  /** An 8 × 8 tile lawn without walls, so a gnome can stand anywhere near its middle. */
  private static final Walls OPEN_LAWN = Walls.of(
      Collections.nCopies(8, "........"), Map.of(".", WALKABLE));
  private static final int PLANTED_AT = 10;
  private static final int BURNT_OUT_AT = PLANTED_AT + PodRules.getFuseTicks();

  @Test
  void stops_two_pods_bursting_on_one_tick_at_the_same_first_breakable_in_a_line() {
    // Hedges at (2, 0) and (2, 1). Pod A, on (0, 1), reaches the hedge at (2, 1) from the left;
    // pod B, on (2, 3), reaches the same hedge from below. Neither reaches the other's pod. If A's
    // blast cleared (2, 1) before B's was worked out, B would grow on to the hedge at (2, 0).
    List<String> grid = List.of(
        "..h.",
        "..h.",
        "....",
        "....");
    Map<String, Tile> tiles = Map.of(".", WALKABLE, "h", HEDGE);
    Breakables breakables = Breakables.of(grid, tiles);
    PodsOnLawn pods = new PodsOnLawn(Walls.forBlasts(grid, tiles), breakables);
    Gnome plantsA = gnomeWithRangeThree(new Position(0, 16), Walls.of(grid, tiles));
    Gnome plantsB = gnomeWithRangeThree(new Position(32, 48), Walls.of(grid, tiles));

    plant(pods, plantsA, PLANTED_AT);
    plant(pods, plantsB, PLANTED_AT);
    pods.update(plantsA, false, BURNT_OUT_AT);

    assertThat(breakables.has(new Position(2, 1))).isFalse();
    assertThat(breakables.has(new Position(2, 0))).isTrue();
  }

  @Test
  void bursts_a_pod_that_a_blast_reaches_on_that_tick_long_before_its_own_fuse_runs_out() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    // Side by side, on tiles (2, 3) and (3, 3): the first pod's blast reaches the second, whose
    // fuse still has a second to go.
    Gnome first = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome second = new Gnome(new Position(48, 48), OPEN_LAWN);

    plant(pods, first, PLANTED_AT);
    plant(pods, second, PLANTED_AT + TICKS_PER_SECOND);
    pods.update(first, false, BURNT_OUT_AT);

    assertThat(pods.all()).isEmpty();
    assertThat(pods.allBlasts()).extracting(Blast::startedAt)
        .containsExactly(BURNT_OUT_AT, BURNT_OUT_AT);
  }

  @Test
  void carries_the_chain_on_to_a_pod_only_the_second_blast_reaches() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    // In a row on tiles (1, 3), (2, 3) and (3, 3), with a range of 1: only the middle pod's blast
    // reaches the last one.
    Gnome first = new Gnome(new Position(16, 48), OPEN_LAWN);
    Gnome middle = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome last = new Gnome(new Position(48, 48), OPEN_LAWN);

    plant(pods, first, PLANTED_AT);
    plant(pods, middle, PLANTED_AT + 1);
    plant(pods, last, PLANTED_AT + 2);
    pods.update(first, false, BURNT_OUT_AT);

    assertThat(pods.all()).isEmpty();
    assertThat(pods.burstThisTick()).extracting(blast -> blast.cells().getFirst().tile())
        .containsExactly(new Position(1, 3), new Position(2, 3), new Position(3, 3));
  }

  @Test
  void leaves_a_pod_out_of_the_blasts_reach_to_its_own_fuse() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    // On tiles (2, 3) and (4, 3), with a range of 1: the first blast stops a tile short.
    Gnome first = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome farOff = new Gnome(new Position(64, 48), OPEN_LAWN);

    plant(pods, first, PLANTED_AT);
    plant(pods, farOff, PLANTED_AT + 2);
    pods.update(first, false, BURNT_OUT_AT);

    assertThat(pods.all()).containsExactly(new Pod(new Position(4, 3), farOff, PLANTED_AT + 2, 1));
    assertThat(pods.allBlasts()).hasSize(1);
  }

  @Test
  void ends_a_blast_arm_on_the_pod_it_reaches_even_with_range_to_spare() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    // On tile (2, 3) with a range of 3, next to a pod on (3, 3). On open grass the right arm
    // would reach (5, 3).
    Gnome first = gnomeWithRangeThree(new Position(32, 48), OPEN_LAWN);
    Gnome second = new Gnome(new Position(48, 48), OPEN_LAWN);

    plant(pods, first, PLANTED_AT);
    plant(pods, second, PLANTED_AT + 1);
    pods.update(first, false, BURNT_OUT_AT);

    Blast firstBlast = pods.allBlasts().getFirst();
    assertThat(firstBlast.cells()).filteredOn(cell -> cell.direction() == Direction.RIGHT)
        .containsExactly(new BlastCell(new Position(3, 3), BlastPart.END, Direction.RIGHT));
  }

  @Test
  void destroys_only_the_first_breakable_in_a_direction_even_with_range_to_spare() {
    // One row: three grass tiles, then hedges at (3, 0) and (4, 0).
    List<String> grid = List.of("...hh");
    Map<String, Tile> tiles = Map.of(".", WALKABLE, "h", HEDGE);
    Breakables breakables = Breakables.of(grid, tiles);
    PodsOnLawn pods = new PodsOnLawn(Walls.forBlasts(grid, tiles), breakables);
    // On tile (1, 0), with a range of 3: enough to reach both hedges.
    Gnome gnome = gnomeWithRangeThree(new Position(16, 0), Walls.of(grid, tiles));

    plant(pods, gnome, PLANTED_AT);
    pods.update(gnome, false, BURNT_OUT_AT);

    assertThat(pods.destroyedThisTick()).containsExactly(new Position(3, 0));
    assertThat(breakables.has(new Position(4, 0))).isTrue();
  }

  @Test
  void destroys_the_first_breakable_in_each_of_the_four_directions_at_once() {
    // A hedge right next to the pod's tile, (2, 2), on every side.
    List<String> grid = List.of(
        ".....",
        "..h..",
        ".h.h.",
        "..h..",
        ".....");
    Map<String, Tile> tiles = Map.of(".", WALKABLE, "h", HEDGE);
    Breakables breakables = Breakables.of(grid, tiles);
    PodsOnLawn pods = new PodsOnLawn(Walls.forBlasts(grid, tiles), breakables);
    Gnome gnome = new Gnome(new Position(32, 32), Walls.of(grid, tiles));

    plant(pods, gnome, PLANTED_AT);
    pods.update(gnome, false, BURNT_OUT_AT);

    assertThat(breakables.all()).isEmpty();
    // In the blast's own order, up, down, left, right, which power-ups will drop in.
    assertThat(pods.destroyedThisTick()).containsExactly(
        new Position(2, 1), new Position(2, 3), new Position(1, 2), new Position(3, 2));
  }

  @Test
  void stops_a_gnome_walking_back_onto_its_pod_once_it_has_stepped_off() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    plant(pods, gnome, PLANTED_AT);

    walkAmongPods(pods, gnome, Direction.RIGHT, TILE_UNITS);
    walkAmongPods(pods, gnome, Direction.LEFT, 1);

    assertThat(gnome.position()).isEqualTo(new Position(32 + TILE_UNITS, 48));
  }

  @Test
  void lets_a_gnome_step_back_onto_its_pod_while_it_is_still_partly_on_it() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    plant(pods, gnome, PLANTED_AT);

    // One unit short of a full tile: still overlapping the pod's tile by one unit.
    walkAmongPods(pods, gnome, Direction.RIGHT, TILE_UNITS - 1);
    walkAmongPods(pods, gnome, Direction.LEFT, TILE_UNITS - 1);

    assertThat(gnome.position()).isEqualTo(new Position(32, 48));
  }

  @Test
  void stops_another_gnome_walking_onto_a_pod_even_while_its_planter_still_stands_on_it() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    Gnome planter = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome neighbour = new Gnome(new Position(64, 48), OPEN_LAWN);
    plant(pods, planter, PLANTED_AT);

    // A tile and one unit left: the last unit would take it onto the pod on (2, 3).
    walkAmongPods(pods, neighbour, Direction.LEFT, TILE_UNITS + 1);

    assertThat(neighbour.position()).isEqualTo(new Position(32 + TILE_UNITS, 48));
  }

  @Test
  void does_not_nudge_a_gnome_round_a_corner_onto_a_pod() {
    // A wall at (3, 2). A gnome walking down over columns 2 and 3 runs into it, and would be
    // nudged left into column 2, where the pod lies on (2, 2).
    Walls cornerLawn = Walls.of(
        List.of(
            ".....",
            ".....",
            "...#."),
        Map.of(".", WALKABLE));
    PodsOnLawn pods = new PodsOnLawn(cornerLawn);
    plant(pods, new Gnome(new Position(32, 32), cornerLawn), PLANTED_AT);
    // Mostly over column 2, partly over column 3, one row above the pod.
    Gnome walker = new Gnome(new Position(36, 16), cornerLawn);

    walkAmongPods(pods, walker, Direction.DOWN, 1);

    assertThat(walker.position()).isEqualTo(new Position(36, 16));
  }

  @Test
  void removes_a_pod_when_its_fuse_runs_out_so_its_gnome_may_plant_there_again_that_tick() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);

    plant(pods, gnome, PLANTED_AT);
    pods.update(gnome, false, BURNT_OUT_AT - 1);
    assertThat(pods.all()).hasSize(1);

    pods.update(gnome, true, BURNT_OUT_AT);
    assertThat(pods.all()).containsExactly(new Pod(new Position(2, 3), gnome, BURNT_OUT_AT, 1));
  }

  @Test
  void bursts_a_pod_as_far_as_its_gnome_could_blast_when_planting_not_after_a_power_up() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);

    plant(pods, gnome, PLANTED_AT);
    gnome.stats().addBlastRange();
    pods.update(gnome, false, BURNT_OUT_AT);

    // A range of 1, as when planted: the centre and one tile each way. A range of 2 would give 9.
    assertThat(pods.allBlasts().getFirst().cells()).hasSize(5);
  }

  @Test
  void plants_once_while_the_plant_button_is_held_and_a_second_pod_needs_a_new_press() {
    PodsOnLawn pods = new PodsOnLawn(OPEN_LAWN);
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    gnome.stats().addPod();

    pods.update(gnome, true, PLANTED_AT);
    // Off the tile it planted on, so a full tile can't be why a second pod is refused. Without
    // updating the pods, so the button stays held all the while.
    IntStream.range(0, TILE_UNITS).forEach(unit -> gnome.move(Direction.RIGHT));
    pods.update(gnome, true, PLANTED_AT + 1);
    assertThat(pods.all()).hasSize(1);

    pods.update(gnome, false, PLANTED_AT + 2);
    pods.update(gnome, true, PLANTED_AT + 3);
    assertThat(pods.all()).hasSize(2);
  }

  /**
   * `gnome` plants a pod on `tick`: the plant button goes up, then down, so it is a new press
   * whoever pressed it last.
   */
  private static void plant(PodsOnLawn pods, Gnome gnome, int tick) {
    pods.update(gnome, false, tick);
    pods.update(gnome, true, tick);
  }

  /**
   * Walks `units` units, one a tick as in the game: each move meets the pods in the way, then the
   * pods update. Ticks count on from just after PLANTED_AT, well before any fuse runs out.
   */
  private static void walkAmongPods(PodsOnLawn pods, Gnome gnome, Direction direction, int units) {
    for (int unit = 1; unit <= units; unit++) {
      gnome.move(direction, pods.obstaclesFor(gnome), FULL_SPEED_PERCENT);
      pods.update(gnome, false, PLANTED_AT + unit);
    }
  }

  /** Range 3: enough to reach past whatever a test expects to stop the arm. */
  private static Gnome gnomeWithRangeThree(Position start, Walls walls) {
    Gnome gnome = new Gnome(start, walls);
    gnome.stats().addBlastRange();
    gnome.stats().addBlastRange();
    return gnome;
  }
}
