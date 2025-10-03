package nz.ac.wgtn.swen225.lc.domain;

sealed interface Actor permits Chap {

  public static Chap getChap(List<Actor> actors) {
    for (Actor actor : actors) {
      if (actor instanceof Chap c) {
        chap = c;
      }
    }
    return c;
  }
}
