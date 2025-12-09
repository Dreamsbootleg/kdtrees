/**
 * Partition is a simple class that stores two points and a direction,
 * where the two points make up a partition along the given direction.
 */
public final class Partition {
    // enumeration of all partition directions: Left-Right and Up-Down
    public enum Compare {
        X,
        Y
    }

    // returns the next direction in the enumeration
    public static Compare nextDirection(Compare dir) {
        if(dir == Compare.X) return Compare.Y;
        return Compare.X;
    }

    private final Point p0;
    private final Point p1;
    private final Compare dir;

    public Partition(Point p0, Point p1, Compare dir) {
        this.p0 = p0;
        this.p1 = p1;
        this.dir = dir;
    }

    public Partition(double x0, double y0, double x1, double y1, Compare dir) {
        this.p0 = new Point(x0, y0);
        this.p1 = new Point(x1, y1);
        this.dir = dir;
    }

    public Point p0() { return p0; }

    public Point p1() { return p1; }

    public Compare dir() { return dir; }
}
