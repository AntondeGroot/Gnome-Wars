package nl.adg.gnomewars.rules.cases;

import jakarta.annotation.Nullable;
import nl.adg.gnomewars.rules.Direction;

/**
 * The same input for `ticks` ticks in a row: the direction held, none to stand, and whether the
 * plant button is held.
 */
record InputRun(int ticks, @Nullable Direction direction, boolean plant) {}
