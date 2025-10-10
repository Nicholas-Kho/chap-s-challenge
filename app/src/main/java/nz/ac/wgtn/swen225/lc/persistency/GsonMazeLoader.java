package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonWriter;
import java.awt.Point;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import nz.ac.wgtn.swen225.lc.domain.*;

/** Loads and saves game states using Gson. Handles level loading and save/load functionality. */
public class GsonMazeLoader {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  public record LoadValues(GameState g, int time, String LevelId) {}

  /**
   * Loads a complete game level and returns the full GameState.
   *
   * @param level the level identifier (e.g., "level1")
   */
  public static LoadValues loadLevel(String level) {
    String levelPath = "levels/" + level + ".json";
    InputStream is = GsonMazeLoader.class.getClassLoader().getResourceAsStream(levelPath);

    if (is == null) {
      throw new IllegalArgumentException("Level not found: " + level);
    }

    try (InputStreamReader reader = new InputStreamReader(is)) {
      JsonObject root = GSON.fromJson(reader, JsonObject.class);

      // Load maze
      Maze maze = loadMaze(root);

      // Load actors (Chap and Spiders)
      List<Actor> actors = loadActors(root);

      // Load initial inventory keys
      List<Keys> keys = loadInventory(root);

      // Load initial treasure count
      int treasures = loadTreasures(root);

      // Initial directions
      Direction direction = Direction.NONE;
      Direction validDirection = Direction.DOWN;

      GameState g = new GameState(maze, actors, keys, direction, validDirection, treasures);

      return new LoadValues(g, 60, "level 1");

    } catch (IOException e) {
      throw new RuntimeException("Error loading level: " + e.getMessage(), e);
    }
  }

  /** Loads the maze from JSON and replaces ExitLockTiles with treasure count. */
  private static Maze loadMaze(JsonObject root) {
    JsonObject board = root.getAsJsonObject("BOARD");
    JsonArray tilesJson = board.getAsJsonArray("tiles");

    Type type = new TypeToken<List<List<String>>>() {}.getType();
    List<List<String>> stringMaze = GSON.fromJson(tilesJson, type);

    return new Maze(loadTilesFromJSON(stringMaze));
  }

  private static List<List<Tile>> loadTilesFromJSON(List<List<String>> stringMaze) {

    // Convert strings to tiles
    List<List<Tile>> tileMaze =
        stringMaze.stream()
            .map(row -> row.stream().map(TileFactory::createTile).collect(Collectors.toList()))
            .toList();

    // Count treasures
    long totalTreasures =
        tileMaze.stream().flatMap(List::stream).filter(t -> t instanceof TreasureTile).count();

    // Update ExitLockTiles with treasure count
    tileMaze.forEach(
        row ->
            IntStream.range(0, row.size())
                .filter(i -> row.get(i) instanceof ExitLockTile)
                .forEach(i -> row.set(i, new ExitLockTile((int) totalTreasures))));

    return tileMaze;
  }

  /** Loads all actors (Chap and Spiders) from JSON. */
  private static List<Actor> loadActors(JsonObject root) {
    List<Actor> actors = new ArrayList<>();

    // Load Chap (required)
    if (root.has("chap")) {
      Chap chap = loadChap(root.getAsJsonObject("chap"));
      actors.add(chap);
    } else {
      throw new IllegalStateException("Level must contain a 'chap' definition");
    }

    // Load other actors (Spiders, etc.)
    if (root.has("actors")) {
      JsonArray actorsJson = root.getAsJsonArray("actors");
      actors.addAll(parseActors(actorsJson));
    }

    return actors;
  }

  /** Loads Chap from JSON object. */
  private static Chap loadChap(JsonObject chapObj) {
    JsonObject position = chapObj.getAsJsonObject("position");
    int x = position.get("x").getAsInt();
    int y = position.get("y").getAsInt();
    return new Chap(new Point(x, y));
  }

  /** Loads inventory keys from JSON. */
  private static List<Keys> loadInventory(JsonObject root) {
    List<Keys> keys = new ArrayList<>();

    if (root.has("chap")) {
      JsonObject chapObj = root.getAsJsonObject("chap");
      if (chapObj.has("inventory")) {
        JsonArray inventory = chapObj.getAsJsonArray("inventory");
        for (int i = 0; i < inventory.size(); i++) {
          String keyStr = inventory.get(i).getAsString();
          keys.add(parseKey(keyStr));
        }
      }
    }

    return keys;
  }

  /** Loads treasure count from JSON. */
  private static int loadTreasures(JsonObject root) {
    if (root.has("chap")) {
      JsonObject chapObj = root.getAsJsonObject("chap");
      if (chapObj.has("treasures")) {
        return chapObj.get("treasures").getAsInt();
      }
    }
    return 0;
  }

  /** Parses actors from JSON array and creates Actor objects. */
  private static List<Actor> parseActors(JsonArray actorsJson) {
    List<Actor> actors = new ArrayList<>();

    for (int i = 0; i < actorsJson.size(); i++) {
      JsonObject actorObj = actorsJson.get(i).getAsJsonObject();
      Actor actor = createActorFromJson(actorObj);
      actors.add(actor);
    }

    return actors;
  }

