package data_structure_algorithm.leetcode;

import java.util.*;

public class _1202smallestStringWithSwaps {

    public static class Solution1 {

        /**
         并查集：下标为节点，pairs为边，同一连通分量内的下标可以任意重排字符（交换次数不限）
         每个分量的字符放进一个小顶堆，按下标从小到大，每个位置取所在分量剩余的最小字符
         时间复杂度：O(NlogN + M*logN)（N字符串长度，M为pairs数量）
         空间复杂度：O(N)
         */
        public String smallestStringWithSwaps(String s, List<List<Integer>> pairs) {
            // 用并查集合并
            int n = s.length();
            UnionFind uf = new UnionFind(n);
            for (List<Integer> pair : pairs) {
                uf.union(pair.get(0), pair.get(1));
            }

            // 每个位置的字符放进所在分量的小顶堆
            Map<Integer, PriorityQueue<Character>> root2Chars = new HashMap<>();
            for (int i = 0; i < n; i++) {
                root2Chars.computeIfAbsent(uf.find(i), k -> new PriorityQueue<>()).offer(s.charAt(i));
            }

            // 按下标顺序，每个位置取所在分量剩余的最小字符
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                sb.append(root2Chars.get(uf.find(i)).poll());
            }
            return sb.toString();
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
