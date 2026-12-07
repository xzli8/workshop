package data_structure_algorithm.leetcode;

import java.util.Arrays;

public class _1697distanceLimitedPathsExist {

    public static class Solution1 {

        /**
         排序 + 并查集（离线查询）：边按长度升序，查询按limit升序
         处理每个查询前，把长度小于limit的边全部加进并查集，再判断p和q是否连通
         limit越大可用的边只增不减 -> 查询按limit升序处理，边可以一路累加，不用重建并查集
         时间复杂度：O(ElogE + QlogQ + (E + Q) * logN)（E边数，Q查询数，N节点数）
         空间复杂度：O(N + Q)
         */
        public boolean[] distanceLimitedPathsExist(int n, int[][] edgeList, int[][] queries) {
            // 边按长度升序
            Arrays.sort(edgeList, (a, b) -> a[2] - b[2]);

            // 查询按limit升序（排下标，保留原顺序用于填结果）
            Integer[] order = new Integer[queries.length];
            for (int i = 0; i < order.length; i++) {
                order[i] = i;
            }
            Arrays.sort(order, (a, b) -> queries[a][2] - queries[b][2]);

            UnionFind uf = new UnionFind(n);
            boolean[] res = new boolean[queries.length];
            // j指向下一条还没加入的边
            int j = 0;
            for (int idx : order) {
                int p = queries[idx][0], q = queries[idx][1], limit = queries[idx][2];
                // 把长度严格小于limit的边都加进来
                while (j < edgeList.length && edgeList[j][2] < limit) {
                    uf.union(edgeList[j][0], edgeList[j][1]);
                    j++;
                }
                res[idx] = uf.connected(p, q);
            }
            return res;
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

}
