/**
 * PointDist is a simple tuple of a Point and a dist.
 * This class is helpful for storing, passing, or returning the pair.
 */
public final class PointDist implements Comparable<PointDist> {
    private final Point p;
    private final double d;

    public PointDist(Point p, double d) {
        this.p = p;
        this.d = d;
    }

    // computes euclidean distance between from and to
    public PointDist(Point from, Point to) {
        this.p = from;
        this.d = from.dist(to);
    }

    // computes distance between from and to along dir
    public PointDist(Point from, Point to, Partition.Compare dir) {
        this.p = from;
        this.d = from.dist(to, dir);
    }

    public Point p() { return p; }

    public double d() { return d; }

    public int compareTo(PointDist that) {
        return Double.compare(this.d, that.d);
    }
}
