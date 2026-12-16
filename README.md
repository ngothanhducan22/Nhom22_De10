# Đề 10: Đường đi ngắn nhất trên đồ thị (Java OOP)

## 1. Cấu trúc thư mục
- `src/`: Toàn bộ mã nguồn Java hướng đối tượng:
  - `Edge.java`: Biểu diễn cạnh có hướng có trọng số.
  - `Graph.java`: Biểu diễn đồ thị (danh sách kề, danh sách cạnh, ma trận trọng số) và đọc dữ liệu từ tệp.
  - `ShortestPathSolver.java`: Cài đặt Dijkstra (Mảng & Heap nhị phân), Bellman-Ford (có phát hiện chu trình âm), Floyd-Warshall, `n` lần Dijkstra Heap và bộ đếm số phép toán cơ bản (`opCount`).
  - `TestGenerator.java`: Sinh bộ dữ liệu test cho 8 mức kích thước (`n = 50..400`) và 6 mức mật độ cạnh (`d = 0.05..0.90`) với `seed = 2026`, kèm bộ test nhỏ có đáp án, test phản ví dụ cạnh âm và test chu trình âm.
  - `ExperimentRunner.java`: Kiểm thử tính đúng đắn, kiểm chứng phản ví dụ cạnh âm & chu trình âm, đo thời gian và số phép toán qua 5 lần chạy mỗi mức, xuất dữ liệu thô ra `data/raw_results.csv`.
  - `ChartPlotter.java`: Đọc dữ liệu từ `data/raw_results.csv` và xuất 4 biểu đồ PNG (bao gồm đường thực nghiệm và đường lý thuyết) vào thư mục `visualization/`.
- `tests/`: Các tệp dữ liệu đầu vào sinh tự động. Định dạng mỗi tệp: dòng đầu chứa `n m`, `m` dòng tiếp theo mỗi dòng chứa `u v w`.
- `data/raw_results.csv`: Số liệu thô đo được sau 5 lần chạy trên từng bộ test.
- `visualization/`: Thư mục chứa 4 file biểu đồ `.png` xuất ra từ `ChartPlotter.java`.

## 2. Hướng dẫn biên dịch và chạy (Dòng lệnh hoặc Eclipse)
Mở Terminal/CMD tại thư mục gốc `Nhom22_De10` và chạy lần lượt 4 lệnh sau:

1. Biên dịch toàn bộ mã nguồn Java:
   ```bash
   javac -d bin src/*.java
   ```
2. Sinh dữ liệu đồ thị mẫu vào thư mục `tests/`:
   ```bash
   java -cp bin TestGenerator
   ```
3. Chạy kiểm thử và thực nghiệm đo hiệu năng, xuất ra `data/raw_results.csv`:
   ```bash
   java -cp bin ExperimentRunner
   ```
4. Vẽ 4 biểu đồ phân tích lưu vào thư mục `visualization/`:
   ```bash
   java -cp bin ChartPlotter
   ```

## 3. Phân tích vì sao Dijkstra sai khi có cạnh âm (Phản ví dụ)
- **Nguyên nhân bản chất:** Thuật toán Dijkstra hoạt động dựa trên chiến lược **tham lam (Greedy)**. Tại mỗi bước, thuật toán chọn đỉnh `u` chưa xét có khoảng cách tạm thời `dist[u]` nhỏ nhất và **khóa cứng** đỉnh này (`visited[u] = true`), khẳng định không tồn tại đường đi nào khác tới `u` ngắn hơn nữa. Giả định này chỉ đúng khi mọi trọng số cạnh đều không âm (`w >= 0`), vì việc đi qua thêm các đỉnh trung gian chỉ làm tổng trọng số giữ nguyên hoặc tăng lên. Khi đồ thị có cạnh trọng số âm, một đường đi vòng qua nhiều đỉnh hơn lại có thể làm giảm tổng chi phí xuống thấp hơn giá trị đã chốt trước đó.
- **Đồ thị phản ví dụ (`tests/neg_edge_counterexample.txt`):**
  - Đồ thị có hướng gồm 3 đỉnh `{0, 1, 2}`, đỉnh nguồn `s = 0` và 3 cạnh:
    - `0 -> 1` có trọng số `w = 2`
    - `0 -> 2` có trọng số `w = 5`
    - `2 -> 1` có trọng số `w = -4`
- **Diễn biến thực thi:**
  1. Khởi tạo: `dist = [0, INF, INF]`.
  2. Xét đỉnh `0`: cập nhật `dist[1] = 2`, `dist[2] = 5`.
  3. Bước tham lam tiếp theo: Dijkstra thấy `dist[1] = 2 < dist[2] = 5` nên chọn **đỉnh `1`** và **khóa đỉnh `1`** (`visited[1] = true`).
  4. Xét đỉnh `2` (`dist[2] = 5`): duyệt cạnh `2 -> 1` (`w = -4`), đường đi `0 -> 2 -> 1` có tổng chi phí `5 + (-4) = 1 < 2`, nhưng vì đỉnh `1` đã bị khóa ở bước 3 nên Dijkstra không cập nhật lại.
  5. **Kết quả:** Dijkstra trả về sai `dist = [0, 2, 5]`, trong khi đáp án đúng (do Bellman-Ford tìm được) là `dist = [0, 1, 5]`.

## 4. Kết luận thực nghiệm & Ngưỡng mật độ (APSP)
- Trên đồ thị thưa (`d = 0.05`), **Dijkstra Heap** `O((n+m) log n)` (~`0.19 ms`, ~`9.6e3` phép toán tại `n = 400`) vượt trội hoàn toàn về cả thời gian thực thi lẫn số phép toán so với **Dijkstra Array** `O(n^2)` (~`0.40 ms`, ~`1.71e5` phép toán) và **Bellman-Ford** `O(nm)` (~`0.29 ms`, ~`7.6e4` phép toán).
- Với bài toán mọi cặp đỉnh (APSP) tại `n = 400` (xem biểu đồ `visualization/apsp_density_threshold.png`), khi đồ thị thưa (`d < 0.16`) thì chạy `n` lần Dijkstra Heap (~`66 - 108 ms`) nhanh hơn Floyd-Warshall (~`114 - 118 ms`). Hai đường giao nhau ngay sau mốc `d = 0.15` tại ngưỡng mật độ **`d* ≈ 0.17 – 0.20`** (thuộc vùng chuyển tiếp `d* ≈ 0.16 – 0.25`); khi mật độ cạnh vượt ngưỡng này (từ `d ≥ 0.30` tới `d = 0.90`, tức `m` tiến dần về `n^2`), **Floyd-Warshall** `O(n^3)` (~`120 - 124 ms`) nhanh hơn rõ rệt (tới ~3.3 lần so với ~`409 ms` của `n` lần Dijkstra Heap) do chỉ thao tác tuần tự trên mảng 2 chiều nguyên thủy, không tốn chi phí quản lý cấu trúc cây Heap và cấp phát đối tượng `Node`.

### Biểu đồ kết quả thực nghiệm
![SSSP Sparse Time](visualization/sssp_sparse_time.png)
![SSSP Sparse Ops](visualization/sssp_sparse_ops.png)
![APSP Dense Time](visualization/apsp_dense_time.png)
![APSP Density Threshold](visualization/apsp_density_threshold.png)
