package data_structure_algorithm.leetcode;

public class _1061smallestEquivalentString {

    public static class Solution1 {

        /**
         并查集：26个字母为节点，s1[i]和s2[i]合并，baseStr的每个字符替换成所在分量里最小的字母
         合并时总是把较大的根挂到较小的根下面 -> find返回的根就是分量里最小的字母
         时间复杂度：O((N + M) * log26)（N为s1长度，M为baseStr长度）
         空间复杂度：O(26)
         */
        public String smallestEquivalentString(String s1, String s2, String baseStr) {
            // 用并查集合并
            UnionFind uf = new UnionFind(26);
            for (int i = 0; i < s1.length(); i++) {
                uf.union(s1.charAt(i) - 'a', s2.charAt(i) - 'a');
            }

            // 每个字符替换成所在分量的根（最小的字母）
            StringBuilder sb = new StringBuilder();
            for (char c : baseStr.toCharArray()) {
                sb.append((char) (uf.find(c - 'a') + 'a'));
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
                // 较大的根挂到较小的根下面，保证根是分量里最小的
                if (rootP < rootQ) {
                    parents[rootQ] = rootP;
                } else {
                    parents[rootP] = rootQ;
                }
                count--;
            }

            public int count() {
                return count;
            }
        }

    }

}
