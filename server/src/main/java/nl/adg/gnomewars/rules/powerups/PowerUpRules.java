package nl.adg.gnomewars.rules.powerups;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import nl.adg.gnomewars.rules.SharedJson;

/** The power-up rules the client reads too, from shared/rules/power-ups.json. */
public final class PowerUpRules {

  private static final PowerUpRulesConfig CONFIG;

  static {
    try {
      CONFIG = SharedJson.read(PowerUpRulesConfig.class, "rules/power-ups.json");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private PowerUpRules() {}

  /** How often a destroyed breakable drops a power-up, out of 100. */
  public static int getDropPercent() {
    return CONFIG.dropPercent();
  }

  /** The kinds a drop picks from, in the order the random number picks by. */
  public static List<PowerUpKind> getKinds() {
    return List.copyOf(CONFIG.kinds());
  }
}
