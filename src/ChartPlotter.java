import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

public class ChartPlotter {

    static class DataSeries {
        String name;
        Color color;
        boolean dashed;
        double[] x;
        double[] y;

        public DataSeries(String name, Color color, boolean dashed, double[] x, double[] y) {
            this.name = name;
            this.color = color;
            this.dashed = dashed;
            this.x = x;
            this.y = y;
        }
    }

    static class Record {
        String category;
        int n;
        double density;
        String algorithm;
        double timeMs;
        long opCount;

        public Record(String category, int n, double density, String algorithm, double timeMs, long opCount) {
            this.category = category;
            this.n = n;
            this.density = density;
            this.algorithm = algorithm;
            this.timeMs = timeMs;
            this.opCount = opCount;
        }
    }

    public static void main(String[] args) throws IOException {
        File visDir = new File("visualization");
        if (!visDir.exists()) visDir.mkdirs();

        List<Record> records = loadCSV("data/raw_results.csv");
        if (records.isEmpty()) {
            System.err.println("Loi: Khong doc duoc du lieu hop le tu data/raw_results.csv. Hay chay ExperimentRunner truoc!");
            return;
        }

        double[] sizes = {50, 100, 150, 200, 250, 300, 350, 400};
        double[] densities = {0.05, 0.15, 0.30, 0.50, 0.70, 0.90};

        // 1. Bieu do SSSP tren do thi thua (d = 0.05) - Thoi gian thuc thi + Duong ly thuyet c*n^2
        double[] yArrTime = getMeanBySize(records, "SSSP", 0.05, "Dijkstra_Array", sizes, true);
        double[] yHeapTime = getMeanBySize(records, "SSSP", 0.05, "Dijkstra_Heap", sizes, true);
        double[] yBFTime = getMeanBySize(records, "SSSP", 0.05, "Bellman_Ford", sizes, true);

        double cArr = yArrTime[yArrTime.length - 1] / (sizes[sizes.length - 1] * sizes[sizes.length - 1]);
        double[] yTheoryN2 = new double[sizes.length];
        for (int i = 0; i < sizes.length; i++) yTheoryN2[i] = cArr * sizes[i] * sizes[i];

        List<DataSeries> ssspTimeSeries = Arrays.asList(
                new DataSeries("Dijkstra Array (Thuc nghiem)", new Color(31, 119, 180), false, sizes, yArrTime),
                new DataSeries("Dijkstra Heap (Thuc nghiem)", new Color(44, 160, 44), false, sizes, yHeapTime),
                new DataSeries("Bellman-Ford (Thuc nghiem)", new Color(255, 127, 14), false, sizes, yBFTime),
                new DataSeries("Ly thuyet c*n^2", Color.BLACK, true, sizes, yTheoryN2)
        );
        drawChart("So sanh cac giai thuat mot nguon (SSSP) tren do thi thua (d = 0.05)",
                "So dinh n", "Thoi gian thuc thi trung binh (ms)",
                ssspTimeSeries, "visualization/sssp_sparse_time.png");

        // 2. Bieu do SSSP - So phep toan co ban (op_count)
        double[] yArrOps = getMeanBySize(records, "SSSP", 0.05, "Dijkstra_Array", sizes, false);
        double[] yHeapOps = getMeanBySize(records, "SSSP", 0.05, "Dijkstra_Heap", sizes, false);
        double[] yBFOps = getMeanBySize(records, "SSSP", 0.05, "Bellman_Ford", sizes, false);

        List<DataSeries> ssspOpsSeries = Arrays.asList(
                new DataSeries("Dijkstra Array", new Color(31, 119, 180), false, sizes, yArrOps),
                new DataSeries("Dijkstra Heap", new Color(44, 160, 44), false, sizes, yHeapOps),
                new DataSeries("Bellman-Ford", new Color(255, 127, 14), false, sizes, yBFOps)
        );
        drawChart("So phep toan co ban cua nhom giai thuat SSSP (d = 0.05)",
                "So dinh n", "So phep toan co ban (op_count)",
                ssspOpsSeries, "visualization/sssp_sparse_ops.png");

        // 3. Bieu do APSP - Xac dinh nguong mat do giua Floyd-Warshall va n lan Dijkstra Heap (n = 400)
        double[] yFWByDen = getMeanByDensity(records, "APSP", 400, "Floyd_Warshall", densities);
        double[] yNDijByDen = getMeanByDensity(records, "APSP", 400, "N_Dijkstra_Heap", densities);

        List<DataSeries> densitySeries = Arrays.asList(
                new DataSeries("Floyd-Warshall O(n^3)", new Color(214, 39, 40), false, densities, yFWByDen),
                new DataSeries("n lan Dijkstra Heap O(n(n+m)log n)", new Color(31, 119, 180), false, densities, yNDijByDen)
        );
        drawChart("Xac dinh nguong mat do giua Floyd-Warshall va n lan Dijkstra (n = 400)",
                "Mat do canh d = m / (n(n-1))", "Thoi gian thuc thi trung binh (ms)",
                densitySeries, "visualization/apsp_density_threshold.png");

        // 4. Bieu do APSP theo kich thuoc n tren do thi day (d = 0.70) + Duong ly thuyet c*n^3
        double[] yFWTime = getMeanBySize(records, "APSP", 0.70, "Floyd_Warshall", sizes, true);
        double[] yNDijTime = getMeanBySize(records, "APSP", 0.70, "N_Dijkstra_Heap", sizes, true);

        double cFW = yFWTime[yFWTime.length - 1] / Math.pow(sizes[sizes.length - 1], 3);
        double[] yTheoryN3 = new double[sizes.length];
        for (int i = 0; i < sizes.length; i++) yTheoryN3[i] = cFW * Math.pow(sizes[i], 3);

        List<DataSeries> apspTimeSeries = Arrays.asList(
                new DataSeries("Floyd-Warshall (Thuc nghiem)", new Color(214, 39, 40), false, sizes, yFWTime),
                new DataSeries("n lan Dijkstra Heap (Thuc nghiem)", new Color(31, 119, 180), false, sizes, yNDijTime),
                new DataSeries("Ly thuyet c*n^3", Color.BLACK, true, sizes, yTheoryN3)
        );
        drawChart("So sanh nhom giai thuat moi cap dinh (APSP) tren do thi day (d = 0.70)",
                "So dinh n", "Thoi gian thuc thi trung binh (ms)",
                apspTimeSeries, "visualization/apsp_dense_time.png");

        System.out.println("Hoan tat ve 4 bieu do PNG vao thu muc visualization/ bang Java!");
    }

