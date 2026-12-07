package data_structure_algorithm.leetcode;

public class _947removeStones {

    public static class Solution1 {

        /**
         并查集：石头为节点，同行或同列的两块石头合并
         一个连通分量有k块石头，最多移除k-1块（最后一块没有同行或同列的石头，移不走）-> 答案 = 石头数 - 连通分量数
         时间复杂度：O(N^2 * logN)
         空间复杂度：O(N)
         */
        public int removeStones(int[][] stones) {
            int n = stones.length;
            UnionFind uf = new UnionFind(n);
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    // 同行或同列
                    if (stones[i][0] == stones[j][0] || stones[i][1] == stones[j][1]) {
                        uf.union(i, j);
                    }
                }
            }
            return n - uf.count();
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
