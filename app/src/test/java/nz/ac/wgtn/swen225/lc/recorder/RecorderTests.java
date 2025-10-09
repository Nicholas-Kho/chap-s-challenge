package nz.ac.wgtn.swen225.lc.recorder;

import org.junit.jupiter.api.Test;

public class RecorderTests {
  private record MoveData(int tick, String information) {}

  @Test
  void testRecordMove() {

    Recorder<Move<MoveData>> testRecorder = new Recorder<>(null, null);
  }
}
