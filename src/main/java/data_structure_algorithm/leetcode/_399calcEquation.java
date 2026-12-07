package data_structure_algorithm.leetcode;

import java.util.*;

public class _399calcEquation {

    /**
     * 通用思路
     * 建模：变量是节点，A/B=v 是边 A->B（权重v），同时有反向边 B->A（权重1/v）
     * 查询 C/D：C到D路径上的权重之积（a/c = a/b * b/c），不连通或变量没出现过 -> 返回-1
     * 决策点
     *     回答查询的方式：每次现场搜路径（DFS/BFS），或预处理后直接算（带权并查集）
     *     带权并查集每个节点存的权重：weights[x] = x / parents[x]（路径压缩后是 x / 根）
     * 选择：查询少用DFS/BFS（代码短），查询多用带权并查集（预处理一次，单次查询接近O(1)）
     * 复杂度（E等式数，Q查询数，N变量数）
     *     DFS/BFS：时间O(E + Q*(N+E))，空间O(N+E)
     *     带权并查集：时间O((E+Q)*logN)（只有路径压缩），空间O(N)
     */

    public static class Solution1 {

        /**
         DFS：变量为节点建带权图，查询时搜索路径，把路径上的权重乘起来
         */
        public double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
            // 建图：a/b=v 对应边 a->b 权重v，b->a 权重1/v
            Map<String, Map<String, Double>> graph = new HashMap<>();
            for (int i = 0; i < values.length; i++) {
                String a = equations.get(i).get(0), b = equations.get(i).get(1);
                graph.computeIfAbsent(a, k -> new HashMap<>()).put(b, values[i]);
                graph.computeIfAbsent(b, k -> new HashMap<>()).put(a, 1.0 / values[i]);
            }

            double[] res = new double[queries.size()];
            for (int i = 0; i < res.length; i++) {
                String src = queries.get(i).get(0), dst = queries.get(i).get(1);
                // 变量没出现过，无解
                if (!graph.containsKey(src) || !graph.containsKey(dst)) {
                    res[i] = -1.0;
                } else {
                    res[i] = dfs(src, dst, graph, new HashSet<>());
                }
            }
            return res;
        }

        // 返回 cur/dst，到不了返回-1
        private double dfs(String cur, String dst, Map<String, Map<String, Double>> graph, Set<String> visited) {
            if (cur.equals(dst)) return 1.0;
            visited.add(cur);
            for (Map.Entry<String, Double> e : graph.get(cur).entrySet()) {
                if (visited.contains(e.getKey())) continue;
                double sub = dfs(e.getKey(), dst, graph, visited);
                // cur/dst = cur/next * next/dst
                if (sub != -1.0) return e.getValue() * sub;
            }
            return -1.0;
        }

    }


    public static class Solution2 {

        /**
         BFS：建图同Solution1，ratio记录 src/当前节点，同时充当visited
         */
        public double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
            // 建图：a/b=v 对应边 a->b 权重v，b->a 权重1/v
            Map<String, Map<String, Double>> graph = new HashMap<>();
            for (int i = 0; i < values.length; i++) {
                String a = equations.get(i).get(0), b = equations.get(i).get(1);
                graph.computeIfAbsent(a, k -> new HashMap<>()).put(b, values[i]);
                graph.computeIfAbsent(b, k -> new HashMap<>()).put(a, 1.0 / values[i]);
            }

            double[] res = new double[queries.size()];
            for (int i = 0; i < res.length; i++) {
                res[i] = bfs(queries.get(i).get(0), queries.get(i).get(1), graph);
            }
            return res;
        }

        // 返回 src/dst，到不了返回-1
        private double bfs(String src, String dst, Map<String, Map<String, Double>> graph) {
            // 变量没出现过，无解
            if (!graph.containsKey(src) || !graph.containsKey(dst)) return -1.0;
            Map<String, Double> ratio = new HashMap<>();
            Deque<String> queue = new ArrayDeque<>();
            queue.offer(src);
            ratio.put(src, 1.0);
            while (!queue.isEmpty()) {
                String cur = queue.poll();
                if (cur.equals(dst)) return ratio.get(cur);
                for (Map.Entry<String, Double> e : graph.get(cur).entrySet()) {
                    if (ratio.containsKey(e.getKey())) continue;
                    // src/next = src/cur * cur/next
                    ratio.put(e.getKey(), ratio.get(cur) * e.getValue());
                    queue.offer(e.getKey());
                }
            }
            return -1.0;
        }

    }


    public static class Solution3 {

        /**
         带权并查集：weights[x] = x / parents[x]，路径压缩后 weights[x] = x / 根
         */
        public double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
            // 构建映射
            int count = 0;
            Map<String, Integer> varToIndex = new HashMap<>();
            for (List<String> equation : equations) {
                for (String var : equation) {
                    if (!varToIndex.containsKey(var)) {
                        varToIndex.put(var, count++);
                    }
                }
            }

            // 用并查集合并
            UnionFind uf = new UnionFind(count);
            for (int i = 0; i < values.length; i++) {
                int p = varToIndex.get(equations.get(i).get(0));
                int q = varToIndex.get(equations.get(i).get(1));
                uf.union(p, q, values[i]);
            }

            // 查询
            double[] res = new double[queries.size()];
            for (int i = 0; i < res.length; i++) {
                Integer p = varToIndex.get(queries.get(i).get(0));
                Integer q = varToIndex.get(queries.get(i).get(1));
                // 变量没出现过，无解
                res[i] = (p == null || q == null) ? -1.0 : uf.query(p, q);
            }
            return res;
        }

        class UnionFind {
            private int[] parents;
            private double[] weights;

            public UnionFind(int n) {
                parents = new int[n];
                weights = new double[n];
                for (int i = 0; i < n; i++) {
                    parents[i] = i;
                    weights[i] = 1.0;
                }
            }

            // 返回某节点x的根节点，同时把weights[x]更新为 x/根
            public int find(int x) {
                if (parents[x] != x) {
                    // 先存下原父节点（递归后parents[x]已经改成根）
                    int origin = parents[x];
                    parents[x] = find(origin);
                    // x/根 = x/origin * origin/根
                    weights[x] *= weights[origin];
                }
                return parents[x];
            }

            // p/q = value
            public void union(int p, int q, double value) {
                int rootP = find(p), rootQ = find(q);
                if (rootP == rootQ) return;
                parents[rootP] = rootQ;
                // rootP/rootQ = (p/q) * (q/rootQ) / (p/rootP)
                weights[rootP] = value * weights[q] / weights[p];
            }

            // 返回 p/q，不连通返回-1
            public double query(int p, int q) {
                if (find(p) != find(q)) return -1.0;
                return weights[p] / weights[q];
            }
        }

    }

}
