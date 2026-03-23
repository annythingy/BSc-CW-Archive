public enum Direction {
    UP, DOWN, LEFT, RIGHT;

    Direction getOpposite() {
        switch (this) {
            case UP:
                return DOWN;
            case RIGHT:
                return LEFT;
            case DOWN:
                return UP;
            case LEFT:
                return RIGHT;
        }
        return null;
    }
}
