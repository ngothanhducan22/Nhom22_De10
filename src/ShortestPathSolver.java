import java.util.*;

public class ShortestPathSolver {
    private long opCount;

    public long getOpCount() {
        return opCount;
    }

    private static class Node implements Comparable<Node> {
        int id;
        long dist;

        Node(int id, long dist) {
            this.id = id;
            this.dist = dist;
        }

        @Override
        public int compareTo(Node other) {
            return Long.compare(this.dist, other.dist);
        }
    }

    // 1. Dijkstra su dung Mang - O(n^2)
    public long[] dijkstraArray(Graph g, int src) {
        opCount = 0;
        int n = g.getN();
        long[] dist = new long[n];
        boolean[] visited = new boolean[n];
        Arrays.fill(dist, Graph.INF);
        dist[src] = 0;

        for (int step = 0; step < n; step++) {
            int u = -1;
            for (int v = 0; v < n; v++) {
                opCount++; // Phep so sanh tim dinh min
                if (!visited[v] && (u == -1 || dist[v] < dist[u])) {
                    u = v;
                    opCount++; // Phep gan
                }
            }
            if (u == -1 || dist[u] == Graph.INF) break;
            visited[u] = true;

            for (Edge e : g.getAdjList().get(u)) {
                int v = e.getTo();
                opCount++; // Phep so sanh thu gian canh
                if (!visited[v] && dist[u] + e.getWeight() < dist[v]) {
                    dist[v] = dist[u] + e.getWeight();
                    opCount++; // Phep gan cap nhat khoang cach
                }
            }
        }
        return dist;
    }

    // 2. Dijkstra su dung Heap nhi phan - O((n + m) log n)
    public long[] dijkstraHeap(Graph g, int src) {
        opCount = 0;
        int n = g.getN();
        long[] dist = new long[n];
        Arrays.fill(dist, Graph.INF);
        dist[src] = 0;

        PriorityQueue<Node> pq = new PriorityQueue<>();
        pq.offer(new Node(src, 0));

        while (!pq.isEmpty()) {
            Node curr = pq.poll();
            opCount++; // Thao tac lay tu Heap
            int u = curr.id;
            if (curr.dist > dist[u]) continue;

            for (Edge e : g.getAdjList().get(u)) {
                int v = e.getTo();
                opCount++; // Phep so sanh thu gian canh
                if (dist[u] + e.getWeight() < dist[v]) {
                    dist[v] = dist[u] + e.getWeight();
                    opCount++; // Phep gan
                    pq.offer(new Node(v, dist[v]));
                }
            }
        }
        return dist;
    }

    // 3. Bellman-Ford - O(nm) co phat hien chu trinh am
    public long[] bellmanFord(Graph g, int src) {
        opCount = 0;
        int n = g.getN();
        long[] dist = new long[n];
        Arrays.fill(dist, Graph.INF);
        dist[src] = 0;

        List<Edge> edges = g.getEdgeList();
        for (int i = 0; i < n - 1; i++) {
            boolean changed = false;
            for (Edge e : edges) {
                opCount++; // Phep so sanh thu gian
                if (dist[e.getFrom()] != Graph.INF && dist[e.getFrom()] + e.getWeight() < dist[e.getTo()]) {
                    dist[e.getTo()] = dist[e.getFrom()] + e.getWeight();
                    opCount++; // Phep gan
                    changed = true;
                }
            }
            if (!changed) break;
        }

        // Kiem tra chu trinh am
        for (Edge e : edges) {
            opCount++;
            if (dist[e.getFrom()] != Graph.INF && dist[e.getFrom()] + e.getWeight() < dist[e.getTo()]) {
                return null; // Phat hien chu trinh am
            }
        }
        return dist;
    }

    // 4. Floyd-Warshall - O(n^3) cho moi cap dinh
    public long[][] floydWarshall(Graph g) {
        opCount = 0;
        int n = g.getN();
        long[][] srcMat = g.getAdjMatrix();
        long[][] dist = new long[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(srcMat[i], 0, dist[i], 0, n);
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (dist[i][k] == Graph.INF) {
                    opCount += n; // Dem kiem tra vong j bo qua
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    opCount++; // Phep so sanh duong qua k
                    if (dist[k][j] != Graph.INF && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        opCount++; // Phep gan
                    }
                }
            }
        }
        return dist;
    }

    // 5. Chay n lan Dijkstra Heap cho moi cap dinh - O(n(n + m) log n)
    public long[][] allPairsDijkstraHeap(Graph g) {
        int n = g.getN();
        long[][] allDist = new long[n][n];
        long totalOps = 0;

        for (int u = 0; u < n; u++) {
            allDist[u] = dijkstraHeap(g, u);
            totalOps += this.opCount;
        }
        this.opCount = totalOps;
        return allDist;
    }
}