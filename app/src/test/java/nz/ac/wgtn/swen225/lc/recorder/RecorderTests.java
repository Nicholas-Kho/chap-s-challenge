package nz.ac.wgtn.swen225.lc.recorder;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import org.junit.jupiter.api.Test;

public class RecorderTests {
  private record TestMoveData(int tick, String information) {}

  private Recorder<Move<TestMoveData>> createTestRecorder() {
    SerializationStrategy serializer = new GsonSerializationStrategy();
    Type listType = new TypeToken<List<TestMoveData>>() {}.getType();
    return new Recorder<Move<TestMoveData>>(serializer, listType);
  }

  @Test
  void testRecordMove() {

    Recorder<Move<TestMoveData>> testRecorder = new Recorder<>(null, null);
  }
}
