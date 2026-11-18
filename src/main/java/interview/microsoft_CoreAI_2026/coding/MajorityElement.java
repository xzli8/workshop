package interview.microsoft_CoreAI_2026.coding;

import org.junit.Assert;
import org.junit.Test;

/**
 * Loop 第二轮（题 2）：找出现次数超过一半的数
 *
 * 原题：LeetCode 169.多数元素（追问 229.多数元素II：出现次数超过 n/3 的数，最多两个候选人）
 *
 * 思路：Boyer-Moore 投票
 * - candidate 是当前候选人，count 是它的净票数
 * - count == 0：换当前数做候选人，count = 1（它自己投 1 票）
 * - 相同 count++，不同 count--（一票抵一票）
 * - 多数元素的票数比其他所有数加起来还多，抵消完一定剩它
 * - 时间 O(N)，空间 O(1)
 *
 * 面试代码的问题
 * - 写法：不同时 count--，减到 0 就换候选人，但没有把 count 设成 1
 * - 新候选人自己那一票没算，后面遇到不同的数 count 会变成负数，且永远不会再换候选人
 * - 反例：[1, 2, 3, 3, 3]，多数元素是 3，面试代码返回 2
 * - 改法：先判断 count == 0 再换候选人，换的时候 count = 1
 *
 * 追问
 * - 不保证存在多数元素：再遍历一次，验证候选人出现次数 > n/2
 * - 超过 n/3：两个候选人（229）
 */
public class MajorityElement {

    public int majorityElement(int[] nums) {
        int candidate = 0, count = 0;
        for (int num : nums) {
            if (count == 0) {
                candidate = num;
                count = 1;
            } else if (num == candidate) {
                count++;
            } else {
                count--;
            }
        }
        return candidate;
    }

    public static class TestMajorityElement {

        private final MajorityElement s = new MajorityElement();

        @Test
        public void cases() {
            Assert.assertEquals(1, s.majorityElement(new int[]{1}));
            Assert.assertEquals(1, s.majorityElement(new int[]{1, 1, 1, 2, 2}));
            Assert.assertEquals(2, s.majorityElement(new int[]{1, 1, 1, 2, 2, 2, 2}));
            // 面试代码返回 2
            Assert.assertEquals(3, s.majorityElement(new int[]{1, 2, 3, 3, 3}));
        }
    }
}
