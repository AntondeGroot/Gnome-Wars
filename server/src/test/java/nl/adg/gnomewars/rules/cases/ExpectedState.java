package nl.adg.gnomewars.rules.cases;

import jakarta.annotation.Nullable;
import java.util.List;
import nl.adg.gnomewars.rules.Breakable;
import nl.adg.gnomewars.rules.powerups.PowerUp;

/**
 * What a case expects after its inputs. A section left out of the JSON is null and not checked,
 * so a case lists only what it is about. Lists are in the match's own order.
 */
record ExpectedState(
    @Nullable List<GnomeState> gnomes,
    @Nullable List<Breakable> breakables,
    @Nullable List<PodState> pods,
    @Nullable List<PowerUp> powerUps) {}
