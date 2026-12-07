package nl.adg.gnomewars.rules.scatter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.stream.Collectors;
import nl.adg.gnomewars.rules.ArenaConfig;
import nl.adg.gnomewars.rules.ArenaMap;
import nl.adg.gnomewars.rules.Breakable;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.RandomInts;
import nl.adg.gnomewars.rules.SeededRandom;
import org.junit.jupiter.api.Test;

class ScatterBreakablesTest {

  @Test
  void gives_each_breakable_its_share_of_the_rolls_taking_the_shares_in_the_maps_order() {
    ArenaConfig map = new ArenaConfig(List.of("...."), Map.of(".", hedgeThenPot()));

    List<Breakable> scattered = ScatterBreakables.scatter(map, rolls(24, 25, 49, 50), List.of());

    assertThat(scattered).containsExactly(
        new Breakable(new Position(0, 0), "hedge"),
        new Breakable(new Position(1, 0), "flower_pot"),
        new Breakable(new Position(2, 0), "flower_pot"));
  }

  @Test
  void leaves_start_tiles_tiles_to_keep_clear_and_their_neighbours_empty_without_a_roll() {
    // Start tile 1 at (0, 0) and a tile to keep clear at (5, 0); their neighbours stay empty too,
    // but the diagonal (1, 1) does not. Hedge on 0, pot on 25.
    ArenaConfig map = new ArenaConfig(List.of("1......", "......."), Map.of(".", hedgeThenPot()));
    List<Position> keepClear = List.of(new Position(5, 0));

    List<Breakable> scattered =
        ScatterBreakables.scatter(map, rolls(0, 25, 0, 25, 0, 25, 0), keepClear);

    assertThat(scattered).containsExactly(
        new Breakable(new Position(2, 0), "hedge"),
        new Breakable(new Position(3, 0), "flower_pot"),
        new Breakable(new Position(1, 1), "hedge"),
        new Breakable(new Position(2, 1), "flower_pot"),
        new Breakable(new Position(3, 1), "hedge"),
        new Breakable(new Position(4, 1), "flower_pot"),
        new Breakable(new Position(6, 1), "hedge"));
  }

  @Test
  void rolls_row_by_row_and_only_for_letters_the_map_gives_shares() {
    // Walls and the birdbath have no shares, so only the grass and sand roll: (1, 0), (3, 0), then
    // (1, 1) and (2, 1). The 60 leaves (3, 0) empty, above sandcastle's 50.
    ArenaConfig map = new ArenaConfig(
        List.of("|.b░", "#░.|"), Map.of(".", hedgeThenPot(), "░", Map.of("sandcastle", 50)));

    List<Breakable> scattered = ScatterBreakables.scatter(map, rolls(0, 60, 0, 25), List.of());

    assertThat(scattered).containsExactly(
        new Breakable(new Position(1, 0), "hedge"),
        new Breakable(new Position(1, 1), "sandcastle"),
        new Breakable(new Position(2, 1), "flower_pot"));
  }

  @Test
  void reads_the_backyard_shares_in_the_order_the_json_lists_them_as_the_client_does() {
    // The order decides which roll is which breakable, so it must survive Jackson's reading.
    Map<String, Integer> grassShares = ArenaMap.getConfig().scatter().get(".");

    assertThat(grassShares.keySet()).containsExactly("hedge", "flower_pot");
  }

  @Test
  void scatters_the_same_breakables_over_the_backyard_as_the_client_does_from_the_same_seed() {
    // The client's scatterBreakables gave this for seed 1, keeping the four start tiles clear:
    // h hedge, f flower pot, s sandcastle.
    String clientLayout = """
        +-------#-------+
        |1..h...f..f.f.2|
        |.■⌂⌂f■h■f■h■h■.|
        |fh⌂⌂f.fhh≈≈≈f..|
        |f■h■.■.■.≈≈≈h■.|
        |f..h.hffhh..hfh|
        |.■.■h■.b.■f■f■.|
        |......hh.f....h|
        |.■.■h■.■h■f■h■f|
        |f░░░h..fhf.fh..|
        |.sssh■f■.■.■h■.|
        |3...h.f...hhh.4|
        +-------#-------+""";
    List<Position> starts = List.of(
        new Position(1, 1), new Position(15, 1), new Position(1, 11), new Position(15, 11));

    List<Breakable> scattered =
        ScatterBreakables.scatter(ArenaMap.getConfig(), new SeededRandom(1), starts);

    assertThat(drawnOverTheBackyard(scattered)).isEqualTo(clientLayout);
  }

  /** The backyard's grid with each breakable drawn on its tile by its frame's first letter. */
  private static String drawnOverTheBackyard(List<Breakable> breakables) {
    List<String[]> rows = ArenaMap.getGrid().stream()
        .map(row -> row.codePoints().mapToObj(Character::toString).toArray(String[]::new))
        .toList();
    breakables.forEach(breakable ->
        rows.get(breakable.tile().y())[breakable.tile().x()] = breakable.frame().substring(0, 1));
    return rows.stream().map(row -> String.join("", row)).collect(Collectors.joining("\n"));
  }

  /** Hedge from 0 to 24 and flower pot from 25 to 49, in that order, as the JSON has them. */
  private static Map<String, Integer> hedgeThenPot() {
    Map<String, Integer> shares = new LinkedHashMap<>();
    shares.put("hedge", 25);
    shares.put("flower_pot", 25);
    return shares;
  }

  /** These numbers in turn, ignoring the bound; one roll too many fails the test. */
  private static RandomInts rolls(int... numbers) {
    Queue<Integer> left = new ArrayDeque<>(Arrays.stream(numbers).boxed().toList());
    return bound -> left.remove();
  }
}
