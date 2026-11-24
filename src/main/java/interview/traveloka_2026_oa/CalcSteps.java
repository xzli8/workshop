package interview.traveloka_2026_oa;

public class CalcSteps {

    /**
     * 题目二：01 字符串逐轮交换「01→10」求轮数
     * 一、题干
     * 仅由 0、1 组成的二进制字符串；规则：
     * 每一轮同时把所有不重叠的 "01" 替换为 "10"；
     * 一轮替换完成算 1 步；
     * 直到字符串无 "01" 为止；
     * 求总共需要多少轮。
     * 二、示例
     * 输入：001011
     * 手动流程：
     *  原始：001011
     *  step1：010101
     *  step2：101010
     *  step3：110100
     *  step4：111000
     *  无 01，停止 → 答案：4
     */

    /**
     * 解法 0：一次遍历 O(n)（最优，LeetCode 2380，代码：data_structure_algorithm/leetcode/_2380secondsToRemoveOccurrences.java）
     * 思路
     * "01"→"10" 等价于 1 每轮向左冒泡一格，越过一个 0
     * 对每个 1，设它左边有 zeros 个 0：
     *  至少需要 zeros 轮才能越过这些 0（每轮最多越过一个 0）
     *  若被前一个 1 挡住，最早只能在 ans + 1 轮完成（ans 为前一个 1 的完成轮数）
     *   （1 只能和左边紧挨着的 0 交换，左边是 1 即 "11" 时没有 "01" 可换，这一轮动不了）
     *   （右边的 1 要进入的格子，是左边的 1 上一轮才空出来的，所以至少晚 1 轮）
     *  所以：ans = max(ans + 1, zeros)
     *   （ans + 1 是被挡住时的下限，zeros 是没人挡时的下限，两个下限都要满足，取较大的）
     * 左边没有 0 的 1 不用动，不更新 ans
     * 例（0011）
     *  第 0 轮：0011
     *  第 1 轮：0101（第一个 1 左移；第二个 1 左边是 1，被挡住）
     *  第 2 轮：1010（第一个 1 到最左，完成，ans=2；第二个 1 左边变成 0，才开始动）
     *  第 3 轮：1100（第二个 1 完成，ans = max(2+1, 2) = 3）
     * 配合示例讲解（001011）
     *  0 → zeros=1；0 → zeros=2
     *  1 → ans = max(0+1, 2) = 2
     *  0 → zeros=3
     *  1 → ans = max(2+1, 3) = 3
     *  1 → ans = max(3+1, 3) = 4
     * 特点
     * 时间 O(n)，空间 O(1)
     */

    public static class Solution0 {

        public static int calcSteps(String s) {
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

        public static void main(String[] args) {
            System.out.println(calcSteps("001011")); // 4
            System.out.println(calcSteps("000"));    // 0
            System.out.println(calcSteps("01"));     // 1
            System.out.println(calcSteps("001"));    // 2
            System.out.println(calcSteps("0101"));   // 2
            System.out.println(calcSteps("000111")); // 5
        }

    }

    /**
     * 三、解法 1：模拟逐轮替换（直观，超长字符串超时）
     * 思路
     * 循环：每轮先标记所有「01」下标（防止边改边乱）；
     * 一轮结束统一交换所有标记位置；
     * 有交换则步数 + 1，无交换则退出。
     * 配合示例讲解（001011）
     * 第 1 轮：找出所有 01，一次性全换 → 变成 010101，步数 = 1
     * 第 2 轮：再找所有 01，全换 → 101010，步数 = 2
     * 第 3 轮：同上 → 110100，步数 = 3
     * 第 4 轮：同上 → 111000，步数 = 4
     * 无 01，结束。
     * 特点
     * 优点：完全贴合手动推演，好理解；
     * 缺点：字符串很长时，循环轮次多，时间复杂高，容易超时。
     * 复杂度
     * 时间：O(n²)（每轮扫描 + 交换 O(n)；轮数最多 n - 1，如 "0...01...1" 这类需要逐个排队的输入）
     * 空间：O(n)（curr 数组 + 每轮的 toSwap 标记数组）
     */

    public static class Solution1 {

        public static int calcSteps(String s) {
            char[] curr = s.toCharArray();
            int steps = 0;

            while (true) {
                boolean hasZeroOne = false;
                // 用来记录这一轮要交换的位置，不能边遍历边改，会错乱
                boolean[] toSwap = new boolean[curr.length];

                // 第一步：先扫描一遍，标记所有 "01" 的位置（0的下标）
                for (int i = 0; i < curr.length - 1; i++) {
                    if (curr[i] == '0' && curr[i + 1] == '1') {
                        toSwap[i] = true;
                        hasZeroOne = true;
                    }
                }

                // 没有 01 了，结束
                if (!hasZeroOne) break;

                // 第二步：统一交换所有标记的位置
                for (int i = 0; i < curr.length - 1; i++) {
                    if (toSwap[i]) {
                        char temp = curr[i];
                        curr[i] = curr[i + 1];
                        curr[i + 1] = temp;
                    }
                }

                steps++; // 一轮完成，步数+1
            }
            return steps;
        }

        public static void main(String[] args) {
            System.out.println(calcSteps("001011"));
            System.out.println(calcSteps("000"));
            System.out.println(calcSteps("01"));
            System.out.println(calcSteps("001"));
        }

    }

}
