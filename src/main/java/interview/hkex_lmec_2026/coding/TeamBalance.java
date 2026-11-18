package interview.hkex_lmec_2026.coding;

import org.junit.Assert;
import org.junit.Test;

import java.util.Random;

/**
 * 题库：两队比赛，要求 level 平衡的最小值
 *
 * 题目（推测，猎头原话只有"两队比赛，要求 level 平衡的最小值"）
 * - 输入：int[] levels，每个人的 level（非负整数）
 * - 每个人必须分到 A、B 两队之一，两队人数不限（一队可以为空）
 * - 输出：|A 队 level 总和 - B 队 level 总和| 的最小值（非负整数；没有人时返回 0）
 * - 示例：levels = [10, 1, 2, 3, 4] → 0（A = {10}，B = {1, 2, 3, 4}）
 *
 * 对应的 LeetCode 题
 * - 1049.最后一块石头的重量II：求两组和之差的最小值，不限人数（同一题）
 * - 416.分割等和子集：本题的判定版，问最小差能不能是 0，返回 boolean
 *     - 416 的"相等"指两组的和相等，不是人数相等，也不限人数
 *     - 416 先判断 sum 的奇偶：sum 是奇数一定分不成和相等的两组，直接返回 false（剪枝）
 *     - sum 是偶数时仍要 DP 判断能否凑出 sum/2
 *
 * 先确认的点
 * - 有没有人数限制（这里按不限）
 * - level 范围：总和很大时（如 1e9）不能按和做 DP
 *
 * 思路：0/1 背包
 * - A 队总和为 s，B 队为 sum - s，差 = |sum - 2s|，s 越接近 sum/2 越好
 * - 只需看 s ≤ sum/2 的情况（另一队就是 ≥ sum/2 的那一半），此时差 = sum - 2s
 * - dp[s] 表示能否选出总和为 s 的人；从 sum/2 往下找第一个可达的 s
 * - 一维数组要倒序遍历容量，否则同一个人会被选多次
 * - 时间复杂度：O(n · sum)
 * - 空间复杂度：O(sum)
 */
public class TeamBalance {

    public int minDiff(int[] levels) {
        int sum = 0;
        for (int x : levels) sum += x;
        int half = sum / 2;
        boolean[] dp = new boolean[half + 1];
        dp[0] = true;
        for (int x : levels) {
            for (int s = half; s >= x; s--) {
                if (dp[s - x]) dp[s] = true;
            }
        }
        for (int s = half; s >= 0; s--) {
            if (dp[s]) return sum - 2 * s;
        }
        return sum;
    }

    public static class TestTeamBalance {

        private final TeamBalance s = new TeamBalance();

        @Test
        public void cases() {
            Assert.assertEquals(1, s.minDiff(new int[]{2, 7, 4, 1, 8, 1}));  // 1049 样例
            Assert.assertEquals(0, s.minDiff(new int[]{1, 5, 11, 5}));       // 416 样例
            Assert.assertEquals(5, s.minDiff(new int[]{5}));
            Assert.assertEquals(0, s.minDiff(new int[]{}));
            // {10} vs {1,2,3,4}
            Assert.assertEquals(0, s.minDiff(new int[]{10, 1, 2, 3, 4}));
            // {10,1,1,1}=13 vs {10,10}=20
            Assert.assertEquals(7, s.minDiff(new int[]{1, 1, 10, 10, 10, 1}));
        }

        @Test
        public void matchBruteForce() {
            Random rnd = new Random(42);
            for (int t = 0; t < 300; t++) {
                int n = rnd.nextInt(9);
                int[] a = new int[n];
                int sum = 0;
                for (int i = 0; i < n; i++) {
                    a[i] = rnd.nextInt(20);
                    sum += a[i];
                }
                // 枚举所有分法
                int best = Integer.MAX_VALUE;
                for (int mask = 0; mask < (1 << n); mask++) {
                    int s1 = 0;
                    for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s1 += a[i];
                    best = Math.min(best, Math.abs(sum - 2 * s1));
                }
                Assert.assertEquals(best, s.minDiff(a));
            }
        }
    }
}
