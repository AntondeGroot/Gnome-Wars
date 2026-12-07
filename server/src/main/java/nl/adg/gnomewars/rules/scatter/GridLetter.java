package nl.adg.gnomewars.rules.scatter;

import java.util.List;
import java.util.stream.IntStream;
import nl.adg.gnomewars.rules.Position;

/** The letter on one tile of a map's grid. */
record GridLetter(Position tile, String letter) {

  /** Every tile's letter, row by row from the top; rows read by code point, as on the client. */
  static List<GridLetter> allIn(List<String> grid) {
    return IntStream.range(0, grid.size())
        .boxed()
        .flatMap(y -> lettersInRow(grid.get(y), y).stream())
        .toList();
  }

  private static List<GridLetter> lettersInRow(String row, int y) {
    String[] letters = row.codePoints().mapToObj(Character::toString).toArray(String[]::new);
    return IntStream.range(0, letters.length)
        .mapToObj(x -> new GridLetter(new Position(x, y), letters[x]))
        .toList();
  }
}