    private static List<Record> loadCSV(String path) throws IOException {
        List<Record> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine(); // Bo qua dong tieu de
            while ((line = br.readLine()) != null) {
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) continue;
                String[] parts = line.contains(";") ? line.split(";") : line.split(",");
                if (parts.length < 9) continue;
                try {
                    String cat = parts[0].trim();
                    int n = Integer.parseInt(parts[1].trim());
                    double d = Double.parseDouble(parts[3].trim());
                    String alg = parts[6].trim();
                    double timeMs = Double.parseDouble(parts[7].trim());
                    long opCount = Long.parseLong(parts[8].trim());
                    list.add(new Record(cat, n, d, alg, timeMs, opCount));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return list;
    }

    private static double[] getMeanBySize(List<Record> records, String cat, double density, String alg, double[] sizes, boolean isTime) {
        double[] result = new double[sizes.length];
        for (int i = 0; i < sizes.length; i++) {
            int targetN = (int) sizes[i];
            double sum = 0;
            int count = 0;
            for (Record r : records) {
                if (r.category.equals(cat) && r.n == targetN && Math.abs(r.density - density) < 1e-4 && r.algorithm.equals(alg)) {
                    sum += isTime ? r.timeMs : r.opCount;
                    count++;
                }
            }
            result[i] = count > 0 ? sum / count : 0;
        }
        return result;
    }

    private static double[] getMeanByDensity(List<Record> records, String cat, int targetN, String alg, double[] densities) {
        double[] result = new double[densities.length];
        for (int i = 0; i < densities.length; i++) {
            double targetD = densities[i];
            double sum = 0;
            int count = 0;
            for (Record r : records) {
                if (r.category.equals(cat) && r.n == targetN && Math.abs(r.density - targetD) < 1e-4 && r.algorithm.equals(alg)) {
                    sum += r.timeMs;
                    count++;
                }
            }
            result[i] = count > 0 ? sum / count : 0;
        }
        return result;
    }

    private static void drawChart(String title, String xLabel, String yLabel, List<DataSeries> seriesList, String outputPath) throws IOException {
        int width = 1000;
        int height = 650;
        int padLeft = 110;
        int padRight = 50;
        int padTop = 70;
        int padBottom = 90;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Nen trang
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        // Tim min/max cua X va Y
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = 0, maxY = -Double.MAX_VALUE;
        for (DataSeries s : seriesList) {
            for (double val : s.x) {
                if (val < minX) minX = val;
                if (val > maxX) maxX = val;
            }
            for (double val : s.y) {
                if (val > maxY) maxY = val;
            }
        }
        if (maxY == 0) maxY = 1.0;
        maxY *= 1.12; // Tao khoang trong phia tren

        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        // Ve luoi ngang & chia truc Y (6 muc)
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int numYTicks = 6;
        for (int i = 0; i <= numYTicks; i++) {
            double valY = minY + (maxY - minY) * i / numYTicks;
            int py = padTop + plotH - (int) ((valY - minY) / (maxY - minY) * plotH);

            g2.setColor(new Color(230, 230, 230));
            g2.drawLine(padLeft, py, padLeft + plotW, py);

            g2.setColor(Color.DARK_GRAY);
            String labelY = (maxY >= 10000) ? String.format(Locale.US, "%.1e", valY) : String.format(Locale.US, "%.2f", valY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(labelY, padLeft - fm.stringWidth(labelY) - 10, py + 4);
        }

        // Ve luoi doc & chia truc X theo cac diem du lieu dau tien
        double[] refX = seriesList.get(0).x;
        for (double valX : refX) {
            int px = padLeft + (int) ((valX - minX) / (maxX - minX) * plotW);
            g2.setColor(new Color(230, 230, 230));
            g2.drawLine(px, padTop, px, padTop + plotH);

            g2.setColor(Color.DARK_GRAY);
            String labelX = (valX == (int) valX) ? String.valueOf((int) valX) : String.format(Locale.US, "%.2f", valX);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(labelX, px - fm.stringWidth(labelX) / 2, padTop + plotH + 22);
        }

        // Ve khung truc toa do
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRect(padLeft, padTop, plotW, plotH);

        // Ve tieu de bieu do & ten 2 truc
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics titleFm = g2.getFontMetrics();
        g2.drawString(title, (width - titleFm.stringWidth(title)) / 2, 38);

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics xFm = g2.getFontMetrics();
        g2.drawString(xLabel, padLeft + (plotW - xFm.stringWidth(xLabel)) / 2, height - 25);

        // Xoay chu cho truc Y
        AffineTransform origTransform = g2.getTransform();
        g2.rotate(-Math.PI / 2);
        FontMetrics yFm = g2.getFontMetrics();
        g2.drawString(yLabel, -(padTop + (plotH + yFm.stringWidth(yLabel)) / 2), 28);
        g2.setTransform(origTransform);

        // Ve tung duong du lieu
        for (DataSeries s : seriesList) {
            g2.setColor(s.color);
            if (s.dashed) {
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 6}, 0));
            } else {
                g2.setStroke(new BasicStroke(2.5f));
            }

            int[] pxArr = new int[s.x.length];
            int[] pyArr = new int[s.y.length];
            for (int i = 0; i < s.x.length; i++) {
                pxArr[i] = padLeft + (int) ((s.x[i] - minX) / (maxX - minX) * plotW);
                pyArr[i] = padTop + plotH - (int) ((s.y[i] - minY) / (maxY - minY) * plotH);
            }

            for (int i = 0; i < pxArr.length - 1; i++) {
                g2.drawLine(pxArr[i], pyArr[i], pxArr[i + 1], pyArr[i + 1]);
            }

            if (!s.dashed) {
                for (int i = 0; i < pxArr.length; i++) {
                    g2.fillOval(pxArr[i] - 4, pyArr[i] - 4, 8, 8);
                }
            }
        }

        // Ve hop chu thich (Legend) o goc tren ben trai vung do thi
        int legX = padLeft + 20;
        int legY = padTop + 20;
        int legW = 310;
        int legH = seriesList.size() * 25 + 14;

        g2.setColor(new Color(255, 255, 255, 230));
        g2.fillRect(legX, legY, legW, legH);
        g2.setColor(Color.GRAY);
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawRect(legX, legY, legW, legH);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int i = 0; i < seriesList.size(); i++) {
            DataSeries s = seriesList.get(i);
            int itemY = legY + 20 + i * 25;
            g2.setColor(s.color);
            if (s.dashed) {
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6, 4}, 0));
            } else {
                g2.setStroke(new BasicStroke(2.5f));
            }
            g2.drawLine(legX + 10, itemY - 4, legX + 40, itemY - 4);
            if (!s.dashed) g2.fillOval(legX + 21, itemY - 8, 8, 8);

            g2.setColor(Color.BLACK);
            g2.drawString(s.name, legX + 50, itemY);
        }

        g2.dispose();
        ImageIO.write(img, "png", new File(outputPath));
    }
}