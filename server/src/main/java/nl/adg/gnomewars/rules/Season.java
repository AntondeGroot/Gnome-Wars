package nl.adg.gnomewars.rules;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

public enum Season {
  SUMMER("tiles/summer.json");

  private final Map<String, Tile> tiles;

  Season(String path) {
    this.tiles = readTiles(path);
  }

  private static Map<String, Tile> readTiles(String path) {
    try {
      return Map.copyOf(SharedJson.read(new TypeReference<Map<String, Tile>>() {}, path));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public Map<String, Tile> tiles() {
    return tiles;
  }
}
