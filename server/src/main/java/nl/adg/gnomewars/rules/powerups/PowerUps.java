package nl.adg.gnomewars.rules.powerups;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import nl.adg.gnomewars.rules.Gnome;
import nl.adg.gnomewars.rules.Position;
import nl.adg.gnomewars.rules.RandomInts;
import nl.adg.gnomewars.rules.pods.Blast;

/**
 * The power-ups lying on the lawn: dropped by destroyed breakables, taken by walking over them, and
 * destroyed by a blast that bursts over them. The same as the client's PowerUps.
 */
public final class PowerUps {

  private static final int PERCENT = 100;

  /** Seeded at match start, so every client drops the same power-ups. */
  private final RandomInts random;
  /** In the order they dropped. */
  private final List<PowerUp> lying = new ArrayList<>();

  public PowerUps(RandomInts random) {
    this.random = random;
  }

  public List<PowerUp> all() {
    return List.copyOf(lying);
  }

  /**
   * Destroys the power-ups that blasts bursting this tick cover. Call it before dropAt, so a
   * power-up that a breakable drops survives the blast that broke it.
   */
  public void destroyUnder(List<Blast> newBlasts) {
    lying.removeIf(powerUp -> newBlasts.stream().anyMatch(blast -> blast.covers(powerUp.tile())));
  }

  /**
   * Where breakables were just destroyed, in that order: each drops a power-up dropPercent of the
   * time. A tile that drops one takes a second number, for its kind.
   */
  public void dropAt(List<Position> tiles) {
    List<PowerUpKind> kinds = PowerUpRules.getKinds();
    for (Position tile : tiles) {
      if (random.nextInt(PERCENT) < PowerUpRules.getDropPercent()) {
        lying.add(new PowerUp(tile, kinds.get(random.nextInt(kinds.size()))));
      }
    }
  }

  /**
   * Every gnome still in whose centre is on a power-up takes it. Gnomes go in player order, so on a
   * tie the lower player number gets it.
   */
  public void pickUp(List<Gnome> gnomes) {
    for (Gnome gnome : gnomes) {
      if (!gnome.lives().isOut()) {
        lyingOn(gnome.position().nearestTile()).ifPresent(taken -> take(gnome, taken));
      }
    }
  }

  private Optional<PowerUp> lyingOn(Position tile) {
    return lying.stream().filter(powerUp -> powerUp.tile().equals(tile)).findFirst();
  }

  private void take(Gnome gnome, PowerUp taken) {
    taken.kind().applyTo(gnome.stats());
    lying.remove(taken);
  }
}
