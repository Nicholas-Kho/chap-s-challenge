package nz.ac.wgtn.swen225.lc.domain;

record LockedDoorTile(Keys key, boolean locked) {

  @Override
  boolean isWalkable() {
    return !locked;
  }

  public LockedDoorTile switchState() {
    return key().collected() ? this(true) : this;
  }
}
