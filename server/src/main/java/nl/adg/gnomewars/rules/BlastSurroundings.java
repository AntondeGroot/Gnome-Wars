package nl.adg.gnomewars.rules;

/**
 * What a blast meets on its way.
 *
 * @param walls stop an arm before them; see Walls.forBlasts
 * @param stopsOn stop an arm on them: breakables and other pods. The vine reaches the first one in
 *     each direction, and no further.
 */
public record BlastSurroundings(Obstacles walls, TileSet stopsOn) {}
