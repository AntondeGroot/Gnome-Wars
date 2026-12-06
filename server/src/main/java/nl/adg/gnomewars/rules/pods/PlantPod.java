package nl.adg.gnomewars.rules.pods;

import java.util.List;
import java.util.Optional;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;

/** Whether, and where, a gnome may plant a pod. The same as the client's plant-pod.ts. */
public final class PlantPod {

  private PlantPod() {}

  /**
   * A pod planted by `gnome` on `tick`, on the tile it mostly covers; empty when it may not plant
   * one: it is out, it already has as many pods out as its limit, or a pod already lies on its
   * tile. The caller adds the pod.
   */
  public static Optional<Pod> plant(Gnome gnome, List<Pod> pods, int tick) {
    Position tile = gnome.position().nearestTile();
    boolean atLimit = podsOwnedBy(gnome, pods) >= gnome.stats().getPodLimit();
    if (gnome.lives().isOut() || atLimit || isTaken(tile, pods)) {
      return Optional.empty();
    }
    return Optional.of(new Pod(tile, gnome, tick, gnome.stats().getBlastRange()));
  }

  private static long podsOwnedBy(Gnome gnome, List<Pod> pods) {
    return pods.stream().filter(pod -> pod.owner() == gnome).count();
  }

  private static boolean isTaken(Position tile, List<Pod> pods) {
    return pods.stream().anyMatch(pod -> pod.tile().equals(tile));
  }
}
