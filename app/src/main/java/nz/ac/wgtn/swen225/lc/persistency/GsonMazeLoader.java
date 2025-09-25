package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import nz.ac.wgtn.swen225.lc.domain.*;

/*
 * Loads maze layouts into a 2D grid of Tiles using Gson.
 * */
public class GsonMazeLoader {

  public static List<List<Tile>> loadMaze(String level) {

    InputStream is =
        GsonMazeLoader.class.getClassLoader().getResourceAsStream("levels/" + level + ".json");
    if (is == null) {
      throw new RuntimeException();
    }

    try (InputStreamReader reader = new java.io.InputStreamReader(is)) {

      Gson gson = new Gson();
      // Read JSON as a List<List<String>>

      JsonObject root = gson.fromJson(reader, JsonObject.class);

      // GetBoard and tiles.
      JsonArray tilesJson = root.getAsJsonObject("BOARD").getAsJsonArray("tiles");

      Type type = new TypeToken<List<List<String>>>() {}.getType();

      // Convert it to  List<List<Tile>> through TileFactory
      List<List<String>> stringMaze = gson.fromJson(tilesJson, type);

      List<List<Tile>> maze = new ArrayList<>();

      for (List<String> row : stringMaze) {
        List<Tile> tileRow = new ArrayList<>();
        for (String tileName : row) {
          tileRow.add(TileFactory.createTile(tileName));
        }
        maze.add(tileRow);
      }
      return maze;
    } catch (Exception e) {
      throw new RuntimeException("Error loading maze:" + e.getMessage(), e);
    }
  }

  // Testing purposes only
  public static void main(String[] args) {
    List<List<Tile>> maze = loadMaze("level1");

    // Print grid for verification.
    for (List<Tile> row : maze) {
      for (Tile t : row) {
        System.out.print(t.getClass().getSimpleName() + " ");
      }
      System.out.println();
    }
  }
}
