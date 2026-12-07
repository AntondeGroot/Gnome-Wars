package nl.adg.gnomewars.rules.match;

import static nl.adg.gnomewars.rules.Position.TILE_UNITS;

import jakarta.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import nl.adg.gnomewars.rules.ArenaConfig;
import nl.adg.gnomewars.rules.Breakable;
import nl.adg.gnomewars.rules.Breakables;
import nl.adg.gnomewars.rules.Direction;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Obstacles;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.RandomInts;
import nl.adg.gnomewars.rules.Terrain;
import nl.adg.gnomewars.rules.Tile;
import nl.adg.gnomewars.rules.Walls;
import nl.adg.gnomewars.rules.pods.KnockOuts;
import nl.adg.gnomewars.rules.pods.PodsOnLawn;
import nl.adg.gnomewars.rules.powerups.PowerUps;
import nl.adg.gnomewars.rules.scatter.ScatterBreakables;

/**
 * One match in an arena: the gnomes, breakables, pods and power-ups, moved on one tick at a time.
 * The same as the client's Match, so both work out the same match from the same input.
 */
public final class Match {

  private final Breakables breakables;
  /** The player first, then the others. */
  private final List<Gnome> gnomes;
  private final PodsOnLawn pods;
  private final PowerUps powerUps;
  private final Terrain terrain;

  /**
   * @param startTiles where each gnome starts, the player first
   * @param random seeded at match start; decides everything random, such as where breakables are
   *     scattered and which power-ups drop
   */
  public Match(
      ArenaConfig map, Map<String, Tile> tiles, List<Position> startTiles, RandomInts random) {
    List<Breakable> scattered = ScatterBreakables.scatter(map, random, startTiles);
    this.breakables = Breakables.from(
        Stream.concat(Breakables.of(map.grid(), tiles).all().stream(), scattered.stream())
            .toList());
    Obstacles walls = Obstacles.anyOf(Walls.of(map.grid(), tiles), breakables);
    this.gnomes = startTiles.stream().map(tile -> new Gnome(inUnits(tile), walls)).toList();
    this.pods = new PodsOnLawn(Walls.forBlasts(map.grid(), tiles), breakables);
    this.powerUps = new PowerUps(random);
    this.terrain = Terrain.of(map.grid(), tiles);
  }

  public Breakables breakables() {
    return breakables;
  }

  public List<Gnome> gnomes() {
    return gnomes;
  }

  /** The gnome the keys steer. */
  public Gnome player() {
    return gnomes.getFirst();
  }

  public PodsOnLawn pods() {
    return pods;
  }

  public PowerUps powerUps() {
    return powerUps;
  }

  /**
   * One tick of the rules: the player walks or stands, the pods burst and destroy the power-ups
   * they cover, destroyed breakables drop new ones, gnomes take what they stand on, then who got
   * hit. Dropping after destroying lets a dropped power-up survive the blast that broke its hedge.
   */
  public void tick(@Nullable Direction direction, boolean plantHeld, int tick) {
    walkOrStand(direction);
    pods.update(player(), plantHeld, tick);
    powerUps.destroyUnder(pods.burstThisTick());
    powerUps.dropAt(pods.destroyedThisTick());
    powerUps.pickUp(gnomes);
    KnockOuts.hitGnomesInBlasts(gnomes, pods.allBlasts(), tick);
  }

  private void walkOrStand(@Nullable Direction direction) {
    if (direction == null) {
      player().stop();
      return;
    }
    int speedPercent = terrain.speedPercentAt(player().position().nearestTile());
    player().move(direction, pods.obstaclesFor(player()), speedPercent);
  }

  /** A gnome keeps its position in units, not whole tiles. */
  private static Position inUnits(Position tile) {
    return new Position(tile.x() * TILE_UNITS, tile.y() * TILE_UNITS);
  }
}
