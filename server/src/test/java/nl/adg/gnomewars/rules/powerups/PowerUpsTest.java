package nl.adg.gnomewars.rules.powerups;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.RandomInts;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.Walls;
import nl.adg.gnomewars.rules.pods.Blast;
import nl.adg.gnomewars.rules.pods.BlastCell;
import nl.adg.gnomewars.rules.pods.BlastPart;
import org.junit.jupiter.api.Test;

class PowerUpsTest {

  /** An 8 × 8 tile lawn without walls, so a gnome can stand anywhere near its middle. */
  private static final Walls OPEN_LAWN = Walls.of(
      Collections.nCopies(8, "........"),
      Map.of(".", new Tile(null, true, false, false, null)));
  /** "Random" numbers that are always 0: every breakable drops one, of the first kind (range). */
  private static final RandomInts ALWAYS_ZERO = bound -> 0;

  @Test
  void gives_a_power_up_two_gnomes_reach_on_the_same_tick_to_the_lower_player_number() {
    PowerUps powerUps = new PowerUps(ALWAYS_ZERO);
    // Players 1 and 2, both with their centre on tile (2, 3), the second from the right.
    Gnome playerOne = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome playerTwo = new Gnome(new Position(39, 48), OPEN_LAWN);
    int startingRange = playerOne.stats().getBlastRange();
    powerUps.dropAt(List.of(new Position(2, 3)));

    powerUps.pickUp(List.of(playerOne, playerTwo));

    assertThat(playerOne.stats().getBlastRange()).isEqualTo(startingRange + 1);
    assertThat(playerTwo.stats().getBlastRange()).isEqualTo(startingRange);
    assertThat(powerUps.all()).isEmpty();
  }

  @Test
  void drops_a_power_up_only_when_the_roll_out_of_100_is_below_drop_percent() {
    int dropPercent = PowerUpRules.getDropPercent();
    // First tile: a roll just below dropPercent, then kind 2 (speed). Second: a roll of exactly
    // dropPercent, so nothing, and no number for a kind. Third: a roll of 0, then kind 1 (pod).
    PowerUps powerUps = new PowerUps(rolls(dropPercent - 1, 2, dropPercent, 0, 1));

    powerUps.dropAt(List.of(new Position(2, 3), new Position(5, 3), new Position(6, 3)));

    assertThat(powerUps.all()).containsExactly(
        new PowerUp(new Position(2, 3), PowerUpKind.SPEED),
        new PowerUp(new Position(6, 3), PowerUpKind.POD));
  }

  @Test
  void destroys_a_power_up_a_blast_bursts_over_and_leaves_the_others() {
    PowerUps powerUps = new PowerUps(ALWAYS_ZERO);
    powerUps.dropAt(List.of(new Position(3, 3), new Position(6, 3)));
    Blast blastOverTheFirst = new Blast(
        List.of(new BlastCell(new Position(3, 3), BlastPart.END, Direction.RIGHT)), 10);

    powerUps.destroyUnder(List.of(blastOverTheFirst));

    assertThat(powerUps.all())
        .containsExactly(new PowerUp(new Position(6, 3), PowerUpKind.RANGE));
  }

  /** "Random" numbers that come in the given order, then 0. */
  private static RandomInts rolls(int... numbers) {
    Queue<Integer> left = new ArrayDeque<>(Arrays.stream(numbers).boxed().toList());
    return bound -> left.isEmpty() ? 0 : left.remove();
  }
}
