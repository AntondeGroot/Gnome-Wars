package nl.adg.gnomewars.rules.cases;

import java.util.List;
import nl.adg.gnomewars.rules.Position;

/**
 * One shared rule case from shared/rule-cases: a map, where the gnomes start, the seed, the
 * inputs tick by tick, and what the match should look like after them. The client runs the same
 * cases, so both sides must come to the same state.
 *
 * @param starts the gnomes' start tiles, the player first
 */
record RuleCase(
    String name,
    CaseMap map,
    List<Position> starts,
    int seed,
    List<InputRun> inputs,
    ExpectedState expect) {

  /** The name, so a failing case is reported by what it plays. */
  @Override
  public String toString() {
    return name;
  }
}
