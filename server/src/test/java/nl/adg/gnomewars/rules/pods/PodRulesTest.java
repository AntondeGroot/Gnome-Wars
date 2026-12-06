package nl.adg.gnomewars.rules.pods;

import static nl.adg.gnomewars.rules.GameClock.TICKS_PER_SECOND;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PodRulesTest {

  /** The fuse shows green, yellow and pink, one third of it each. */
  private static final int FUSE_FRAMES = 3;

  @Test
  void a_fuse_burns_a_few_seconds_split_evenly_over_its_three_colours() {
    double secondsToBurst = (double) PodRules.getFuseTicks() / TICKS_PER_SECOND;

    assertThat(secondsToBurst).isBetween(1.0, 5.0);
    assertThat(PodRules.getFuseTicks() % FUSE_FRAMES).isZero();
  }

  @Test
  void a_blast_fades_within_a_second_long_before_a_new_fuse_could_burn_out() {
    double secondsToFade = (double) PodRules.getBlastTicks() / TICKS_PER_SECOND;

    assertThat(secondsToFade).isGreaterThan(0.0).isLessThanOrEqualTo(1.0);
    assertThat(PodRules.getBlastTicks()).isLessThan(PodRules.getFuseTicks());
  }
}
