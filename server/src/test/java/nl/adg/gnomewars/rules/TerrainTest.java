package nl.adg.gnomewars.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class TerrainTest {

  @Test
  void slows_a_gnome_to_the_sandbox_speed_and_keeps_full_speed_on_grass() {
    // Grass, then sandbox, as in summer.json: grass has no speedPercent, the sandbox 50.
    Terrain terrain = Terrain.of(List.of(".░"), Map.of(
        ".", new Tile(null, true, false, false, null),
        "░", new Tile("sandbox", true, false, false, 50)));

    assertThat(terrain.speedPercentAt(new Position(0, 0))).isEqualTo(100);
    assertThat(terrain.speedPercentAt(new Position(1, 0))).isEqualTo(50);
  }

  @Test
  void keeps_full_speed_outside_the_arena_and_on_a_letter_without_a_tile() {
    // One sandbox tile, then a letter the tiles don't know. Off the edges and on 'x' nothing
    // slows a gnome down, and nothing throws either.
    Terrain terrain = Terrain.of(List.of("░x"), Map.of(
        "░", new Tile("sandbox", true, false, false, 50)));

    List<Integer> speedPercents = Stream.of(
            new Position(1, 0), new Position(-1, 0), new Position(2, 0),
            new Position(0, -1), new Position(0, 1))
        .map(terrain::speedPercentAt)
        .toList();

    assertThat(speedPercents).containsOnly(100);
  }
}
