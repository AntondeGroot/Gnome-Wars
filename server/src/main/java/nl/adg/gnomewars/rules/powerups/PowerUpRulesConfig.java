package nl.adg.gnomewars.rules.powerups;

import java.util.List;

/**
 * The numbers in shared/rules/power-ups.json.
 *
 * @param dropPercent how often a destroyed breakable drops a power-up, out of 100
 * @param kinds the kinds a drop picks from, in this order
 */
public record PowerUpRulesConfig(int dropPercent, List<PowerUpKind> kinds) {}
