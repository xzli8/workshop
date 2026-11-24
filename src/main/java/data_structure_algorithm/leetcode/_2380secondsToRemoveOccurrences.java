package data_structure_algorithm.leetcode;

public class _2380secondsToRemoveOccurrences {

    public static class Solution1 {

        /**
         模拟：每轮先标记所有 "01" 的位置，再统一交换，直到没有 "01"
         时间复杂度：O(N^2)，每轮 O(N)，轮数最多 N - 1
         空间复杂度：O(N)
         */
        public int secondsToRemoveOccurrences(String s) {
            char[] curr = s.toCharArray();
            int steps = 0;
            while (true) {
                boolean[] toSwap = new boolean[curr.length];
                boolean has = false;
                for (int i = 0; i < curr.length - 1; i++) {
                    if (curr[i] == '0' && curr[i + 1] == '1') {
                        toSwap[i] = true;
                        has = true;
                    }
                }
                if (!has) break;
                for (int i = 0; i < curr.length - 1; i++) {
                    if (toSwap[i]) {
                        char temp = curr[i];
                        curr[i] = curr[i + 1];
                        curr[i + 1] = temp;
                    }
                }
                steps++;
            }
            return steps;
        }

    }

    public static class Solution2 {

        /**
         一次遍历：1 每轮向左越过一个 0，对每个 1 设其左边有 zeros 个 0
         至少需要 zeros 轮；若被前一个 1 挡住，最早在 ans + 1 轮完成（右边的 1 要进入的格子，是左边的 1 上一轮才空出来的）
         所以 ans = max(ans + 1, zeros)，左边没有 0 的 1 不更新
         时间复杂度：O(N)
         空间复杂度：O(1)
         */
        public int secondsToRemoveOccurrences(String s) {
            int zeros = 0, ans = 0;
            for (char c : s.toCharArray()) {
                if (c == '0') {
                    zeros++;
                } else if (zeros > 0) {
                    ans = Math.max(ans + 1, zeros);
                }
            }
            return ans;
        }

    }

    public static void main(String[] args) {
        String[] cases = {"0110101", "11100", "001011", "000", "01", "001", "0101", "000111"};
        int[] expected = {4, 0, 4, 0, 1, 2, 2, 5};
        for (int i = 0; i < cases.length; i++) {
            int a = new Solution1().secondsToRemoveOccurrences(cases[i]);
            int b = new Solution2().secondsToRemoveOccurrences(cases[i]);
            System.out.println(cases[i] + " -> " + a + ", " + b + ", expected " + expected[i]
                    + ((a == expected[i] && b == expected[i]) ? " OK" : " FAIL"));
        }
    }

}
