package nz.ac.wgtn.swen225.lc.recorder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;

/**
 * Base Serialization Interface with no implementation.
 *
 * @author Nick Kho 300664178
 */
public interface SerializationStrategy {
  void toJson(Object src, Writer writer, Type typeOfSrc) throws IOException;

  <R> R fromJson(Reader reader, Type typeOfT) throws IOException;
}
