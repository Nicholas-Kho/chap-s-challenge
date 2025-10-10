package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapterFactory;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;

/**
 * Accepts arbitrary RuntimeTypeAdapterFactory adapters during initialization.
 *
 * <p>Extends SerializationStrategy.
 *
 * @author Nick Kho 300664178
 */
public class GsonSerializationStrategy implements SerializationStrategy {
  private final Gson gson;

  /**
   * Instantiates a new Gson serialization strategy.
   *
   * @param typeAdapterFactories the type adapter factories
   */
  public GsonSerializationStrategy(Object... typeAdapterFactories) {
    GsonBuilder builder = new GsonBuilder();
    if (typeAdapterFactories != null) {
      for (Object f : typeAdapterFactories) {
        builder.registerTypeAdapterFactory((TypeAdapterFactory) f);
      }
    }
    this.gson = builder.create();
  }

  /**
   * Instantiates a new Gson serialization strategy.
   *
   * @param gson the gson
   */
  public GsonSerializationStrategy(Gson gson) {
    this.gson = gson;
  }

  public void toJson(Object src, Writer writer, Type typeOfSrc) throws IOException {
    gson.toJson(src, typeOfSrc, writer);
    writer.flush();
  }

  public <R> R fromJson(Reader reader, Type typeOfT) throws IOException {
    return (R) gson.fromJson(reader, typeOfT);
  }
}
