package nl.adg.gnomewars.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class GnomeTest {

  /** An 8 × 8 tile lawn without walls, so a gnome near its middle can walk freely. */
  private static final Walls OPEN_LAWN = Walls.of(
      Collections.nCopies(8, "........"),
      Map.of(".", new Tile(null, true, false, false, null)));
  /** A start tile at tile × 16, away from the edges. */
  private static final Position START = new Position(32, 48);

  @Test
  void walks_units_per_second_over_30_a_tick_at_a_higher_speed_keeping_the_rest_for_later() {
    Gnome gnome = new Gnome(START, OPEN_LAWN);
    gnome.stats().addSpeed(); // 40 units a second: 1⅓ units a tick

    List<Integer> xAfterEachTick = IntStream.rangeClosed(1, 6)
        .mapToObj(tick -> {
          gnome.move(Direction.RIGHT);
          return gnome.position().x();
        })
        .toList();

    assertThat(xAfterEachTick).containsExactly(33, 34, 36, 37, 38, 40);
  }

  @Test
  void steps_exactly_one_unit_along_one_axis_per_move() {
    assertThat(positionAfterMoving(Direction.UP)).isEqualTo(new Position(32, 47));
    assertThat(positionAfterMoving(Direction.DOWN)).isEqualTo(new Position(32, 49));
    assertThat(positionAfterMoving(Direction.LEFT)).isEqualTo(new Position(31, 48));
    assertThat(positionAfterMoving(Direction.RIGHT)).isEqualTo(new Position(33, 48));
  }

  @Test
  void keeps_only_the_speed_percent_of_its_speed_on_slow_ground() {
    // At base speed, 1 unit a tick; on sand at 50%, half a unit, so a unit every other tick.
    Gnome gnome = new Gnome(START, OPEN_LAWN);
    Obstacles noPods = position -> false;
    int sandPercent = 50;

    List<Integer> xAfterEachTick = IntStream.rangeClosed(1, 4)
        .mapToObj(tick -> {
          gnome.move(Direction.RIGHT, noPods, sandPercent);
          return gnome.position().x();
        })
        .toList();

    assertThat(xAfterEachTick).containsExactly(32, 33, 33, 34);
  }

  @Test
  void stops_at_a_wall_turned_that_way_and_drops_the_speed_it_had_left() {
    // In the last column of the lawn: right of it is the edge, which blocks like a wall.
    Gnome gnome = new Gnome(new Position(112, 48), OPEN_LAWN);
    gnome.stats().addSpeed(); // 40 units a second: ⅓ unit left over every tick

    gnome.move(Direction.RIGHT);
    gnome.move(Direction.RIGHT);
    Position againstTheWall = gnome.position();
    Direction facingTheWall = gnome.facing();
    gnome.move(Direction.LEFT);

    assertThat(againstTheWall).isEqualTo(new Position(112, 48));
    assertThat(facingTheWall).isEqualTo(Direction.RIGHT);
    // 1 unit, as from a standstill. Had it kept its ⅔ unit left over, it would walk 2.
    assertThat(gnome.position()).isEqualTo(new Position(111, 48));
  }

  @Test
  void stops_at_a_pod_just_as_at_a_wall() {
    // A pod on the tile right of START, on the open lawn, where only the pod is in the way.
    Gnome gnome = new Gnome(START, OPEN_LAWN);
    Position podTile = new Position(3, 3);
    Obstacles pods = position -> position.tilesUnder().contains(podTile);

    gnome.move(Direction.RIGHT, pods, Terrain.FULL_SPEED_PERCENT);

    assertThat(gnome.position()).isEqualTo(START);
  }

  /** Where a gnome at base speed ends up after one move from START. */
  private static Position positionAfterMoving(Direction direction) {
    Gnome gnome = new Gnome(START, OPEN_LAWN);
    gnome.move(direction);
    return gnome.position();
  }
}
