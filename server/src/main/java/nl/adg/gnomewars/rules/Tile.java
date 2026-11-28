package nl.adg.gnomewars.rules;

import jakarta.annotation.Nullable;

public record Tile(
    @Nullable String frame,
    boolean walkable,
    boolean blastsCross,
    boolean breakable,
    @Nullable Integer speedPercent
) {}
