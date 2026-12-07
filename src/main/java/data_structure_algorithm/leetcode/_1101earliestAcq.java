package data_structure_algorithm.leetcode;

import java.util.Arrays;

public class _1101earliestAcq {

    public static class Solution1 {

        /**
         排序 + 并查集：按时间戳升序加边，连通分量数第一次变成1时的时间戳就是答案
         时间复杂度：O(MlogM + M*logN)（M为logs数量，N为人数）
         空间复杂度：O(N)
         */
        public int earliestAcq(int[][] logs, int n) {
            // 按时间戳升序
            Arrays.sort(logs, (a, b) -> a[0] - b[0]);

            UnionFind uf = new UnionFind(n);
            for (int[] log : logs) {
                uf.union(log[1], log[2]);
                // 所有人都连通
                if (uf.count() == 1) return log[0];
            }
            return -1;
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

            public int count() {
                return count;
            }
        }

    }

}
