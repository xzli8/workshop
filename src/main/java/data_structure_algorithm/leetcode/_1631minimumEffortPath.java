package data_structure_algorithm.leetcode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

public class _1631minimumEffortPath {

    public static class Solution1 {

        /**
         Dijkstra + PriorityQueue: O(NlogN), O(N)
         */
        public int minimumEffortPath(int[][] heights) {

            // 初始化体力耗费数组
            int m = heights.length, n = heights[0].length;
            int[][] costs = new int[m][n];
            for (int i = 0; i < m; i++) {
                Arrays.fill(costs[i], Integer.MAX_VALUE);
            }
            costs[0][0] = 0;

            // 定义方向数组
            int[][] dirs = new int[][] {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

            // 使用优先队列开始遍历，体力耗费最少的排在最前面
            PriorityQueue<State> pq = new PriorityQueue<>((a, b) -> a.cost - b.cost);
            pq.offer(new State(0, 0, 0));
            while (!pq.isEmpty()) {
                // 处理当前节点
                State cur = pq.poll();
                if (cur.cost > costs[cur.x][cur.y]) {
                    continue;
                }

                // 访问相邻节点
                for (int[] dir : dirs) {
                    // 计算相邻节点坐标
                    int x = cur.x + dir[0], y = cur.y + dir[1];

                    // 判断是否越界
                    if (x < 0 || x >= m || y < 0 || y >= n) {
                        continue;
                    }

                    // 计算体力耗费
                    int cost = Math.max(cur.cost, Math.abs(heights[cur.x][cur.y] - heights[x][y]));
                    if (cost < costs[x][y]) {
                        costs[x][y] = cost;
                        pq.offer(new State(x, y, cost));
                    }
                }
            }
            return costs[m-1][n-1];
        }

        class State {
            int x, y, cost;
            State (int x, int y, int cost) {
                this.x = x;
                this.y = y;
                this.cost = cost;
            }
        }

    }


    public static class Solution2 {

        /**
         排序 + 并查集：格子为节点（二维转一维：x * n + y），相邻格子之间是一条边（权重为高度差）
         按权重升序加边，起点和终点第一次连通时，当前这条边的权重就是答案
         时间复杂度：O(MN * log(MN))
         空间复杂度：O(MN)
         */
        public int minimumEffortPath(int[][] heights) {
            // 建边：每个格子只连右边和下边，避免重复
            int m = heights.length, n = heights[0].length;
            List<int[]> edges = new ArrayList<>();
            for (int x = 0; x < m; x++) {
                for (int y = 0; y < n; y++) {
                    int id = x * n + y;
                    if (y + 1 < n) {
                        edges.add(new int[]{id, id + 1, Math.abs(heights[x][y] - heights[x][y + 1])});
                    }
                    if (x + 1 < m) {
                        edges.add(new int[]{id, id + n, Math.abs(heights[x][y] - heights[x + 1][y])});
                    }
                }
            }

            // 将所有边按照权重大小，从小到大排序
            Collections.sort(edges, (e1, e2) -> e1[2] - e2[2]);

            UnionFind uf = new UnionFind(m * n);
            for (int[] edge : edges) {
                uf.union(edge[0], edge[1]);
                // 起点和终点连通
                if (uf.connected(0, m * n - 1)) return edge[2];
            }
            // 只有一个格子
            return 0;
        }

        class UnionFind {
            private int count;
            private int[] parents;

            public UnionFind(int n) {
                this.count = n;
                parents = new int[n];
                for (int i = 0; i < n; i++) {
                    parents[i] = i;
                }
            }

            // 返回某节点x的根节点(核心方法)
            public int find(int x) {
                if (parents[x] != x) {
                    parents[x] = find(parents[x]);
                }
                return parents[x];
            }

            public void union(int p, int q) {
                int rootP = find(p), rootQ = find(q);
                if (rootP == rootQ) return;
                parents[rootP] = rootQ;
                count--;
            }

            public boolean connected(int p, int q) {
                return find(p) == find(q);
            }

            public int count() {
                return count;
            }
        }

    }


    public static class Solution3 {

        /**
         * BinarySearch + BFS
         */

    }

}
