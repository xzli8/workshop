package data_structure_algorithm.leetcode;

public class _526countArrangement {

    public static class Solution1 {

        /**
         回溯 + 剪枝：按位置 1~n 逐个填数字，填的时候当场校验 num % pos == 0 || pos % num == 0，不满足直接放弃这条分支
         时间复杂度：最坏 O(N!)，剪枝后实际远小于 N!（N ≤ 15）
         空间复杂度：O(N)
         */
        public int countArrangement(int n) {
            backtrack(n, 1, new boolean[n + 1]);
            return count;
        }

        private int count = 0;

        private void backtrack(int n, int pos, boolean[] used) {
            if (pos > n) {
                count++;
                return;
            }
            for (int num = 1; num <= n; num++) {
                if (!used[num] && (num % pos == 0 || pos % num == 0)) {
                    used[num] = true;
                    backtrack(n, pos + 1, used);
                    used[num] = false;
                }
            }
        }

        public static void main(String[] args) {
            System.out.println(new Solution1().countArrangement(1)); // 1
            System.out.println(new Solution1().countArrangement(2)); // 2
            System.out.println(new Solution1().countArrangement(3)); // 3
        }

    }

}
