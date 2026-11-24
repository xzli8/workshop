package interview.hkex_lmec_2026.coding;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 港交所 OA：查询时刻缓存中的元素数量
 *
 * 题目
 * - data：[[timestamp, ttl], ...]，元素在 timestamp 加入缓存，存活 ttl
 * - queries：[q1, q2, ...]，返回每个查询时刻缓存中的元素数量（与 queries 一一对应）
 * - 时间戳范围 [0, 10^5]，两个数组 size 范围 [0, 10^5]
 *
 * Solution1：差分数组
 * - 同 amazon_JST_2024.coding.MaxOnlineCount：用同一个 Difference 类，update(t, t + ttl, 1)，result() 后 counts[q] 就是答案
 * - t + ttl 超出数组范围时，update 里 end + 1 < diff.length 的判断已经处理了
 * - 时间复杂度：O(n + m + T)，T = 时间范围
 * - 空间复杂度：O(T)
 *
 * Solution2：排序 + 二分(数据范围过大时可以用这个方案)
 * - 只看事件点：count(q) = 加入时间 <= q 的个数 - 过期时间 <= q 的个数
 * - starts、ends(= timestamp + ttl + 1) 各自排序，每个查询用 upperBound 二分数个数
 * - 时间复杂度：O((n + m) log n)
 * - 空间复杂度：O(n)
 *
 * Solution3：离线扫描线
 * - 公式同 Solution2，但查询也排序（记原下标），用两个指针分别推进 starts、ends
 * - 指针只往前走，每个查询不用再二分
 * - 时间复杂度：O(n log n + m log m)（排序为主，扫描 O(n + m)）
 * - 空间复杂度：O(n + m)
 */
public class TTLCacheSize {

    // Solution1：差分数组
    //      时间复杂度：O(n + m + T)，T = 时间范围
    //      空间复杂度：O(T)
    public static class Solution1 {

        static final int MAX_TIME = 100_000;

        public int[] countAlive(List<List<Integer>> data, List<Integer> queries) {
            // define difference array（时间点 0..MAX_TIME）
            int[] counts = new int[MAX_TIME + 1];
            Difference diff = new Difference(counts);

            // update while traversing（闭区间 [t, t + ttl]）
            for (List<Integer> d : data) {
                diff.update(d.get(0), d.get(0) + d.get(1), 1);
            }
            counts = diff.result();

            // query
            int[] res = new int[queries.size()];
            for (int i = 0; i < queries.size(); i++) {
                res[i] = counts[queries.get(i)];
            }
            return res;
        }

        public static class Difference {

            private int[] diff;

            Difference(int[] nums) {
                int n = nums.length;
                diff = new int[n];
                diff[0] = nums[0];
                for (int i = 1; i < n; i++) {
                    diff[i] = nums[i] - nums[i-1];
                }
            }

            public void update(int start, int end, int num) {
                diff[start] += num;
                if (end + 1 < diff.length) {
                    diff[end + 1] -= num;
                }
            }

            public int[] result() {
                int[] res = new int[diff.length];
                res[0] = diff[0];
                for (int i = 1; i < diff.length; i++) {
                    res[i] = res[i-1] + diff[i];
                }
                return res;
            }
        }

    }

    // Solution2：排序 + 二分
    //      时间复杂度：O((n + m) log n)
    //      空间复杂度：O(n)
    public static class Solution2 {

        public int[] countAlive(List<List<Integer>> data, List<Integer> queries) {
            int n = data.size();
            long[] starts = new long[n];
            long[] ends = new long[n];
            for (int i = 0; i < n; i++) {
                long t = data.get(i).get(0);
                starts[i] = t;
                ends[i] = t + data.get(i).get(1) + 1;
            }
            Arrays.sort(starts);
            Arrays.sort(ends);

            int[] res = new int[queries.size()];
            for (int i = 0; i < queries.size(); i++) {
                long q = queries.get(i);
                res[i] = upperBound(starts, q) - upperBound(ends, q);
            }
            return res;
        }

        /** 返回 arr 中 <= target 的元素个数（第一个 > target 的下标） */
        private int upperBound(long[] arr, long target) {
            int lo = 0, hi = arr.length;
            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                if (arr[mid] <= target) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            return lo;
        }
    }

    // Solution3：离线扫描线
    public static class Solution3 {

