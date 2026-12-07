package nl.adg.gnomewars.rules.cases;

import nl.adg.gnomewars.rules.SeededRandom;
import nl.adg.gnomewars.rules.match.Match;

/** Plays a rule case: sets up its match, then gives it the case's inputs from tick 1 on. */
final class RuleCasePlayer {

  private RuleCasePlayer() {}

  static Match play(RuleCase ruleCase) {
    CaseMap map = ruleCase.map();
    Match match = new Match(
        map.arena(), map.tiles(), ruleCase.starts(), new SeededRandom(ruleCase.seed()));
    int tick = 0;
    for (InputRun run : ruleCase.inputs()) {
      for (int inRun = 0; inRun < run.ticks(); inRun++) {
        tick++;
        match.tick(run.direction(), run.plant(), tick);
      }
    }
    return match;
  }
}