  /** Creates an actor from JSON object. */
  private static Actor createActorFromJson(JsonObject actorObj) {
    String type = actorObj.get("type").getAsString();
    JsonObject position = actorObj.getAsJsonObject("position");
    int x = position.get("x").getAsInt();
    int y = position.get("y").getAsInt();

    return switch (type.toUpperCase()) {
      case "CHAP" -> new Chap(new Point(x, y));
      case "SPIDER", "BUG" -> {
        // Load start and end positions for Spider
        JsonObject start = actorObj.getAsJsonObject("start");
        JsonObject end = actorObj.getAsJsonObject("end");

        Point startPos = new Point(start.get("x").getAsInt(), start.get("y").getAsInt());
        Point endPos = new Point(end.get("x").getAsInt(), end.get("y").getAsInt());

        yield new Spider(new Point(x, y), startPos, endPos, true);
      }
      default -> throw new IllegalArgumentException("Unknown actor type: " + type);
    };
  }

  /** Parses a key string (e.g., "KEY_RED" or "RED") to Keys enum. */
  private static Keys parseKey(String keyStr) {
    String normalized = keyStr.replace("KEY_", "").toUpperCase();
    return Keys.valueOf(normalized);
  }

  /** Converts Keys enum to inventory string format. */
  private static String keyToInventoryString(Keys key) {
    return "KEY_" + key.name();
  }

  /**
   * Saves the current game state to a JSON file.
   *
   * @param state the current GameState
   * @param savePath path to save the file
   */
  public static void saveGame(GameState state, int timeRemaining, String levelId) {
    String savePath = "saves/" + new Timestamp(System.currentTimeMillis()) + ".json";

    // Ensure the directory exists
    File dir = new File("saves");
    if (!dir.exists()) {
      boolean created = dir.mkdirs();
      if (!created) {
        throw new IllegalStateException("Failed to create directory: " + dir.getAbsolutePath());
      }
    }
    JsonObject root = new JsonObject();

    root.addProperty("levelId", levelId);
    root.addProperty("timeRemaining", timeRemaining);

    // Save the current maze state
    // root.add("maze", mazeToJsonArray(state.maze()));

    // Save the tiles that are unlocked
    JsonArray unlockedDoors = new JsonArray();
    JsonArray treasuresCollected = new JsonArray();
    JsonArray keysCollected = new JsonArray();

    Maze maze = state.maze();
    for (int row = 0; row < maze.tiles().size(); row++) {
      List<Tile> tileRow = maze.tiles().get(row);
      for (int col = 0; col < tileRow.size(); col++) {

        Tile tile = maze.tiles().get(row).get(col);

        // Check if tile is a door
        if (tile instanceof LockedDoorTile) {
          if (((LockedDoorTile) tile).locked()) continue;

          JsonObject unlockedDoorPosition = new JsonObject();
          unlockedDoorPosition.addProperty("row", row);
          unlockedDoorPosition.addProperty("col", col);
          unlockedDoors.add(unlockedDoorPosition);

        }
        // Check if tile is a collected treasure
        else if (tile instanceof TreasureTile) {
          if (!((TreasureTile) tile).collected()) continue;

          JsonObject collectedTreasurePos = new JsonObject();
          collectedTreasurePos.addProperty("row", row);
          collectedTreasurePos.addProperty("col", col);
          treasuresCollected.add(collectedTreasurePos);

        }
        // Check if tile is a collected treasure
        else if (tile instanceof KeyTile) {
          if (!((KeyTile) tile).collected()) continue;

          JsonObject keyTilePos = new JsonObject();
          keyTilePos.addProperty("row", row);
          keyTilePos.addProperty("col", col);
          keysCollected.add(keyTilePos);
        }
      }
    }

    root.add("unlockedDoors", unlockedDoors);
    root.add("treasuresCollected", treasuresCollected);
    root.add("collectedKeyPositions", keysCollected);

    // Save Chap data
    Chap chap = state.getChap();
    JsonObject chapObj = createChapJson(chap, state);
    root.add("chap", chapObj);

    // Save other actors (Spiders, etc.)
    List<Actor> otherActors =
        state.actors().stream().filter(actor -> !(actor instanceof Chap)).toList();
    if (!otherActors.isEmpty()) {
      JsonArray actorsArray = new JsonArray();
      for (Actor actor : otherActors) {
        actorsArray.add(createActorJson(actor));
      }
      root.add("actors", actorsArray);
    }

    // Save directions
    root.addProperty("direction", state.direction().toString());
    root.addProperty("validDirection", state.validDirection().toString());

    // Write to file
    try {
      FileWriter writer = new FileWriter(savePath);
      JsonWriter jsonWriter = new JsonWriter(writer);
      //      jsonWriter.beginObject();
      //      jsonWriter.writeObject(root);//Just need to write the object to a Json and we'll be
      // chillin
      GSON.toJson(root, writer);
      writer.close();
      System.out.println("Game saved successfully to: " + savePath);

    } catch (IOException e) {
      throw new RuntimeException("Error saving game: " + e.getMessage(), e);
    }
  }

