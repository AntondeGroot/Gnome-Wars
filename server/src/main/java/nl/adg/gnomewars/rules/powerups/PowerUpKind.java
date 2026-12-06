package nl.adg.gnomewars.rules.powerups;

import com.fasterxml.jackson.annotation.JsonProperty;
import nl.adg.gnomewars.rules.GnomeStats;

/**
 * What a power-up gives: a longer blast, one more pod, or a faster walk. Named in
 * shared/rules/power-ups.json as the client names them.
 */
public enum PowerUpKind {
  @JsonProperty("range")
  RANGE,
  @JsonProperty("pod")
  POD,
  @JsonProperty("speed")
  SPEED;

  /** Gives its effect to the gnome with these `stats`. */
  void applyTo(GnomeStats stats) {
    switch (this) {
      case RANGE -> stats.addBlastRange();
      case POD -> stats.addPod();
      case SPEED -> stats.addSpeed();
    }
  }
}
