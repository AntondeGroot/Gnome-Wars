package nl.adg.gnomewars.rules.cases;

import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.pods.Pod;

/** What a case checks of a pod: its tile and the tick it was planted on. */
record PodState(Position tile, int plantedAt) {

  static PodState of(Pod pod) {
    return new PodState(pod.tile(), pod.plantedAt());
  }
}
