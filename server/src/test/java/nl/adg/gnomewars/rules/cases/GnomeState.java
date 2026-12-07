package nl.adg.gnomewars.rules.cases;

import nl.adg.gnomewars.rules.Gnome;

/** What a case checks of a gnome: where it is, in units, and its lives left. */
record GnomeState(int x, int y, int lives) {

  static GnomeState of(Gnome gnome) {
    return new GnomeState(gnome.position().x(), gnome.position().y(), gnome.lives().remaining());
  }
}
