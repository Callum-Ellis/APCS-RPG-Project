package game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

record TileMap(List<String> rows, Cell spawn) {
    enum Tile {
        GRASS('g', "grass", true),
        FLOWERS('*', "flowers", true),
        TRAIL('.', "trail", true),
        TREES('T', "trees", false),
        WATER('~', "water", false),
        STONE('#', "stone", false);

        final char symbol;
        final String asset;
        final boolean walkable;

        Tile(char symbol, String asset, boolean walkable) {
            this.symbol = symbol;
            this.asset = asset;
            this.walkable = walkable;
        }

        static Tile fromSymbol(char symbol) {
            if (symbol == 'S') {
                return TRAIL;
            }
            for (Tile tile : values()) {
                if (tile.symbol == symbol) {
                    return tile;
                }
            }
            throw new IllegalArgumentException("Unknown tile symbol: " + symbol);
        }
    }

    record Cell(int column, int row) {}

    static TileMap load(String path) throws IOException {
        var stream = TileMap.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IOException("Missing map: " + path);
        }
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return parse(reader.lines().toList());
        }
    }

    static TileMap parse(List<String> rows) {
        if (rows.isEmpty() || rows.getFirst().isEmpty()) {
            throw new IllegalArgumentException("The tile map is empty");
        }

        int width = rows.getFirst().length();
        Cell spawn = null;
        for (int row = 0; row < rows.size(); row++) {
            String line = rows.get(row);
            if (line.length() != width) {
                throw new IllegalArgumentException("Map row " + (row + 1) + " is not " + width + " tiles wide");
            }
            for (int column = 0; column < width; column++) {
                char symbol = line.charAt(column);
                Tile.fromSymbol(symbol);
                if (symbol == 'S') {
                    if (spawn != null) {
                        throw new IllegalArgumentException("The map has multiple player starts");
                    }
                    spawn = new Cell(column, row);
                }
            }
        }
        if (spawn == null) {
            throw new IllegalArgumentException("The map needs an S tile for the player start");
        }
        return new TileMap(List.copyOf(rows), spawn);
    }

    int width() {
        return rows.getFirst().length();
    }

    int height() {
        return rows.size();
    }

    Tile tileAt(int column, int row) {
        return Tile.fromSymbol(rows.get(row).charAt(column));
    }

    boolean canEnter(Cell cell) {
        return cell.column() >= 0 && cell.column() < width()
                && cell.row() >= 0 && cell.row() < height()
                && tileAt(cell.column(), cell.row()).walkable;
    }
}
