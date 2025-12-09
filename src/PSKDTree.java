import java.awt.*;
import java.util.Iterator;
import java.util.Stack;

/**
 * PSKDTree is a Point collection that provides nearest neighbor searching using 2d tree.
 */
public class PSKDTree<Value> implements PointSearch<Value> {
    private Node root;
    private Stack<Point> PointStack;
    private Stack<Partition> PartitionStack;
    double minX;
    double minY;
    double maxX;
    double maxY;
    double minDistance;
    Point minPoint;
    Point minimumPoint;
    Point maximumPoint;

    private class Node {
        Point p;
        Value v;
        Node left, right;
        Partition.Compare dir;
    }

    // constructor makes empty collection
    public PSKDTree() {
        PointStack = new Stack<>();
        PartitionStack = new Stack<>();
        minX = Double.POSITIVE_INFINITY;
        minY = Double.POSITIVE_INFINITY;
        maxX = Double.NEGATIVE_INFINITY;
        maxY = Double.NEGATIVE_INFINITY;
    }

    // add the given Point to collection
    public void put(Point p, Value v) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        if (p.x() < minX) minX = p.x();
        if (p.y() < minY) minY = p.y();
        if (p.x() > maxX) maxX = p.x();
        if (p.y() > maxY) maxY = p.y();
        minimumPoint = new Point(minX, minY);
        maximumPoint = new Point(maxX, maxY);

        if (root == null) {
            root = new Node();
            root.p = p;
            root.v = v;
            root.dir = Partition.Compare.X;
            PointStack.push(p);
        } else insertNode(root, p, v, Partition.Compare.Y);
        if (!PointStack.contains(p)) PointStack.push(p);
    }


    private Node insertNode(Node cursor, Point p, Value v, Partition.Compare partition) {
        if (cursor == null) {
            cursor = new Node();
            cursor.p = p;
            cursor.v = v;
            if (partition == Partition.Compare.X) cursor.dir = Partition.Compare.Y;
            else cursor.dir = Partition.Compare.X;
            return cursor;
        }
        if (cursor.p.equals(p)) cursor.v = v;
        if (partition == Partition.Compare.X) partition = Partition.Compare.Y;
        else partition = Partition.Compare.X;
        if (p.xy(cursor.dir) > cursor.p.xy(cursor.dir)) cursor.right = insertNode(cursor.right, p, v, partition);
        else cursor.left = insertNode(cursor.left, p, v, partition);
        return cursor;
    }


    // return the Value associated to the Point in the collection
    public Value get(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        if (isEmpty()) return null;
        return calculateGet(p, root);
    }

    private Value calculateGet(Point p, Node cursor) {
        if (cursor == null) return null;
        if (cursor.p.equals(p)) return cursor.v;
        if (p.xy(cursor.dir) > cursor.p.xy(cursor.dir)) return calculateGet(p, cursor.right);
        else return calculateGet(p, cursor.left);
    }

    // returns whether the given Point is in the collection
    public boolean contains(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        return PointStack.contains(p);
    }

    // return an iterable of all points in collection
    public Iterable<Point> points() {
        return PointStack;
    }

    // return an iterable of all partitions that make up the kD-Tree (extra credit)
    public Iterable<Partition> partitions() {
        FindPartitions(root, minX, minY, maxX, maxY);
        return PartitionStack;
    }

    private void FindPartitions(Node cursor, double minX, double minY, double maxX, double maxY) {
        if (cursor == null) return;
        if (cursor.dir == Partition.Compare.X) {
            PartitionStack.push(new Partition(new Point(cursor.p.x(), maxY), new Point(cursor.p.x(), minY), cursor.dir));
            FindPartitions(cursor.left, minX, minY, cursor.p.x(), maxY);
            FindPartitions(cursor.right, cursor.p.x(), minY, maxX, maxY);
        } else {
            PartitionStack.push(new Partition(new Point(maxX, cursor.p.y()), new Point(minX, cursor.p.y()), cursor.dir));
            FindPartitions(cursor.left, minX, minY, maxX, cursor.p.y());
            FindPartitions(cursor.right, minX, cursor.p.y(), maxX, maxY);
        }
    }


    // return the Point in the collection that is closest to the given Point
    public Point nearest(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        if (isEmpty()) return null;
        Node cursor = root;
        minDistance = Double.POSITIVE_INFINITY;
        minPoint = cursor.p;
        calculateNearestPoint(cursor, p);
        return minPoint;
    }

    private Point calculateNearestPoint(Node cursor, Point p) {
        if (cursor == null) return minPoint;
        if (cursor.p.dist(p) < minDistance) {
            minDistance = cursor.p.dist(p);
            minPoint = cursor.p;
        }
        if (p.xy(cursor.dir) - cursor.p.xy(cursor.dir) <= 0) calculateNearestPoint(cursor.left, p);
        if (p.xy(cursor.dir) - cursor.p.xy(cursor.dir) > 0) calculateNearestPoint(cursor.right, p);
        double d = Math.abs(p.xy(cursor.dir) - cursor.p.xy(cursor.dir));
        if (d < minDistance) {
            if (p.xy(cursor.dir) - cursor.p.xy(cursor.dir) <= 0) calculateNearestPoint(cursor.right, p);
            if (p.xy(cursor.dir) - cursor.p.xy(cursor.dir) > 0) calculateNearestPoint(cursor.left, p);
        }
        return minPoint;
    }

    // return the k nearest Points in the collection to the given Point
    public Iterable<Point> nearest(Point p, int k) {
        if (p == null || k < 0) throw new java.lang.IllegalArgumentException();
        if (k == 0) {
            return new Stack<>();
        }
        MaxPQ<PointDist> mpq = new MaxPQ<>();
        Iterator<Point> PointStackIterator = PointStack.iterator();
        while (PointStackIterator.hasNext()) {
            Point cursor = PointStackIterator.next();
            if (mpq.size() < k || cursor.dist(p) <= mpq.max().d()) {
                mpq.insert(new PointDist(cursor, cursor.dist(p)));
            }
            if (mpq.size() > k) {
                mpq.delMax();
            }
        }

        Stack<Point> result = new Stack<>();
        while (!mpq.isEmpty()) {
            result.push(mpq.delMax().p());
        }
        return result;
    }

    // return the Value associated to the Point in the collection that is closest to the given Point
    public Value getNearest(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        if (isEmpty()) return null;
        Point closest = nearest(p);
        return calculateGet(closest, root);
    }

    // return the min and max for all Points in collection.
// The min-max pair will form a bounding box for all Points.
// if collection is empty, return null.
    public Point min() {
        return minimumPoint;
    }

    public Point max() {
        return maximumPoint;
    }

    // return the number of Points in collection
    public int size() {
        return PointStack.size();
    }

    // return whether the collection is empty
    public boolean isEmpty() {
        return root == null;
    }

    // place your timing code or unit testing here
    public static void main(String[] args) {
    }

}
