package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import nz.ac.wgtn.swen225.lc.domain.*;

/*
 * Loads maze layouts into a 2D grid of Tiles using Gson.
 * */
public class GsonMazeLoader {

  public static List<List<Tile>> loadMaze(String level) {

    String levelPath = "levels/" + level + ".json";
    InputStream is = GsonMazeLoader.class.getClassLoader().getResourceAsStream(levelPath);
    assert is != null;

    try (InputStreamReader reader = new java.io.InputStreamReader(is)) {
      Gson gson = new Gson();
      JsonObject root = gson.fromJson(reader, JsonObject.class);
      JsonArray tilesJson = root.getAsJsonObject("BOARD").getAsJsonArray("tiles");

      Type type = new TypeToken<List<List<String>>>() {}.getType();

      // Convert it to List<List<Tile>> through TileFactory
      List<List<String>> stringMaze = gson.fromJson(tilesJson, type);

      List<List<Tile>> maze =
          stringMaze.stream()
              .map(row -> row.stream().map(TileFactory::createTile).collect(Collectors.toList()))
              .collect(Collectors.toList());

      // Count all the treasures in the maze
      long totalTreasures =
          maze.stream().flatMap(List::stream).filter(t -> t instanceof TreasureTile).count();

      // Replace ExitLockTiles with new ones containing treasure count
      maze.forEach(
          row ->
              IntStream.range(0, row.size())
                  .filter(i -> row.get(i) instanceof ExitLockTile)
                  .forEach(i -> row.set(i, new ExitLockTile((int) totalTreasures))));

      return maze;
    } catch (Exception e) {
      throw new RuntimeException("Error loading maze:" + e.getMessage(), e);
    }
  }
}
