package data_structure_algorithm.leetcode;

public class _1971validPath {

    public static class Solution1 {

        /**
         UF
         */
        public boolean validPath(int n, int[][] edges, int source, int destination) {
            UnionFind uf = new UnionFind(n);
            for (int[] edge : edges) {
                int p = edge[0], q = edge[1];
                // if (uf.connected(p, q)) continue;
                uf.union(p, q);
            }
            return uf.connected(source, destination);
        }

        public class UnionFind {
            private int n;
            private int[] parent;

            public UnionFind(int n) {
                this.n = n;
                this.parent = new int[n];
                for (int i = 0; i < n; i++) {
                    parent[i] = i;
                }
            }

            private int find(int x) {
                while (parent[x] != x) {
                    parent[x] = parent[parent[x]];
                    x = parent[x];
                }
                return x;
            }

            public void union(int p, int q) {
                int rootP = find(p), rootQ = find(q);
                if (rootP == rootQ) return;
                parent[rootP] = rootQ;
                n--;
            }

            public boolean connected(int p, int q) {
                return find(p) == find(q);
            }
        }

    }

}