  /** Creates JSON object for Chap. */
  private static JsonObject createChapJson(Chap chap, GameState state) {
    JsonObject chapObj = new JsonObject();

    // Position
    JsonObject position = new JsonObject();
    position.addProperty("x", chap.position().x);
    position.addProperty("y", chap.position().y);
    chapObj.add("position", position);

    // Inventory (keys)
    JsonArray inventory = new JsonArray();
    for (Keys key : state.keys()) {
      inventory.add(keyToInventoryString(key));
    }
    chapObj.add("inventory", inventory);

    // Treasures collected
    chapObj.addProperty("treasures", state.treasures());

    return chapObj;
  }

  /** Creates JSON object for any actor. */
  private static JsonObject createActorJson(Actor actor) {
    JsonObject actorObj = new JsonObject();

    if (actor instanceof Spider spider) {
      actorObj.addProperty("type", "SPIDER");

      // Current position
      JsonObject position = new JsonObject();
      position.addProperty("x", spider.position().x);
      position.addProperty("y", spider.position().y);
      actorObj.add("position", position);

      // Start position
      JsonObject start = new JsonObject();
      start.addProperty("x", spider.start().x);
      start.addProperty("y", spider.start().y);
      actorObj.add("start", start);

      // End position
      JsonObject end = new JsonObject();
      end.addProperty("x", spider.end().x);
      end.addProperty("y", spider.end().y);
      actorObj.add("end", end);

      actorObj.addProperty("movingToEnd", spider.movingToEnd());
    }

    return actorObj;
  }

  /**
   * Loads a saved game state from a JSON file.
   *
   * @param savePath path to the save file
   * @return GameState restored from the save file
   */
  public static LoadValues loadSavedGame(String savePath) {
    try (FileReader reader = new FileReader("saves/" + savePath)) {
      JsonObject root = GSON.fromJson(reader, JsonObject.class);

      // Extract level ID and load base maze
      String levelId = root.get("levelId").getAsString();
      GameState baseState = loadLevel(levelId).g();
      Maze baseMaze = baseState.maze();

      int recentTime = root.get("timeRemaining").getAsInt();

      // Load the maze
      // Type type = new TypeToken<List<List<String>>>() {}.getType();
      // List<List<String>> stringMaze = GSON.fromJson(root.get("maze"), type);

      // Load the doors that are unlocked
      JsonArray unlockedDoors = root.getAsJsonArray("unlockedDoors");
      for (int i = 0; i < unlockedDoors.size(); i++) {
        JsonObject unlockedDoorObj = unlockedDoors.get(i).getAsJsonObject();
        int row = unlockedDoorObj.get("row").getAsInt();
        int col = unlockedDoorObj.get("col").getAsInt();

        // Set to be unlocked
        Tile door = baseMaze.tiles().get(row).get(col);
        baseMaze.tiles().get(row).set(col, door.switchState());
      }

      // Load the treasures that are collected
      JsonArray treasuresCollected = root.getAsJsonArray("treasuresCollected");
      for (int i = 0; i < treasuresCollected.size(); i++) {

        JsonObject treasureCollectedObj = treasuresCollected.get(i).getAsJsonObject();
        int row = treasureCollectedObj.get("row").getAsInt();
        int col = treasureCollectedObj.get("col").getAsInt();

        // Set to be collected
        Tile treasure = baseMaze.tiles().get(row).get(col);
        baseMaze.tiles().get(row).set(col, treasure.switchState());
      }

      // Load the treasures that are collected
      JsonArray collectedKeyPositions = root.getAsJsonArray("collectedKeyPositions");
      for (int i = 0; i < collectedKeyPositions.size(); i++) {

        JsonObject keyPos = collectedKeyPositions.get(i).getAsJsonObject();
        int row = keyPos.get("row").getAsInt();
        int col = keyPos.get("col").getAsInt();

        // Set to be collected
        Tile key = baseMaze.tiles().get(row).get(col);
        baseMaze.tiles().get(row).set(col, key.switchState());
      }

      // Override with saved data
      List<Actor> actors = loadActors(root);
      List<Keys> keys = loadInventory(root);
      int treasures = loadTreasures(root);

      // Load directions
      Direction direction = Direction.NONE;
      Direction validDirection = Direction.DOWN;

      if (root.has("direction")) {
        direction = Direction.fromString(root.get("direction").getAsString());
      }
      if (root.has("validDirection")) {
        validDirection = Direction.fromString(root.get("validDirection").getAsString());
      }

      System.out.println("Game loaded successfully from: " + savePath);
      return new LoadValues(
          new GameState(baseState.maze(), actors, keys, direction, validDirection, treasures),
          recentTime,
          levelId);

    } catch (IOException e) {
      throw new RuntimeException("Error loading saved game: " + e.getMessage(), e);
    }
  }
}
