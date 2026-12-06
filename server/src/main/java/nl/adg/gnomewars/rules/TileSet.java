package nl.adg.gnomewars.rules;

/** Tiles that hold something, such as a breakable or a pod. Tiles, not units. */
@FunctionalInterface
public interface TileSet {

  boolean has(Position tile);

  /** No tiles at all, such as on an open test lawn. */
  static TileSet none() {
    return tile -> false;
  }
}
