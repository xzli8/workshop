package data_structure_algorithm.leetcode;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

public class _1361validateBinaryTreeNodes {

    public static class Solution1 {

        /**
         并查集（模板写法）：入度检查放在主函数，并查集只负责连通性和判环
         */
        public boolean validateBinaryTreeNodes(int n, int[] leftChild, int[] rightChild) {
            // 计算入度
            int[] ind = new int[n];
            for (int i = 0; i < n; i++) {
                if (leftChild[i] != -1) ++ind[leftChild[i]];
                if (rightChild[i] != -1) ++ind[rightChild[i]];
            }
            // 存在入度为2的节点（有两个父节点），不合法
            for (int d : ind) {
                if (d > 1) return false;
            }

            // 用并查集维护连通性，检查是否有环
            UnionFind uf = new UnionFind(n);
            for (int i = 0; i < n; i++) {
                for (int child : new int[] {leftChild[i], rightChild[i]}) {
                    if (child == -1) continue;
                    // 加边前两端已连通，说明有环
                    if (uf.connected(i, child)) return false;
                    uf.union(i, child);
                }
            }
            // 最后判断是否只有一个连通分量
            return uf.count() == 1;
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



    public static class Solution2 {

        /**
         BFS/DFS：入度找根，从根遍历，能访问到全部n个节点才合法
         时间复杂度：O(N)
         空间复杂度：O(N)
         */
        public boolean validateBinaryTreeNodes(int n, int[] leftChild, int[] rightChild) {
            this.leftChild = leftChild;
            this.rightChild = rightChild;

            // 计算入度，入度超过1（有两个父节点）不合法
            int[] ind = new int[n];
            for (int i = 0; i < n; i++) {
                if (leftChild[i] != -1 && ++ind[leftChild[i]] > 1) return false;
                if (rightChild[i] != -1 && ++ind[rightChild[i]] > 1) return false;
            }

            // 找根节点：入度为0的节点必须恰好一个
            int root = -1;
            for (int i = 0; i < n; i++) {
                if (ind[i] == 0) {
                    if (root != -1) return false;
                    root = i;
                }
            }
            if (root == -1) return false;

            // BFS:从根出发，能到达的节点数必须等于n
            int visited = 0;
            Deque<Integer> queue = new ArrayDeque<>();
            queue.offer(root);
            while (!queue.isEmpty()) {
                int node = queue.poll();
                visited++;
                if (leftChild[node] != -1) queue.offer(leftChild[node]);
                if (rightChild[node] != -1) queue.offer(rightChild[node]);
            }
            return visited == n;

            // DFS:从根出发，能到达的节点数必须等于n
//            return dfs(root) == n;
        }

        private int[] leftChild, rightChild;

        // 返回以node为根的子树的节点数
        private int dfs(int node) {
            if (node == -1) return 0;
            return 1 + dfs(leftChild[node]) + dfs(rightChild[node]);
        }

    }



    public static class Solution1_1 {

        /**
         并查集：树就是无环的连通图，判断连通图用并查集，同时需要判断是否有环，父子节点的关系等
         时间复杂度：O(N)
         空间复杂度：O(N)
         */
        public boolean validateBinaryTreeNodes(int n, int[] leftChild, int[] rightChild) {
            UnionFind uf = new UnionFind(n);
            for (int i = 0; i < n; i++) {
                // 左右子节点是同一个，不合法(多余)
//                if (leftChild[i] != -1 && leftChild[i] == rightChild[i]) return false;
                // 合并左右子节点
                if (!uf.union(i, leftChild[i]) || !uf.union(i, rightChild[i])) return false;
            }
            return uf.unionCount() == 1;
        }

        // 并查集
        class UnionFind {
            private int n;
            private int[] parents, roots;

            public UnionFind(int n) {
                this.n = n;
                this.roots = new int[n];
                this.parents = new int[n];
                for (int i = 0; i < n; i++) roots[i] = i;
                Arrays.fill(parents, -1);
            }

            // 合并父子节点
            public boolean union(int parent, int child) {
                // 子节点为空，无需检查，直接返回true
                if (child == -1) return true;
                // 子节点已经有父节点了，返回false
                if (parents[child] != -1) return false;
                // 查找父子节点的根节点
                int rootParent = find(parent), rootChild = find(child);
                // 如果根节点相同，说明产生了环，返回false
                if (rootParent == rootChild) return false;
                // 合并父子节点
                roots[rootChild] = roots[rootParent];
                // 设置子节点的父节点
                parents[child] = parent;
                // 连通数量减一
                n--;
                return true;
            }

            private int find(int x) {
                if (roots[x] != x) roots[x] = find(roots[x]);
                return roots[x];
            }

            public int unionCount() {
                return n;
            }
        }

    }

}
