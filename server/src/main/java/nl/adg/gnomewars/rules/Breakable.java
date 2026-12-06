package nl.adg.gnomewars.rules;

/**
 * A hedge, pot or sandcastle still standing: its tile and the atlas frame the client draws it
 * with. The same as the client's Breakable.
 */
public record Breakable(Position tile, String frame) {}
