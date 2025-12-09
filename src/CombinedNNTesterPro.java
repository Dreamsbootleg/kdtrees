import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class CombinedNNTesterPro {

    private static final int WARMUP_QUERIES = 3000;

    /* ============================================================
       Utility: Load all points from file into array
       ============================================================ */
    private static Point[] loadPointsArray(String filename) {
        try {
            System.out.println("Working directory: " + new File(".").getAbsolutePath());

            Scanner sc = new Scanner(new File(filename));
            Point[] buf = new Point[2_000_000];
            int n = 0;
            while (sc.hasNextDouble()) {
                double x = sc.nextDouble();
                if (!sc.hasNextDouble()) break;
                double y = sc.nextDouble();
                buf[n++] = new Point(x, y);
            }
            sc.close();
            Point[] pts = new Point[n];
            System.arraycopy(buf, 0, pts, 0, n);
            return pts;
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Could not open file: " + filename);
        }
    }

    /* ============================================================
       Pretty progress bar
       ============================================================ */
    private static void progressBar(int current, int total, String label) {
        int width = 40;
        int filled = (int) ((current / (double) total) * width);

        StringBuilder sb = new StringBuilder();
        sb.append("\r[");
        for (int i = 0; i < filled; i++) sb.append("█");
        for (int i = filled; i < width; i++) sb.append(" ");
        sb.append("] ");
        sb.append(String.format("%d/%d %s", current, total, label));
        System.out.print(sb.toString());
        if (current == total) System.out.println();
    }

    /* ============================================================
       Time brute-force nearest() queries
       ============================================================ */
    private static double timeBrute(PSBruteForce<Integer> bf, int numQueries, Random r) {

        for (int i = 0; i < WARMUP_QUERIES; i++) {
            bf.nearest(new Point(r.nextDouble(), r.nextDouble()));
        }

        long start = System.nanoTime();
        for (int i = 0; i < numQueries; i++) {
            bf.nearest(new Point(r.nextDouble(), r.nextDouble()));
            if (i % 500 == 0) progressBar(i, numQueries, "Brute-force queries");
        }
        long end = System.nanoTime();
        progressBar(numQueries, numQueries, "Brute-force queries");

        return numQueries / ((end - start) / 1e9);
    }

    /* ============================================================
       Time kd-tree nearest()
       ============================================================ */
    private static double timeKd(PSKDTree<Integer> kd, int numQueries, Random r) {

        for (int i = 0; i < WARMUP_QUERIES; i++) {
            kd.nearest(new Point(r.nextDouble(), r.nextDouble()));
        }

        long start = System.nanoTime();
        for (int i = 0; i < numQueries; i++) {
            kd.nearest(new Point(r.nextDouble(), r.nextDouble()));
            if (i % 500 == 0) progressBar(i, numQueries, "Kd-tree queries");
        }
        long end = System.nanoTime();
        progressBar(numQueries, numQueries, "Kd-tree queries");

        return numQueries / ((end - start) / 1e9);
    }

    /* ============================================================
       Compute median of array
       ============================================================ */
    private static double median(double[] arr) {
        Arrays.sort(arr);
        int n = arr.length;
        if (n % 2 == 1) return arr[n / 2];
        return 0.5 * (arr[n/2 - 1] + arr[n/2]);
    }

    /* ============================================================
       MAIN: Auto-runs brute-force + kd-tree for multiple rounds
       ============================================================ */
    public static void main(String[] args) {
        if (args.length != 3) {
            System.out.println("Usage: java CombinedNNTesterPro <file> <numQueries> <rounds>");
            return;
        }

        String filename = args[0];
        int numQueries = Integer.parseInt(args[1]);
        int rounds = Integer.parseInt(args[2]);
        Random rand = new Random(12345);

        System.out.println("Loading points...");
        Point[] pts = loadPointsArray(filename);
        int N = pts.length;
        System.out.println("Loaded " + N + " points.\n");

        /* ---- Build brute-force ---- */
        System.out.println("Building brute-force structure...");
        long t0 = System.nanoTime();
        PSBruteForce<Integer> bf = new PSBruteForce<>();
        for (int i = 0; i < N; i++) bf.put(pts[i], i);
        long t1 = System.nanoTime();
        double bfBuild = (t1 - t0) / 1e9;
        System.out.printf("Brute-force build time: %.4f sec\n\n", bfBuild);

        /* ---- Build kd-tree ---- */
        System.out.println("Building kd-tree structure...");
        long t2 = System.nanoTime();
        PSKDTree<Integer> kd = new PSKDTree<>();
        for (int i = 0; i < N; i++) kd.put(pts[i], i);
        long t3 = System.nanoTime();
        double kdBuild = (t3 - t2) / 1e9;
        System.out.printf("Kd-tree build time: %.4f sec\n\n", kdBuild);

        /* ---- Auto-run timing rounds ---- */
        double[] bfResults = new double[rounds];
        double[] kdResults = new double[rounds];

        for (int r = 0; r < rounds; r++) {
            System.out.println("\n===== ROUND " + (r+1) + "/" + rounds + " =====");

            bfResults[r] = timeBrute(bf, numQueries, rand);
            System.out.printf("Brute-force: %.2f queries/sec\n", bfResults[r]);

            kdResults[r] = timeKd(kd, numQueries, rand);
            System.out.printf("Kd-tree:     %.2f queries/sec\n", kdResults[r]);
        }

        /* ---- Final report ---- */
        System.out.println("\n================ FINAL RESULTS ================");
        System.out.println("Data file: " + filename);
        System.out.println("Points: " + N);
        System.out.println("Queries per round: " + numQueries);
        System.out.println("Rounds: " + rounds);
        System.out.println("------------------------------------------------");

        System.out.printf("Brute-force median QPS: %.2f\n", median(bfResults));
        System.out.printf("Kd-tree median QPS:     %.2f\n", median(kdResults));
        System.out.println("================================================");
    }
}
