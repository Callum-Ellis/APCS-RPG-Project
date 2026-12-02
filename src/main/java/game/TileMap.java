package game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

class TileMap {
    // The symbols and texture names are listed in the same order.
    private static final String TILE_SYMBOLS = "g*.T~#";
    static final String[] TILE_NAMES = {"grass", "flowers", "trail", "trees", "water", "stone"};

    private final char[][] tiles;
    private final int startColumn;
    private final int startRow;

    static TileMap load(String path) throws IOException {
        InputStream stream = TileMap.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IOException("Missing map: " + path);
        }

        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        }
        return new TileMap(lines);
    }

    TileMap(ArrayList<String> lines) {
        if (lines.isEmpty() || lines.get(0).isEmpty()) {
            throw new IllegalArgumentException("The tile map is empty");
        }

        int width = lines.get(0).length();
        tiles = new char[lines.size()][width];
        int spawnColumn = -1;
        int spawnRow = -1;

        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            if (line.length() != width) {
                throw new IllegalArgumentException("Map row " + (row + 1) + " is not " + width + " tiles wide");
            }
            for (int column = 0; column < width; column++) {
                char symbol = line.charAt(column);
                if (symbol == 'S') {
                    if (spawnRow != -1) {
                        throw new IllegalArgumentException("The map has multiple player starts");
                    }
                    spawnColumn = column;
                    spawnRow = row;
                    symbol = '.';
                }
                if (TILE_SYMBOLS.indexOf(symbol) == -1) {
                    throw new IllegalArgumentException("Unknown tile symbol: " + symbol);
                }
                tiles[row][column] = symbol;
            }
        }
        if (spawnRow == -1) {
            throw new IllegalArgumentException("The map needs an S tile for the player start");
        }
        startColumn = spawnColumn;
        startRow = spawnRow;
    }

    int width() {
        return tiles[0].length;
    }

    int height() {
        return tiles.length;
    }

    int startColumn() {
        return startColumn;
    }

    int startRow() {
        return startRow;
    }

    int tileNumber(int column, int row) {
        return TILE_SYMBOLS.indexOf(tiles[row][column]);
    }

    boolean canEnter(int column, int row) {
        if (column < 0 || column >= width() || row < 0 || row >= height()) {
            return false;
        }
        char tile = tiles[row][column];
        return tile == 'g' || tile == '*' || tile == '.';
    }
}