        public int[] countAlive(List<List<Integer>> data, List<Integer> queries) {
            int n = data.size(), m = queries.size();
            long[] starts = new long[n];
            long[] ends = new long[n];
            for (int i = 0; i < n; i++) {
                long t = data.get(i).get(0);
                starts[i] = t;
                ends[i] = t + data.get(i).get(1) + 1;
            }
            Arrays.sort(starts);
            Arrays.sort(ends);

            // 查询按时间排序，记住原下标，结果写回原位置
            Integer[] order = new Integer[m];
            for (int i = 0; i < m; i++) order[i] = i;
            Arrays.sort(order, (a, b) -> Integer.compare(queries.get(a), queries.get(b)));

            int[] res = new int[m];
            int si = 0, ei = 0;
            for (int idx : order) {
                long q = queries.get(idx);
                // 推进到所有 <= q 的加入点、过期点
                while (si < n && starts[si] <= q) si++;
                while (ei < n && ends[ei] <= q) ei++;
                res[idx] = si - ei;
            }
            return res;
        }
    }

    public static class TestTTLCacheSize {

        private final Solution1 s1 = new Solution1();
        private final Solution2 s2 = new Solution2();
        private final Solution3 s3 = new Solution3();

        private void assertAll(int[] expected, List<List<Integer>> data, List<Integer> queries) {
            Assert.assertArrayEquals(expected, s1.countAlive(data, queries));
            Assert.assertArrayEquals(expected, s2.countAlive(data, queries));
            Assert.assertArrayEquals(expected, s3.countAlive(data, queries));
        }

        @Test
        public void basic() {
            // a: [1, 6], b: [3, 5], c: [10, 11]；查询乱序
            List<List<Integer>> data = Arrays.asList(
                    Arrays.asList(1, 5), Arrays.asList(3, 2), Arrays.asList(10, 1));
            assertAll(new int[]{2, 0, 2, 1, 2, 1, 1, 1},
                    data, Arrays.asList(5, 0, 3, 11, 4, 1, 10, 6));
        }

        @Test
        public void duplicateTimestampsAndQueries() {
            List<List<Integer>> data = Arrays.asList(
                    Arrays.asList(100, 1000), Arrays.asList(100, 10), Arrays.asList(100, 10));
            assertAll(new int[]{3, 3, 3, 1}, data, Arrays.asList(105, 110, 105, 1100));
        }

        @Test
        public void zeroTtlAndEmpty() {
            // ttl = 0：区间 [5, 5]，只在时刻 5 在缓存中
            assertAll(new int[]{0, 1, 0}, Collections.singletonList(Arrays.asList(5, 0)), Arrays.asList(4, 5, 6));
            assertAll(new int[]{}, Collections.emptyList(), Collections.emptyList());
        }

        @Test
        public void endBeyondMaxTime() {
            int max = Solution1.MAX_TIME;
            List<List<Integer>> data = Collections.singletonList(Arrays.asList(max - 1, max));
            assertAll(new int[]{0, 1, 1}, data, Arrays.asList(max - 2, max - 1, max));
        }

        @Test
        public void largeTimestampsOverflow() {
            // 时间戳 10^9 超出 Solution1 的范围，只测 Solution2、Solution3
            List<List<Integer>> data = Arrays.asList(
                    Arrays.asList(1_000_000_000, Integer.MAX_VALUE), Arrays.asList(353312, 456));
            List<Integer> queries = Arrays.asList(1_000_000_000, 353312, 353768, 999_999_999);
            int[] expected = {1, 1, 1, 0};
            Assert.assertArrayEquals(expected, s2.countAlive(data, queries));
            Assert.assertArrayEquals(expected, s3.countAlive(data, queries));
        }

        @Test
        public void randomCrossCheck() {
            Random rnd = new Random(42);
            int max = Solution1.MAX_TIME;
            for (int round = 0; round < 50; round++) {
                List<List<Integer>> data = new ArrayList<>();
                for (int i = 0; i < 1000; i++) {
                    data.add(Arrays.asList(rnd.nextInt(max + 1), rnd.nextInt(max)));
                }
                List<Integer> queries = new ArrayList<>();
                for (int i = 0; i < 1000; i++) {
                    queries.add(rnd.nextInt(max + 1));
                }
                assertAll(s1.countAlive(data, queries), data, queries);
            }
        }
    }
}
