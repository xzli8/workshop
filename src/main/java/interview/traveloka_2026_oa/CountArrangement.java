package interview.traveloka_2026_oa;

public class CountArrangement {

    /**
     * 题目一：美丽排列（1~n 排列整除问题）
     * 一、题干
     * 给定正整数 n，生成 [1,n] 所有全排列；若排列中 ** 每个位置 i（从 1 开始）** 满足以下任一条件，称为「美丽排列」：
     * nums[i] % i == 0
     * i % nums[i] == 0
     * 求满足条件的美丽排列总个数。
     * 二、示例
     * n=1：只有 [1] → 答案 1
     * n=2：[1,2]、[2,1] → 答案 2
     * n=3：[1,2,3]、[2,1,3]、[3,2,1] → 答案 3
     * 三、对应 LeetCode 526. 优美的排列（Beautiful Arrangement），代码：data_structure_algorithm/leetcode/_526countArrangement.java
     * 四、解法：回溯 + 剪枝
     * 思路
     * 按位置 1~n 逐个填数字，不等排列生成完再校验；
     * 用 used[] 标记数字是否已使用；
     * 当前位置放数字时当场校验整除条件，不满足直接放弃这条分支（剪枝）；
     * 填满所有位置，计数 + 1。
     * 复杂度
     * 时间：最坏 O(n!)，剪枝后实际只遍历满足条件的前缀，远小于 n!（LeetCode 限制 n ≤ 15）
     * 空间：O(n)（used[] + 递归栈）
     * 配合示例讲解（n=3）
     * 位置 1：能放 1、2、3（都满足整除）
     * 选 1 → 位置 2：只能选 2（3 不满足 2%3、3%2）
     * 选 2 → 位置 3：选 3 ✅ 有效排列
     * 选 2 → 位置 2：只能选 1
     * 选 1 → 位置 3：选 3 ✅ 有效排列
     * 选 3 → 位置 2：只能选 2
     * 选 2 → 位置 3：选 1 ✅ 有效排列
     * 总共有 3 个，和示例一致。
     */

    public static class Solution1 {

        public int countArrangement(int n) {
            backtrack(n, 1, new boolean[n + 1]);
            return count;
        }

        int count = 0;
        void backtrack(int n, int pos, boolean[] used){
            if(pos > n) {
                count++;
                return;
            }

            for(int num = 1; num <= n; num++){
                if(!used[num] && (num % pos == 0 || pos % num == 0)){
                    used[num] = true;
                    backtrack(n, pos + 1, used);
                    used[num] = false;
                }
            }
        }

    }

}
