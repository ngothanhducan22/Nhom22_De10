# De 10: Duong di ngan nhat tren do thi (Java OOP)

## 1. Cau truc thu muc
- `src/`: Toan bo ma nguon Java huong doi tuong:
  - `Edge.java`: Bieu dien canh co huong co trong so.
  - `Graph.java`: Bieu dien do thi (danh sach ke, danh sach canh, ma tran trong so) va doc du lieu tu tep.
  - `ShortestPathSolver.java`: Cai dat Dijkstra (Mang & Heap nhi phan), Bellman-Ford (co phat hien chu trinh am), Floyd-Warshall, n lan Dijkstra Heap va bo dem so phep toan co ban (`opCount`).
  - `TestGenerator.java`: Sinh bo du lieu test cho 8 muc kich thuoc (`n = 50..400`) va 6 muc mat do canh (`d = 0.05..0.90`) voi `seed = 2026`, kem bo test nho co dap an, test phan vi du canh am va test chu trinh am.
  - `ExperimentRunner.java`: Kiem thu tinh dung dan, kiem chung phan vi du canh am & chu trinh am, do thoi gian va so phep toan qua 5 lan chay moi muc, xuat du lieu tho ra `data/raw_results.csv`.
  - `ChartPlotter.java`: Doc du lieu tu `data/raw_results.csv` va xuat 4 bieu do PNG (bao gom duong thuc nghiem va duong ly thuyet) vao thu muc `visualization/`.
- `tests/`: Cac tep du lieu dau vao sinh tu dong. Dinh dang moi tep: dong dau chua `n m`, `m` dong tiep theo moi dong chua `u v w`.
- `data/raw_results.csv`: So lieu tho do duoc sau 5 lan chay tren tung bo test.
- `visualization/`: Thu muc chua 4 file bieu do `.png` xuat ra tu `ChartPlotter.java`.

## 2. Huong dan bien dich va chay (Dong lenh hoac Eclipse)
Mo Terminal/CMD tai thu muc goc `Nhom22_De10` va chay lan luot 4 lenh sau:

1. Bien dich toan bo ma nguon Java:
   ```bash
   javac -d bin src/*.java
   ```
2. Sinh du lieu do thi mau vao thu muc `tests/`:
   ```bash
   java -cp bin TestGenerator
   ```
3. Chay kiem thu va thuc nghiem do hieu nang, xuat ra `data/raw_results.csv`:
   ```bash
   java -cp bin ExperimentRunner
   ```
4. Ve 4 bieu do phan tich luu vao thu muc `visualization/`:
   ```bash
   java -cp bin ChartPlotter
   ```

## 3. Phan tich vi sao Dijkstra sai khi co canh am (Phan vi du)
- **Nguyen nhan ban chat:** Thuat toan Dijkstra hoat dong dua tren chien luoc **tham lam (Greedy)**. Tai moi buoc, thuat toan chon dinh `u` chua xet co khoang cach tam thoi `dist[u]` nho nhat va **khoa cung** dinh nay (`visited[u] = true`), khang dinh khong ton tai duong di nao khac toi `u` ngan hon nua. Gia dinh nay chi dung khi moi trong so canh deu khong am (`w >= 0`), vi viec di qua them cac dinh trung gian chi lam tong trong so giu nguyen hoac tang len. Khi do thi co canh trong so am, mot duong di vong qua nhieu dinh hon lai co the lam giam tong chi phi xuong thap hon gia tri da chot truoc do.
- **Do thi phan vi du (`tests/neg_edge_counterexample.txt`):**
  - Do thi co huong gom 3 dinh `{0, 1, 2}`, dinh nguon `s = 0` va 3 canh:
    - `0 -> 1` co trong so `w = 2`
    - `0 -> 2` co trong so `w = 5`
    - `2 -> 1` co trong so `w = -4`
- **Dien bien thuc thi:**
  1. Khoi tao: `dist = [0, INF, INF]`.
  2. Xet dinh `0`: cap nhat `dist[1] = 2`, `dist[2] = 5`.
  3. Buoc tham lam tiep theo: Dijkstra thay `dist[1] = 2 < dist[2] = 5` nen chon **dinh `1`** va **khoa dinh `1`** (`visited[1] = true`).
  4. Xet dinh `2` (`dist[2] = 5`): duyet canh `2 -> 1` (`w = -4`), duong di `0 -> 2 -> 1` co tong chi phi `5 + (-4) = 1 < 2`, nhung vi dinh `1` da bi khoa o buoc 3 nen Dijkstra khong cap nhat lai.
  5. **Ket qua:** Dijkstra tra ve sai `dist = [0, 2, 5]`, trong khi dap an dung (do Bellman-Ford tim duoc) la `dist = [0, 1, 5]`.

## 4. Ket luan thuc nghiem & Nguong mat do (APSP)
- Tren do thi thua (`d = 0.05`), **Dijkstra Heap** `O((n+m) log n)` vuot troi hoan toan ve ca thoi gian thuc thi lan so phep toan so voi **Dijkstra Array** `O(n^2)` va **Bellman-Ford** `O(nm)`.
- Voi bai toan moi cap dinh (APSP) tai `n = 400` (xem bieu do `visualization/apsp_density_threshold.png`), khi do thi thua thi chay `n` lan Dijkstra Heap nhanh hon; tuy nhien khi mat do canh `d` tang len (khoang `d ~ 0.25 - 0.30` tro len, tuc `m` tien dan ve `n^2`), **Floyd-Warshall** `O(n^3)` bat dau nhanh hon do chi thao tac tuan tu tren mang 2 chieu nguyen thuy, khong ton chi phi quan ly cau truc cay Heap va cap phat doi tuong `Node`.

### Bieu do ket qua thuc nghiem
![SSSP Sparse Time](visualization/sssp_sparse_time.png)
![SSSP Sparse Ops](visualization/sssp_sparse_ops.png)
![APSP Dense Time](visualization/apsp_dense_time.png)
![APSP Density Threshold](visualization/apsp_density_threshold.png)
