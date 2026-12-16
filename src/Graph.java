import java.io.*;
import java.util.*;

public class Graph {
    public static final long INF = (long) 1e15;
    private final int n;
    private final int m;
    private final List<List<Edge>> adjList;
    private final List<Edge> edgeList;
    private final long[][] adjMatrix;

    public Graph(int n, int m) {
        this.n = n;
        this.m = m;
        this.adjList = new ArrayList<>(n);
        this.edgeList = new ArrayList<>(m);
        this.adjMatrix = new long[n][n];

        for (int i = 0; i < n; i++) {
            adjList.add(new ArrayList<>());
            Arrays.fill(adjMatrix[i], INF);
            adjMatrix[i][i] = 0;
        }
    }

    public void addEdge(int u, int v, long w) {
        Edge e = new Edge(u, v, w);
        adjList.get(u).add(e);
        edgeList.add(e);
        if (w < adjMatrix[u][v]) {
            adjMatrix[u][v] = w;
        }
    }

    public int getN() { return n; }
    public int getM() { return m; }
    public List<List<Edge>> getAdjList() { return adjList; }
    public List<Edge> getEdgeList() { return edgeList; }
    public long[][] getAdjMatrix() { return adjMatrix; }

    public static Graph loadFromFile(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            int n = Integer.parseInt(st.nextToken());
            int m = Integer.parseInt(st.nextToken());
            Graph g = new Graph(n, m);
            for (int i = 0; i < m; i++) {
                st = new StringTokenizer(br.readLine());
                int u = Integer.parseInt(st.nextToken());
                int v = Integer.parseInt(st.nextToken());
                long w = Long.parseLong(st.nextToken());
                g.addEdge(u, v, w);
            }
            return g;
        }
    }
}