package nl.adg.gnomewars.rules;

/** Whole random numbers, such as from SeededRandom. Tests can hand in numbers of their own. */
@FunctionalInterface
public interface RandomInts {

  /** A whole number from 0 up to, but not including, {@code bound}. */
  int nextInt(int bound);
}
