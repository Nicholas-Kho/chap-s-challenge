package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A factory for handling polymorphic types in Gson by injecting a "type" field into the JSON that
 * stores the concrete subtype name.
 *
 * <p>Example: RuntimeTypeAdapterFactory.of(Tile.class, "type") .registerSubtype(FloorTile.class,
 * "FloorTile") .registerSubtype(WallTile.class, "WallTile");
 *
 * <p>Source:
 * https://github.com/google/gson/blob/master/extras/src/main/java/com/google/gson/typeadapters/RuntimeTypeAdapterFactory.java
 *
 * @param <T> the type parameter
 * @author Nick Kho 300664178
 */
public final class RuntimeTypeAdapterFactory<T> implements TypeAdapterFactory {
  private final Class<?> baseType;
  private final String typeFieldName;
  private final Map<String, Class<?>> labelToSubtype = new LinkedHashMap<>();
  private final Map<Class<?>, String> subtypeToLabel = new LinkedHashMap<>();

  private RuntimeTypeAdapterFactory(Class<?> baseType, String typeFieldName) {
    if (typeFieldName == null || baseType == null) {
      throw new NullPointerException();
    }
    this.baseType = baseType;
    this.typeFieldName = typeFieldName;
  }

  /**
   * Of runtime type adapter factory.
   *
   * @param <T> the type parameter
   * @param baseType the base type
   * @param typeFieldName the type field name
   * @return the runtime type adapter factory
   */
  public static <T> RuntimeTypeAdapterFactory<T> of(Class<T> baseType, String typeFieldName) {
    return new RuntimeTypeAdapterFactory<>(baseType, typeFieldName);
  }

  /**
   * Register subtype runtime type adapter factory.
   *
   * @param type the type
   * @param label the label
   * @return the runtime type adapter factory
   */
  public RuntimeTypeAdapterFactory<T> registerSubtype(Class<? extends T> type, String label) {
    if (type == null || label == null) {
      throw new NullPointerException();
    }
    if (subtypeToLabel.containsKey(type) || labelToSubtype.containsKey(label)) {
      throw new IllegalArgumentException("types and labels must be unique");
    }
    labelToSubtype.put(label, type);
    subtypeToLabel.put(type, label);
    return this;
  }

  @Override
  @SuppressWarnings("unchecked")
  public <R> TypeAdapter<R> create(Gson gson, TypeToken<R> type) {
    if (!baseType.isAssignableFrom(type.getRawType())) {
      return null;
    }

    final Map<String, TypeAdapter<?>> labelToDelegate = new LinkedHashMap<>();
    final Map<Class<?>, TypeAdapter<?>> subtypeToDelegate = new LinkedHashMap<>();

    for (Map.Entry<String, Class<?>> entry : labelToSubtype.entrySet()) {
      TypeAdapter<?> delegate = gson.getDelegateAdapter(this, TypeToken.get(entry.getValue()));
      labelToDelegate.put(entry.getKey(), delegate);
      subtypeToDelegate.put(entry.getValue(), delegate);
    }

    return new TypeAdapter<R>() {
      @Override
      public void write(com.google.gson.stream.JsonWriter out, R value) throws IOException {
        Class<?> srcType = value.getClass();
        String label = subtypeToLabel.get(srcType);
        if (label == null) {
          throw new JsonParseException("Unknown type: " + srcType.getName());
        }
        TypeAdapter<R> delegate = (TypeAdapter<R>) subtypeToDelegate.get(srcType);
        JsonObject jsonObject = delegate.toJsonTree(value).getAsJsonObject();
        jsonObject.addProperty(typeFieldName, label);
        gson.toJson(jsonObject, out);
      }

      @Override
      public R read(com.google.gson.stream.JsonReader in) throws IOException {
        JsonObject jsonObject = gson.fromJson(in, JsonObject.class);
        JsonElement labelJson = jsonObject.remove(typeFieldName);
        if (labelJson == null) {
          throw new JsonParseException("Missing type field '" + typeFieldName + "'");
        }
        String label = labelJson.getAsString();
        @SuppressWarnings("unchecked")
        TypeAdapter<R> delegate = (TypeAdapter<R>) labelToDelegate.get(label);
        if (delegate == null) {
          throw new JsonParseException("Unknown label: " + label);
        }
        return delegate.fromJsonTree(jsonObject);
      }
    };
  }
}
