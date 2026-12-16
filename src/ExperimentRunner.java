import java.io.*;
import java.util.*;

public class ExperimentRunner {
    private static final int RUNS_PER_TEST = 5; // Moi muc chay 5 lan

    public static void main(String[] args) throws IOException {
        ShortestPathSolver solver = new ShortestPathSolver();

        // Buoc 1: Kiem thu tinh dung dan, phan vi du canh am & phat hien chu trinh am
        verifyCorrectness(solver);

        // Warm-up JVM truoc khi do thoi gian thuc te
        warmUpJVM(solver);

        // Buoc 2: Chay thuc nghiem va ghi so lieu tho ra CSV
        File dataDir = new File("data");
        if (!dataDir.exists()) dataDir.mkdirs();

        try (PrintWriter csv = new PrintWriter(new FileWriter("data/raw_results.csv"))) {
            csv.println("category,n,m,density,sample,run,algorithm,time_ms,op_count");

            for (int n : TestGenerator.SIZES) {
                for (double d : TestGenerator.DENSITIES) {
                    for (int s = 1; s <= TestGenerator.SAMPLES_PER_LEVEL; s++) {
                        String file = String.format(Locale.US, "tests/graph_n%d_d%.2f_s%d.txt", n, d, s);
                        Graph g = Graph.loadFromFile(file);

                        for (int r = 1; r <= RUNS_PER_TEST; r++) {
                            // --- Nhom thuat toan 1 nguon (SSSP) ---
                            long t0 = System.nanoTime();
                            long[] dArr = solver.dijkstraArray(g, 0);
                            double timeArr = (System.nanoTime() - t0) / 1e6;
                            csv.printf(Locale.US, "SSSP,%d,%d,%.2f,%d,%d,Dijkstra_Array,%.4f,%d%n",
                                    n, g.getM(), d, s, r, timeArr, solver.getOpCount());

                            t0 = System.nanoTime();
                            long[] dHeap = solver.dijkstraHeap(g, 0);
                            double timeHeap = (System.nanoTime() - t0) / 1e6;
                            csv.printf(Locale.US, "SSSP,%d,%d,%.2f,%d,%d,Dijkstra_Heap,%.4f,%d%n",
                                    n, g.getM(), d, s, r, timeHeap, solver.getOpCount());

                            t0 = System.nanoTime();
                            long[] dBF = solver.bellmanFord(g, 0);
                            double timeBF = (System.nanoTime() - t0) / 1e6;
                            csv.printf(Locale.US, "SSSP,%d,%d,%.2f,%d,%d,Bellman_Ford,%.4f,%d%n",
                                    n, g.getM(), d, s, r, timeBF, solver.getOpCount());

                            if (!Arrays.equals(dArr, dHeap) || !Arrays.equals(dHeap, dBF)) {
                                throw new AssertionError("Sai lech ket qua SSSP tai n=" + n);
                            }

                            // --- Nhom thuat toan moi cap dinh (APSP) ---
                            t0 = System.nanoTime();
                            long[][] fw = solver.floydWarshall(g);
                            double timeFW = (System.nanoTime() - t0) / 1e6;
                            csv.printf(Locale.US, "APSP,%d,%d,%.2f,%d,%d,Floyd_Warshall,%.4f,%d%n",
                                    n, g.getM(), d, s, r, timeFW, solver.getOpCount());

                            t0 = System.nanoTime();
                            long[][] nDij = solver.allPairsDijkstraHeap(g);
                            double timeNDij = (System.nanoTime() - t0) / 1e6;
                            csv.printf(Locale.US, "APSP,%d,%d,%.2f,%d,%d,N_Dijkstra_Heap,%.4f,%d%n",
                                    n, g.getM(), d, s, r, timeNDij, solver.getOpCount());

                            if (!Arrays.deepEquals(fw, nDij)) {
                                throw new AssertionError("Sai lech ket qua APSP tai n=" + n);
                            }
                        }
                    }
                }
            }
        }
        System.out.println("Hoan tat thuc nghiem. Du lieu da luu vao data/raw_results.csv");
    }

    private static void verifyCorrectness(ShortestPathSolver solver) throws IOException {
        // 1. Kiem thu bo test nho trong so duong
        Graph smallG = Graph.loadFromFile("tests/small_known_in.txt");
        long[] res = solver.dijkstraHeap(smallG, 0);
        long[] expected = {0, 3, 1, 4};
        if (!Arrays.equals(res, expected)) {
            throw new AssertionError("Kiem thu bo test nho that bai!");
        }
        System.out.println("[OK] Kiem thu tinh dung dan tren bo test nho thanh cong.");

        // 2. Kiem chung phan vi du canh am (Dijkstra Array khoa dinh nen tra ve sai, Bellman-Ford dung)
        Graph negEdgeG = Graph.loadFromFile("tests/neg_edge_counterexample.txt");
        long[] dijWrong = solver.dijkstraArray(negEdgeG, 0);
        long[] bfRight = solver.bellmanFord(negEdgeG, 0);
        if (!Arrays.equals(dijWrong, new long[]{0, 2, 5}) || !Arrays.equals(bfRight, new long[]{0, 1, 5})) {
            throw new AssertionError("Kiem thu phan vi du canh am khong khop ky vong!");
        }
        System.out.println("[OK] Phan vi du canh am: Dijkstra Array tra ve sai " + Arrays.toString(dijWrong)
                + ", Bellman-Ford tra ve dung " + Arrays.toString(bfRight));

        // 3. Kiem thu phat hien chu trinh am bang Bellman-Ford
        Graph negCycleG = Graph.loadFromFile("tests/neg_cycle_in.txt");
        if (solver.bellmanFord(negCycleG, 0) != null) {
            throw new AssertionError("Bellman-Ford khong phat hien duoc chu trinh am!");
        }
        System.out.println("[OK] Bellman-Ford phat hien chu trinh am chinh xac (tra ve null).");
    }

    private static void warmUpJVM(ShortestPathSolver solver) throws IOException {
        Graph g = Graph.loadFromFile("tests/graph_n100_d0.30_s1.txt");
        for (int i = 0; i < 10; i++) {
            solver.dijkstraArray(g, 0);
            solver.dijkstraHeap(g, 0);
            solver.bellmanFord(g, 0);
            solver.floydWarshall(g);
            solver.allPairsDijkstraHeap(g);
        }
    }
}