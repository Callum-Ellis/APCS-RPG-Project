package game;

final class Walker {
    enum Direction {
        SOUTH(0, 1), WEST(-1, 0), EAST(1, 0), NORTH(0, -1);

        final int dx;
        final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    private static final float STEP_SECONDS = 0.16f;

    private final TileMap map;
    private TileMap.Cell origin;
    private TileMap.Cell destination;
    private Direction facing = Direction.SOUTH;
    private float elapsed;
    private int footstep = 2;

    Walker(TileMap map) {
        this.map = map;
        origin = map.spawn();
        destination = origin;
    }

    void update(float seconds, Direction direction) {
        while (seconds > 0f) {
            if (!isWalking() && !beginStep(direction)) {
                return;
            }

            float next = elapsed + seconds;
            if (next < STEP_SECONDS) {
                elapsed = next;
                return;
            }

            origin = destination;
            elapsed = 0f;
            seconds = next - STEP_SECONDS;
        }
    }

    private boolean beginStep(Direction direction) {
        if (direction == null) {
            return false;
        }
        facing = direction;
        var next = new TileMap.Cell(origin.column() + direction.dx, origin.row() + direction.dy);
        if (!map.canEnter(next)) {
            return false;
        }
        destination = next;
        footstep = 3 - footstep;
        return true;
    }

    private boolean isWalking() {
        return !origin.equals(destination);
    }

    float column() {
        return origin.column() + (destination.column() - origin.column()) * elapsed / STEP_SECONDS;
    }

    float row() {
        return origin.row() + (destination.row() - origin.row()) * elapsed / STEP_SECONDS;
    }

    Direction facing() {
        return facing;
    }

    int frame() {
        return isWalking() && elapsed < STEP_SECONDS * 0.75f ? footstep : 0;
    }
}
