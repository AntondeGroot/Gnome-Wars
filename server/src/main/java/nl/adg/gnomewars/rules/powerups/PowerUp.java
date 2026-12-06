package nl.adg.gnomewars.rules.powerups;

import nl.adg.gnomewars.rules.Position;

/** A power-up lying on the lawn, waiting to be walked over. The same as the client's PowerUp. */
public record PowerUp(Position tile, PowerUpKind kind) {}
