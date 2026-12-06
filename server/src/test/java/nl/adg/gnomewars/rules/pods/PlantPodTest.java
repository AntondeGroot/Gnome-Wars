package nl.adg.gnomewars.rules.pods;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.Walls;
import org.junit.jupiter.api.Test;

class PlantPodTest {

  /** An 8 × 8 tile lawn without walls, so a gnome can stand anywhere near its middle. */
  private static final Walls OPEN_LAWN = Walls.of(
      Collections.nCopies(8, "........"),
      Map.of(".", new Tile(null, true, false, false, null)));

  @Test
  void plants_on_the_tile_the_gnome_overlaps_most_and_on_the_next_one_when_exactly_halfway() {
    // Tile 2 runs from x 32 to 47, tile 3 from 48; at x 40 the gnome is half on each.
    assertThat(tileOfPodPlantedAt(39)).isEqualTo(new Position(2, 3));
    assertThat(tileOfPodPlantedAt(40)).isEqualTo(new Position(3, 3));
    assertThat(tileOfPodPlantedAt(41)).isEqualTo(new Position(3, 3));
  }

  @Test
  void refuses_a_pod_once_the_gnome_has_its_limit_out_counting_only_its_own_pods() {
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome neighbour = new Gnome(new Position(80, 80), OPEN_LAWN);
    // Pods on tiles away from the gnome, so only the limit can refuse it.
    List<Pod> neighboursPods = podsAlongTheTopRow(neighbour, 0, gnome.stats().getPodLimit());
    List<Pod> ownPods = podsAlongTheTopRow(gnome, 4, gnome.stats().getPodLimit());

    assertThat(PlantPod.plant(gnome, neighboursPods, 10)).isPresent();
    assertThat(PlantPod.plant(gnome, ownPods, 10)).isEmpty();
  }

  @Test
  void refuses_a_second_pod_on_a_tile_that_already_has_one_even_a_neighbours() {
    // The gnome stands on tile (2, 3); its neighbour, a tile to the right, planted there.
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    Gnome neighbour = new Gnome(new Position(48, 48), OPEN_LAWN);
    Pod neighboursPodUnderGnome = new Pod(new Position(2, 3), neighbour, 0, 1);

    assertThat(PlantPod.plant(gnome, List.of(neighboursPodUnderGnome), 10)).isEmpty();
  }

  @Test
  void records_who_planted_the_pod_on_which_tick_and_how_far_it_will_burst() {
    Gnome gnome = new Gnome(new Position(32, 48), OPEN_LAWN);
    gnome.stats().addBlastRange(); // 2, so the range can't be the starting value by chance

    Pod pod = PlantPod.plant(gnome, List.of(), 42).orElseThrow();

    assertThat(pod).isEqualTo(new Pod(new Position(2, 3), gnome, 42, 2));
  }

  /** `count` pods of `owner`'s, side by side in row 0 from column `firstColumn`. */
  private static List<Pod> podsAlongTheTopRow(Gnome owner, int firstColumn, int count) {
    return IntStream.range(firstColumn, firstColumn + count)
        .mapToObj(column -> new Pod(new Position(column, 0), owner, 0, 1))
        .toList();
  }

  private static Position tileOfPodPlantedAt(int x) {
    Gnome gnome = new Gnome(new Position(x, 48), OPEN_LAWN);
    return PlantPod.plant(gnome, List.of(), 10).orElseThrow().tile();
  }
}
