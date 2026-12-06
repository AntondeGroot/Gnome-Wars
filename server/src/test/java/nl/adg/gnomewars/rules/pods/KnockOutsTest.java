package nl.adg.gnomewars.rules.pods;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.LivesRules;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.Walls;
import org.junit.jupiter.api.Test;

class KnockOutsTest {

  /** An 8 × 8 tile lawn without walls, so a gnome can stand anywhere near its middle. */
  private static final Walls OPEN_LAWN = Walls.of(
      Collections.nCopies(8, "........"),
      Map.of(".", new Tile(null, true, false, false, null)));
  private static final int BURST_AT = 10;

  @Test
  void takes_only_one_life_from_a_gnome_that_stands_in_a_blast_for_its_whole_length() {
    // On tile (2, 3), the blast's centre.
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    Blast blastOnGnome = new Blast(List.of(BlastCell.centre(new Position(2, 3))), BURST_AT);

    for (int tick = BURST_AT; tick < BURST_AT + PodRules.getBlastTicks(); tick++) {
      KnockOuts.hitGnomesInBlasts(List.of(gnome), List.of(blastOnGnome), tick);
    }

    assertThat(gnome.lives().remaining()).isEqualTo(LivesRules.getStartingLives() - 1);
  }

  @Test
  void takes_another_life_from_a_blast_that_comes_once_the_protection_has_run_out() {
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    Blast blastOnGnome = new Blast(List.of(BlastCell.centre(new Position(2, 3))), BURST_AT);
    int protectionEnds = BURST_AT + LivesRules.getProtectedTicks();
    int startingLives = LivesRules.getStartingLives();

    KnockOuts.hitGnomesInBlasts(List.of(gnome), List.of(blastOnGnome), BURST_AT);
    KnockOuts.hitGnomesInBlasts(List.of(gnome), List.of(blastOnGnome), protectionEnds - 1);
    assertThat(gnome.lives().remaining()).isEqualTo(startingLives - 1);

    KnockOuts.hitGnomesInBlasts(List.of(gnome), List.of(blastOnGnome), protectionEnds);
    assertThat(gnome.lives().remaining()).isEqualTo(startingLives - 2);
  }

  @Test
  void puts_a_gnome_out_after_its_last_life_so_it_can_no_longer_walk_or_plant() {
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    Blast blastOnGnome = new Blast(List.of(BlastCell.centre(new Position(2, 3))), BURST_AT);
    // One hit per life, each just as the protection from the one before runs out.
    int lastHit = BURST_AT;
    for (int hit = 0; hit < LivesRules.getStartingLives(); hit++) {
      lastHit = BURST_AT + hit * LivesRules.getProtectedTicks();
      KnockOuts.hitGnomesInBlasts(List.of(gnome), List.of(blastOnGnome), lastHit);
    }

    gnome.move(Direction.RIGHT);

    assertThat(gnome.lives().isOut()).isTrue();
    assertThat(gnome.position()).isEqualTo(new Position(32, 48));
    assertThat(PlantPod.plant(gnome, List.of(), lastHit + 1)).isEmpty();
  }

  @Test
  void hits_a_gnome_only_when_the_tile_under_its_centre_is_in_the_blast_not_just_its_edge() {
    Blast blastOnTileThree = new Blast(
        List.of(new BlastCell(new Position(3, 3), BlastPart.END, Direction.RIGHT)), BURST_AT);
    // Both overlap tile (3, 3), but only the second has its centre on it.
    Gnome mostlyOnTileTwo = new Gnome(new Position(39, 48), OPEN_LAWN);
    Gnome mostlyOnTileThree = new Gnome(new Position(41, 48), OPEN_LAWN);

    KnockOuts.hitGnomesInBlasts(
        List.of(mostlyOnTileTwo, mostlyOnTileThree), List.of(blastOnTileThree), BURST_AT);

    assertThat(mostlyOnTileTwo.lives().remaining()).isEqualTo(LivesRules.getStartingLives());
    assertThat(mostlyOnTileThree.lives().remaining())
        .isEqualTo(LivesRules.getStartingLives() - 1);
  }
}
