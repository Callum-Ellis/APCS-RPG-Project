package game;

class Walker {
    static final int NO_INPUT = -1;
    static final int SOUTH = 0;
    static final int WEST = 1;
    static final int EAST = 2;
    static final int NORTH = 3;

    private static final float STEP_SECONDS = 0.16f;

    private final TileMap map;
    private int column;
    private int row;
    private int targetColumn;
    private int targetRow;
    private int facing = SOUTH;
    private float elapsed;
    private int footstep = 2;

    Walker(TileMap map) {
        this.map = map;
        column = map.startColumn();
        row = map.startRow();
        targetColumn = column;
        targetRow = row;
    }

    void update(float seconds, int direction) {
        while (seconds > 0f) {
            if (!isWalking() && !beginStep(direction)) {
                return;
            }

            float next = elapsed + seconds;
            if (next < STEP_SECONDS) {
                elapsed = next;
                return;
            }

            column = targetColumn;
            row = targetRow;
            elapsed = 0f;
            seconds = next - STEP_SECONDS;
        }
    }

    private boolean beginStep(int direction) {
        int nextColumn = column;
        int nextRow = row;

        if (direction == NORTH) {
            nextRow--;
        } else if (direction == SOUTH) {
            nextRow++;
        } else if (direction == WEST) {
            nextColumn--;
        } else if (direction == EAST) {
            nextColumn++;
        } else {
            return false;
        }

        facing = direction;
        if (!map.canEnter(nextColumn, nextRow)) {
            return false;
        }
        targetColumn = nextColumn;
        targetRow = nextRow;
        if (footstep == 1) {
            footstep = 2;
        } else {
            footstep = 1;
        }
        return true;
    }

    private boolean isWalking() {
        return column != targetColumn || row != targetRow;
    }

    // Draw the player partway to the next tile while a step is in progress.
    float column() {
        return column + (targetColumn - column) * elapsed / STEP_SECONDS;
    }

    float row() {
        return row + (targetRow - row) * elapsed / STEP_SECONDS;
    }

    int facing() {
        return facing;
    }

    int frame() {
        if (isWalking() && elapsed < STEP_SECONDS * 0.75f) {
            return footstep;
        }
        return 0;
    }
}
