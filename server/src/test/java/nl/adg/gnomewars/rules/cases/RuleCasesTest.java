package nl.adg.gnomewars.rules.cases;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import nl.adg.gnomewars.rules.SharedJson;
import nl.adg.gnomewars.rules.match.Match;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Runs the shared rule cases, which the client's rule-cases.spec.ts runs too. */
class RuleCasesTest {

  /** The files under shared/rule-cases; the client lists the same ones. */
  private static final List<String> CASE_FILES = List.of("match.json");

  @ParameterizedTest(name = "{0}")
  @MethodSource("allCases")
  void comes_to_the_state_the_shared_case_expects(RuleCase ruleCase) {
    Match match = RuleCasePlayer.play(ruleCase);
    ExpectedState expect = ruleCase.expect();

    if (expect.gnomes() != null) {
      assertThat(match.gnomes()).map(GnomeState::of).containsExactlyElementsOf(expect.gnomes());
    }
    if (expect.breakables() != null) {
      assertThat(match.breakables().all()).containsExactlyElementsOf(expect.breakables());
    }
    if (expect.pods() != null) {
      assertThat(match.pods().all()).map(PodState::of).containsExactlyElementsOf(expect.pods());
    }
    if (expect.powerUps() != null) {
      assertThat(match.powerUps().all()).containsExactlyElementsOf(expect.powerUps());
    }
  }

  static List<RuleCase> allCases() {
    return CASE_FILES.stream().flatMap(file -> casesIn(file).stream()).toList();
  }

  private static List<RuleCase> casesIn(String file) {
    try {
      return SharedJson.read(new TypeReference<List<RuleCase>>() {}, "rule-cases/" + file);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
