package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapterFactory;

/** Accepts arbitrary RuntimeTypeAdapterFactory adapters during intialization. */
public class GsonSerializationStrategy {
  private final Gson gson;

  public GsonSerializationStrategy(Object... typeAdapterFactories) {
    GsonBuilder builder = new GsonBuilder();
    if (typeAdapterFactories != null) {
      for (Object f : typeAdapterFactories) {
        builder.registerTypeAdapterFactory((TypeAdapterFactory) f);
      }
    }
    this.gson = builder.create();
  }
}
