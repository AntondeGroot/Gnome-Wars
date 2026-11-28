package nl.adg.gnomewars.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SeasonTest {

  @Test
  void reads_what_summer_says_about_the_sandbox_and_the_pond() {
    Map<String, Tile> tiles = Season.SUMMER.tiles();

    // The sandbox slows gnomes to half speed; the pond stops gnomes, but not blasts.
    assertThat(tiles.get("░")).isEqualTo(new Tile("sandbox", true, false, false, 50));
    assertThat(tiles.get("≈")).isEqualTo(new Tile("pond", false, true, false, null));
  }

  @Test
  void has_a_tile_for_every_letter_in_the_backyard() {
    // By code point, as the client reads rows, so '░' and '≈' are one letter each.
    List<String> lettersInGrid = ArenaMap.getGrid().stream()
        .flatMap(row -> row.codePoints().mapToObj(Character::toString))
        .distinct()
        .toList();

    assertThat(Season.SUMMER.tiles()).containsKeys(lettersInGrid.toArray(String[]::new));
  }

  @Test
  void leaves_out_what_a_tile_does_not_say() {
    // Grass only says "walkable": no frame, no speed, and the other flags off.
    Tile grass = Season.SUMMER.tiles().get(".");

    assertThat(grass).isEqualTo(new Tile(null, true, false, false, null));
  }
}
