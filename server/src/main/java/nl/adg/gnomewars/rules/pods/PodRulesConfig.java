package nl.adg.gnomewars.rules.pods;

/**
 * The numbers in shared/rules/pods.json.
 *
 * @param fuseTicks how long a pod lies on the lawn before it bursts
 * @param blastTicks how long its vine cross takes to fade away
 */
public record PodRulesConfig(int fuseTicks, int blastTicks) {}
