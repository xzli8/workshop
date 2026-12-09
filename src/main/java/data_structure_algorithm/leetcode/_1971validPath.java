package data_structure_algorithm.leetcode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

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



    public static class Solution2 {

        /**
         DFS：建邻接表，从source出发遍历，visited防止重复访问
         时间复杂度：O(N + E)
         空间复杂度：O(N + E)
         */
        public boolean validPath(int n, int[][] edges, int source, int destination) {
            graph = new List[n];
            for (int i = 0; i < n; i++) graph[i] = new ArrayList<>();
            for (int[] edge : edges) {
                graph[edge[0]].add(edge[1]);
                graph[edge[1]].add(edge[0]);
            }
            visited = new boolean[n];
            return dfs(source, destination);
        }

        private List<Integer>[] graph;
        private boolean[] visited;

        // 从node出发能否到达destination
        private boolean dfs(int node, int destination) {
            if (node == destination) return true;
            visited[node] = true;
            for (int next : graph[node]) {
                if (!visited[next] && dfs(next, destination)) return true;
            }
            return false;
        }

    }



    public static class Solution3 {

        /**
         BFS：建邻接表，从source出发逐层扩展，入队时标记visited
         时间复杂度：O(N + E)
         空间复杂度：O(N + E)
         */
        public boolean validPath(int n, int[][] edges, int source, int destination) {
            List<Integer>[] graph = new List[n];
            for (int i = 0; i < n; i++) graph[i] = new ArrayList<>();
            for (int[] edge : edges) {
                graph[edge[0]].add(edge[1]);
                graph[edge[1]].add(edge[0]);
            }

            boolean[] visited = new boolean[n];
            Deque<Integer> queue = new ArrayDeque<>();
            queue.offer(source);
            visited[source] = true;
            while (!queue.isEmpty()) {
                int node = queue.poll();
                if (node == destination) return true;
                for (int next : graph[node]) {
                    if (visited[next]) continue;
                    visited[next] = true;
                    queue.offer(next);
                }
            }
            return false;
        }

    }

}
