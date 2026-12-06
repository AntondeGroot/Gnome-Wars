package nl.adg.gnomewars.rules.pods;

import static nl.adg.gnomewars.rules.Position.TILE_UNITS;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import nl.adg.gnomewars.rules.Breakables;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Obstacles;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.TileSet;

/**
 * The pods on the lawn and the blasts they burst into, and when the player plants. The same as the
 * client's pods-on-lawn.ts, in the same order: pods in planting order, chains step by step.
 */
public final class PodsOnLawn {

  /** What stops a blast; see Walls.forBlasts. */
  private final Obstacles blastWalls;
  /** What blasts destroy. */
  private final Breakables breakables;
  /** In the order they were planted. */
  private final List<Pod> pods = new ArrayList<>();
  private final List<Blast> blasts = new ArrayList<>();
  /** Pods whose planter hasn't fully stepped off yet: it may still walk off, nobody may walk on. */
  private final Set<Pod> plantersStillOn = new LinkedHashSet<>();
  private boolean plantHeldLastTick;
  private List<Position> destroyed = List.of();
  private List<Blast> burstNow = List.of();

  public PodsOnLawn(Obstacles blastWalls, Breakables breakables) {
    this.blastWalls = blastWalls;
    this.breakables = breakables;
  }

  /** On a lawn without breakables. */
  public PodsOnLawn(Obstacles blastWalls) {
    this(blastWalls, Breakables.none());
  }

  public List<Pod> all() {
    return List.copyOf(pods);
  }

  public List<Blast> allBlasts() {
    return List.copyOf(blasts);
  }

  /** The blasts that burst during the latest update, chained ones included. */
  public List<Blast> burstThisTick() {
    return burstNow;
  }

  /** The tiles whose breakable a blast destroyed during the latest update. */
  public List<Position> destroyedThisTick() {
    return destroyed;
  }

  /** The pods in `gnome`'s way: all of them, except one it planted and hasn't stepped off yet. */
  public Obstacles obstaclesFor(Gnome gnome) {
    return position -> pods.stream()
        .anyMatch(pod -> overlapsTile(position, pod.tile()) && !isStillOn(gnome, pod));
  }

  /**
   * One tick of the pods, after the gnomes moved: planters who stepped off their pod can no longer
   * walk back on, faded blasts go, pods whose fuse ran out burst, then `planter` plants one if the
   * plant button just went down. Bursting first lets a gnome plant again on that same tick.
   */
  public void update(Gnome planter, boolean plantHeld, int tick) {
    forgetPlantersWhoLeft();
    blasts.removeIf(blast -> blast.hasFaded(tick));
    burstPodsOutOfFuse(tick);
    plantOnPress(planter, plantHeld, tick);
  }

  private boolean isStillOn(Gnome gnome, Pod pod) {
    return pod.owner() == gnome && plantersStillOn.contains(pod);
  }

  private void forgetPlantersWhoLeft() {
    plantersStillOn.removeIf(pod -> !overlapsTile(pod.owner().position(), pod.tile()));
  }

  /** Bursts the pods whose fuse ran out, then every pod their blasts reach, and so on: a chain. */
  private void burstPodsOutOfFuse(int tick) {
    BlastSurroundings surroundings = new BlastSurroundings(blastWalls, stoppers());
    List<Blast> newBlasts = new ArrayList<>();
    List<Pod> bursting = pods.stream().filter(pod -> pod.hasBurntOut(tick)).toList();
    while (!bursting.isEmpty()) {
      List<Blast> chained = bursting.stream().map(pod -> Blast.of(pod, surroundings, tick)).toList();
      newBlasts.addAll(chained);
      remove(bursting);
      bursting = pods.stream().filter(pod -> isReachedByAny(chained, pod)).toList();
    }
    // Only after every blast of this tick is worked out, so none reaches past another's breakable.
    destroyed = destroyBreakablesUnder(newBlasts);
    blasts.addAll(newBlasts);
    burstNow = List.copyOf(newBlasts);
  }

  /** What blast arms stop on this tick: breakables, and the pods as they lay when it started. */
  private TileSet stoppers() {
    List<Pod> podsAtStart = List.copyOf(pods);
    return tile -> breakables.has(tile)
        || podsAtStart.stream().anyMatch(pod -> pod.tile().equals(tile));
  }

  private static boolean isReachedByAny(List<Blast> blasts, Pod pod) {
    return blasts.stream().anyMatch(blast -> blast.covers(pod.tile()));
  }

  private void remove(List<Pod> gone) {
    pods.removeAll(gone);
    gone.forEach(plantersStillOn::remove);
  }

  /** Destroys the breakables under `newBlasts`; their tiles, blast by blast, cell by cell. */
  private List<Position> destroyBreakablesUnder(List<Blast> newBlasts) {
    List<Position> destroyedTiles = new ArrayList<>();
    for (Blast blast : newBlasts) {
      for (BlastCell cell : blast.cells()) {
        if (breakables.destroy(cell.tile())) {
          destroyedTiles.add(cell.tile());
        }
      }
    }
    return destroyedTiles;
  }

  /** Plants on the tick the plant button goes down; holding it plants no more. */
  private void plantOnPress(Gnome planter, boolean plantHeld, int tick) {
    boolean pressed = plantHeld && !plantHeldLastTick;
    plantHeldLastTick = plantHeld;
    if (!pressed) {
      return;
    }
    PlantPod.plant(planter, pods, tick).ifPresent(pod -> {
      pods.add(pod);
      plantersStillOn.add(pod);
    });
  }

  /** Whether a one-tile box at `position`, in units, overlaps `tile`. */
  private static boolean overlapsTile(Position position, Position tile) {
    int apartX = Math.abs(position.x() - tile.x() * TILE_UNITS);
    int apartY = Math.abs(position.y() - tile.y() * TILE_UNITS);
    return apartX < TILE_UNITS && apartY < TILE_UNITS;
  }
}
