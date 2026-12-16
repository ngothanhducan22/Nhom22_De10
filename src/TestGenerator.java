import java.io.*;
import java.util.*;

public class TestGenerator {
    public static final int[] SIZES = {50, 100, 150, 200, 250, 300, 350, 400}; // 8 muc kich thuoc
    public static final double[] DENSITIES = {0.05, 0.15, 0.30, 0.50, 0.70, 0.90}; // Tu thua den day
    public static final int SAMPLES_PER_LEVEL = 5; // Moi muc 5 bo du lieu
    private static final long FIXED_SEED = 2026L;

    public static void main(String[] args) throws IOException {
        File dir = new File("tests");
        if (!dir.exists()) dir.mkdirs();

        Random rand = new Random(FIXED_SEED);

        // 1. Tao bo test nho co dap an da biet de kiem thu tinh dung
        createSmallKnownTest();

        // 2. Tao bo test phan vi du canh am (Dijkstra sai) & test chu trinh am (Bellman-Ford)
        createNegativeTests();

        // 3. Sinh du lieu ngau nhien cho 8 muc kich thuoc x 6 muc mat do x 5 mau
        for (int n : SIZES) {
            for (double d : DENSITIES) {
                int maxEdges = n * (n - 1);
                int m = Math.max(n - 1, (int) (maxEdges * d));
                for (int s = 1; s <= SAMPLES_PER_LEVEL; s++) {
                    String filename = String.format(Locale.US, "tests/graph_n%d_d%.2f_s%d.txt", n, d, s);
                    writeRandomGraph(filename, n, m, rand);
                }
            }
        }
        System.out.println("Hoan tat sinh bo du lieu test voi seed = " + FIXED_SEED);
    }

    private static void createSmallKnownTest() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("tests/small_known_in.txt"))) {
            pw.println("4 5");
            pw.println("0 1 4");
            pw.println("0 2 1");
            pw.println("2 1 2");
            pw.println("1 3 1");
            pw.println("2 3 5");
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter("tests/small_known_out.txt"))) {
            pw.println("0 3 1 4");
        }
    }

    private static void createNegativeTests() throws IOException {
        // Phan vi du canh am (khong co chu trinh am):
        // Duong di dung tu 0 -> 1 la 0 -> 2 -> 1 voi tong chi phi = 5 + (-4) = 1.
        // Dijkstra Array tham lam chot dist[1] = 2 som nen tra ve sai [0, 2, 5].
        try (PrintWriter pw = new PrintWriter(new FileWriter("tests/neg_edge_counterexample.txt"))) {
            pw.println("3 3");
            pw.println("0 1 2");
            pw.println("0 2 5");
            pw.println("2 1 -4");
        }

        // Do thi co chu trinh am: 1 -> 2 -> 1 co tong trong so -3 + 1 = -2 < 0
        try (PrintWriter pw = new PrintWriter(new FileWriter("tests/neg_cycle_in.txt"))) {
            pw.println("3 3");
            pw.println("0 1 4");
            pw.println("1 2 -3");
            pw.println("2 1 1");
        }
    }

    private static void writeRandomGraph(String filename, int n, int m, Random rand) throws IOException {
        Set<Long> used = new HashSet<>(m * 2);
        List<int[]> edges = new ArrayList<>(m);

        // Tao cay khung co huong de dam bao tinh lien thong tu dinh 0
        for (int i = 1; i < n; i++) {
            int p = rand.nextInt(i);
            int w = rand.nextInt(100) + 1;
            used.add((long) p * n + i);
            edges.add(new int[]{p, i, w});
        }

        // Them cac canh ngau nhien con lai
        while (edges.size() < m) {
            int u = rand.nextInt(n);
            int v = rand.nextInt(n);
            if (u == v) continue;
            long key = (long) u * n + v;
            if (used.add(key)) {
                int w = rand.nextInt(100) + 1;
                edges.add(new int[]{u, v, w});
            }
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println(n + " " + edges.size());
            for (int[] e : edges) {
                pw.println(e[0] + " " + e[1] + " " + e[2]);
            }
        }
    }
}