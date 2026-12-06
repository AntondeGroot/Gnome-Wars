package nl.adg.gnomewars.rules.pods;

import java.io.IOException;
import java.io.UncheckedIOException;
import nl.adg.gnomewars.rules.SharedJson;

/** The pod rules the client reads too, from shared/rules/pods.json. */
public final class PodRules {

  private static final PodRulesConfig CONFIG;

  static {
    try {
      CONFIG = SharedJson.read(PodRulesConfig.class, "rules/pods.json");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private PodRules() {}

  /** How many ticks a pod lies on the lawn before it bursts. */
  public static int getFuseTicks() {
    return CONFIG.fuseTicks();
  }

  /** How many ticks a blast's vine cross takes to fade away. */
  public static int getBlastTicks() {
    return CONFIG.blastTicks();
  }
}
