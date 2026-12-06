package nl.adg.gnomewars.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BreakablesTest {

  private static final Tile WALKABLE = new Tile(null, true, false, false, null);
  private static final Tile HEDGE = new Tile("hedge", false, false, true, null);

  @Test
  void blocks_walking_onto_a_hedge_until_a_blast_destroys_it() {
    // One row: grass, then a hedge at (1, 0). A gnome at x 8 stands half on the hedge.
    Breakables breakables = Breakables.of(List.of(".h"), Map.of(".", WALKABLE, "h", HEDGE));
    Position halfOnTheHedge = new Position(8, 0);

    assertThat(breakables.blocks(halfOnTheHedge)).isTrue();

    breakables.destroy(new Position(1, 0));

    assertThat(breakables.blocks(halfOnTheHedge)).isFalse();
  }

  @Test
  void keeps_the_breakables_in_the_order_they_were_added_as_the_client_does() {
    // Not sorted by row or column, so only the order they were added in gives this order back.
    Breakable pot = new Breakable(new Position(9, 4), "pot");
    Breakable hedge = new Breakable(new Position(2, 7), "hedge");
    Breakable sandcastle = new Breakable(new Position(5, 1), "sandcastle");
    Breakable secondHedge = new Breakable(new Position(11, 3), "hedge");
    Breakables breakables = Breakables.from(List.of(pot, hedge, sandcastle, secondHedge));

    breakables.destroy(hedge.tile());

    assertThat(breakables.all()).containsExactly(pot, sandcastle, secondHedge);
  }
}
