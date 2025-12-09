import java.util.Iterator;
import java.util.Stack;

/**
 * PSBruteForce is a Point collection that provides brute force
 * nearest neighbor searching using red-black tree.
 */
public class PSBruteForce<Value> implements PointSearch<Value> {
    private RedBlackBST<Point, Value> BST;
    private MinPQ<PointDist> ClosestPoints;
    private Stack<Point> PointStack;
    double minX;
    double minY;
    double maxX;
    double maxY;
    Point minPoint;
    Point maxPoint;


    // constructor makes empty collection
    public PSBruteForce() {
        BST = new RedBlackBST<>();
        ClosestPoints = new MinPQ<>();
        PointStack = new Stack<>();
        minX = Double.POSITIVE_INFINITY;
        minY = Double.POSITIVE_INFINITY;
        maxX = Double.NEGATIVE_INFINITY;
        maxY = Double.NEGATIVE_INFINITY;

    }

    // add the given Point to collection
    public void put(Point p, Value v) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        if (!BST.contains(p)) PointStack.push(p);
        BST.put(p, v);
        if (p.x() < minX) minX = p.x();
        if (p.y() < minY) minY = p.y();
        if (p.x() > maxX) maxX = p.x();
        if (p.y() > maxY) maxY = p.y();
        minPoint = new Point(minX, minY);
        maxPoint = new Point(maxX, maxY);


    }

    // return the Value associated to the Point in the collection
    public Value get(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        return BST.get(p);
    }

    // returns whether the given Point is in the collection
    public boolean contains(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        return BST.contains(p);
    }

    // return an iterable of all Points in collection
    public Iterable<Point> points() {
        return PointStack;
    }

    // return the Point in the collection that is closest to the given Point
    public Point nearest(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        if (BST.isEmpty()) return null;

        ClosestPoints = new MinPQ<>();
        Point nearestPoint;
        Point cursor;
        Iterator<Point> BSTIterator = BST.keys().iterator();
        cursor = BSTIterator.next();
        nearestPoint = cursor;
        double smallestDis = cursor.dist(p);

        while (BSTIterator.hasNext()) {
            double distance = cursor.dist(p);
            ClosestPoints.insert(new PointDist(cursor, distance));
            if (distance < smallestDis) {
                smallestDis = distance;
                nearestPoint = cursor;
            }
            cursor = BSTIterator.next();

        }
        double distance = cursor.dist(p);
        ClosestPoints.insert(new PointDist(cursor, distance));
        if (distance < smallestDis) {
            nearestPoint = cursor;

        }
        return nearestPoint;

    }

    // return the Value associated to the Point in the collection that is closest to the given Point
    public Value getNearest(Point p) {
        if (p == null) throw new java.lang.IllegalArgumentException();
        Point key = nearest(p);
        return BST.get(key);
    }

    // return the min and max for all Points in collection.
    // The min-max pair will form a bounding box for all Points.
    // if collection is empty, return null.
    public Point min() {
        return minPoint;
    }

    public Point max() {
        return maxPoint;
    }

    // return the k nearest Points in the collection to the given Point
    public Iterable<Point> nearest(Point p, int k) {
        if (p == null || k < 0) throw new java.lang.IllegalArgumentException();
        if (k == 0) {
            return new Stack<>();
        }

        MaxPQ<PointDist> mpq = new MaxPQ<>();
        Iterator<Point> BSTIterator = BST.keys().iterator();
        while (BSTIterator.hasNext()) {
            Point cursor = BSTIterator.next();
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

    // not applicable for brute force implementation
    public Iterable<Partition> partitions() {
        return null;
    }

    // return the number of Points in the collection
    public int size() {
        return PointStack.size();
    }

    // return whether the collection is empty
    public boolean isEmpty() {
        return BST.isEmpty();
    }

    // place your timing code or unit testing here
    public static void main(String[] args) {
    }
}
