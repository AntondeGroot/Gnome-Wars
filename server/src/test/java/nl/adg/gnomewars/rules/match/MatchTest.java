package nl.adg.gnomewars.rules.match;

import static nl.adg.gnomewars.rules.Position.TILE_UNITS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import nl.adg.gnomewars.rules.ArenaConfig;
import nl.adg.gnomewars.rules.Breakable;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.LivesRules;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.RandomInts;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.pods.PodRules;
import nl.adg.gnomewars.rules.powerups.PowerUp;
import nl.adg.gnomewars.rules.powerups.PowerUpKind;
import org.junit.jupiter.api.Test;

class MatchTest {

  /** "Random" numbers that are always 0: every breakable drops one, of the first kind (range). */
  private static final RandomInts ALWAYS_ZERO = bound -> 0;
  private static final Tile GRASS = new Tile(null, true, false, false, null);
  private static final Tile HEDGE = new Tile("hedge", false, false, true, null);
  /** Sand keeps half a gnome's speed. */
  private static final Tile SAND = new Tile(null, true, false, false, 50);
  private static final int PLANTED_AT = 10;
  private static final int BURNT_OUT_AT = PLANTED_AT + PodRules.getFuseTicks();

  @Test
  void plays_a_scripted_match_plant_walk_away_the_blast_breaks_a_hedge_and_a_power_up_drops() {
    // The player on (0, 0), a hedge next to it on (1, 0); two tiles down is out of the blast.
    ArenaConfig hedgeCorner = new ArenaConfig(List.of(".h", "..", ".."), null);
    Match match = new Match(
        hedgeCorner, Map.of(".", GRASS, "h", HEDGE), List.of(new Position(0, 0)), ALWAYS_ZERO);

    match.tick(null, true, PLANTED_AT);
    // At 30 units a second, one unit a tick: two tiles down takes 32 ticks, well within the fuse.
    IntStream.rangeClosed(1, 2 * TILE_UNITS)
        .forEach(tick -> match.tick(Direction.DOWN, false, PLANTED_AT + tick));
    IntStream.range(PLANTED_AT + 2 * TILE_UNITS + 1, BURNT_OUT_AT + 1)
        .forEach(tick -> match.tick(null, false, tick));

    assertThat(match.player().position()).isEqualTo(new Position(0, 2 * TILE_UNITS));
    assertThat(match.breakables().all()).isEmpty();
    assertThat(match.pods().all()).isEmpty();
    assertThat(match.powerUps().all())
        .containsExactly(new PowerUp(new Position(1, 0), PowerUpKind.RANGE));
    assertThat(match.player().lives().remaining()).isEqualTo(LivesRules.getStartingLives());
  }

  @Test
  void walks_a_gnome_on_sand_at_the_speed_percent_the_map_gives_sand() {
    // One row of sand: the player starts on (0, 0), at 30 units a second.
    ArenaConfig sandRow = new ArenaConfig(List.of("░░░░░"), null);
    Match match = new Match(sandRow, Map.of("░", SAND), List.of(new Position(0, 0)), ALWAYS_ZERO);

    IntStream.rangeClosed(1, 4).forEach(tick -> match.tick(Direction.RIGHT, false, tick));

    // Half of the 4 units it would walk in 4 ticks on grass.
    assertThat(match.player().position()).isEqualTo(new Position(2, 0));
  }

  @Test
  void slows_a_gnome_down_only_once_the_tile_under_its_centre_is_sand() {
    // Grass on (0, 0) and (1, 0), sand from (2, 0). The player starts on (1, 0), at x = 16.
    ArenaConfig grassThenSand = new ArenaConfig(List.of("..░░░"), null);
    Match match = new Match(
        grassThenSand, Map.of(".", GRASS, "░", SAND), List.of(new Position(1, 0)), ALWAYS_ZERO);

    List<Integer> xAfterEachTick = IntStream.rangeClosed(1, 10)
        .mapToObj(tick -> {
          match.tick(Direction.RIGHT, false, tick);
          return match.player().position().x();
        })
        .toList();

    // Already partly on the sand from x = 17, but at full speed until x = 24, where its centre
    // crosses onto (2, 0). Then 1 unit every other tick.
    assertThat(xAfterEachTick).containsExactly(17, 18, 19, 20, 21, 22, 23, 24, 24, 25);
  }

  @Test
  void takes_one_life_from_a_player_who_stays_on_their_pod_however_long_the_blast_lasts() {
    ArenaConfig lawn = new ArenaConfig(List.of("..."), null);
    Match match = new Match(lawn, Map.of(".", GRASS), List.of(new Position(0, 0)), ALWAYS_ZERO);

    match.tick(null, true, PLANTED_AT);
    // Standing still through the fuse and every tick of the blast, until it fades.
    IntStream.rangeClosed(PLANTED_AT + 1, BURNT_OUT_AT + PodRules.getBlastTicks())
        .forEach(tick -> match.tick(null, false, tick));

    assertThat(match.player().lives().remaining()).isEqualTo(LivesRules.getStartingLives() - 1);
  }

  @Test
  void hits_a_player_who_walks_into_a_blast_ticks_after_it_burst() {
    // The pod on (0, 0) blasts (0, 0) and (1, 0); the player waits on (2, 0), just out of reach.
    ArenaConfig lawn = new ArenaConfig(List.of("...."), null);
    Match match = new Match(lawn, Map.of(".", GRASS), List.of(new Position(0, 0)), ALWAYS_ZERO);
    match.tick(null, true, PLANTED_AT);
    IntStream.rangeClosed(PLANTED_AT + 1, PLANTED_AT + 2 * TILE_UNITS)
        .forEach(tick -> match.tick(Direction.RIGHT, false, tick));
    IntStream.rangeClosed(PLANTED_AT + 2 * TILE_UNITS + 1, BURNT_OUT_AT)
        .forEach(tick -> match.tick(null, false, tick));
    int livesWhenItBurst = match.player().lives().remaining();

    // 9 units left, to x = 23, puts its centre on (1, 0), while the blast still burns there.
    IntStream.rangeClosed(BURNT_OUT_AT + 1, BURNT_OUT_AT + 9)
        .forEach(tick -> match.tick(Direction.LEFT, false, tick));

    assertThat(livesWhenItBurst).isEqualTo(LivesRules.getStartingLives());
    assertThat(match.player().lives().remaining()).isEqualTo(LivesRules.getStartingLives() - 1);
  }

  @Test
  void keeps_the_maps_own_breakables_before_the_scattered_ones_as_the_client_does() {
    // The map's own hedge on (5, 0) comes after the grass, yet first. Rolls of 0 scatter hedges on
    // the grass, apart from the player's start (0, 0) and the tile next to it.
    ArenaConfig hedgeAtTheEnd =
        new ArenaConfig(List.of(".....h"), Map.of(".", Map.of("hedge", 100)));
    Match match = new Match(
        hedgeAtTheEnd, Map.of(".", GRASS, "h", HEDGE), List.of(new Position(0, 0)), ALWAYS_ZERO);

    assertThat(match.breakables().all()).extracting(Breakable::tile).containsExactly(
        new Position(5, 0), new Position(2, 0), new Position(3, 0), new Position(4, 0));
  }
}
