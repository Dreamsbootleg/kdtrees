import java.awt.event.KeyEvent;

/**
 * Visualizes nearest neighbors to mouse cursor and partitioning data
 */
public class NearestNeighborVisualizer {
    private final static boolean BruteForce = false;

    // number of dots to add at start
    private final static int nGaussian = 10;
    private final static int nUniform = 0;

    // delay in milliseconds (controls animation speed)
    private final static int DELAY = 10;

    // creates a new PointSearch data structure
    // note: you can swap between PSKDTree and PSBruteForce to debug your code
    private static PointSearch<Character> createNewPS() {
        if (BruteForce) {
            return new PSBruteForce<>();
        } else {
            return new PSKDTree<>();
        }
    }

    public static void main(String[] args) {
        PointSearch<Character> ps = createNewPS();

        // add some random points
        //       for(int i = 0; i < nGaussian; i++) ps.put(Point.gaussian(), 'g');
//        for(int i = 0; i < nUniform; i++) ps.put(Point.uniform(), 'u');

        // add points to match assignment write-up
        ps.put(new Point(0.8,0.1), 'A');
        ps.put(new Point(0.5,0.5), 'B');
        ps.put(new Point(0.2,0.4), 'C');
        ps.put(new Point(0.3,0.9), 'D');
        ps.put(new Point(0.9,0.6), 'E');
//        ps.put(new Point(0.3, 0.1), 'D');
//        ps.put(new Point(0.8, 0.9), 'A');
//        ps.put(new Point(0.9, 0.4), 'B');
//        ps.put(new Point(0.2, 0.6), 'C');
//        ps.put(new Point(0.6, 0.4), 'E');
//        ps.put(new Point(0.4, 0.7), 'F');
//        ps.put(new Point(0.9, 0.3), 'G');
//        ps.put(new Point(0.9, 0.5), 'H');
        Point p = new Point(0.0, 0.0);
        System.out.println(ps.isEmpty());
        System.out.println(ps.size());
        System.out.println(ps.min());
        System.out.println(ps.max());
        System.out.println(ps.points());
        System.out.println(ps.contains(p));
        System.out.println(ps.get(p));
        System.out.println(ps.getNearest(p));
        System.out.println(ps.nearest(p, 1));
        System.out.println(ps.partitions());


        StdDraw.show(0);

        int k = 0;
        boolean drawClosest = true;
        boolean drawPartitions = true;
        boolean drawBoundingBox = true;

        Visualizer.KeyPress keyP = new Visualizer.KeyPress(KeyEvent.VK_P);
        Visualizer.KeyPress keyUp = new Visualizer.KeyPress(KeyEvent.VK_UP);
        Visualizer.KeyPress keyDown = new Visualizer.KeyPress(KeyEvent.VK_DOWN);
        Visualizer.KeyPress keyC = new Visualizer.KeyPress(KeyEvent.VK_C);
        Visualizer.KeyPress keyN = new Visualizer.KeyPress(KeyEvent.VK_N);
        Visualizer.KeyPress keyB = new Visualizer.KeyPress(KeyEvent.VK_B);
        Visualizer.Mouse mouse = new Visualizer.Mouse(24, 36, 464, 464);

        while (true) {
            Point loc = mouse.getLocation();

            if (keyC.isPressed()) ps = createNewPS();
            if (keyUp.isPressed()) k++;
            if (keyDown.isPressed() && k > 0) k--;
            if (keyN.isPressed()) drawClosest = !drawClosest;
            if (keyP.isPressed()) drawPartitions = !drawPartitions;
            if (keyB.isPressed()) drawBoundingBox = !drawBoundingBox;
            if (mouse.isPressed()) ps.put(loc, 'm');

            Visualizer.clear();
            Visualizer.drawKDTree(ps, drawPartitions, drawBoundingBox);
            Visualizer.drawNeighbors(ps, loc, drawClosest, k);

            StdDraw.show(DELAY);
        }
    }
}
