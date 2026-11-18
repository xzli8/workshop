package interview.microsoft_CoreAI_2026.coding;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Loop 第一轮：带依赖的任务最短完成时间
 *
 * 题目
 * - taskCount 个任务（编号 0 ~ taskCount-1），durations[i] 是任务 i 的耗时
 * - dependencies[k] = {before, after}：before 完成后 after 才能开始
 * - 没有依赖关系的任务可以并行（人手不限）
 * - 求所有任务完成的最短时间；依赖有环返回 -1
 *
 * 原题：LeetCode 2050.并行课程III（相关 1136.并行课程、207 / 210.课程表）
 *
 * 思路：拓扑排序（Kahn）+ DP
 * - 任务是节点，依赖 before → after 是有向边
 * - 任务最早完成时间 = 所有前置任务中最晚的完成时间 + 自己的耗时
 * - 答案 = 所有任务完成时间的最大值（DAG 上节点权重和最大的路径，即关键路径）
 * - 按拓扑序算：节点出队时，它所有前驱都已经算完，finishTime 是最终值
 * - 环检测：出队的任务数 < taskCount，说明环上的节点入度永远减不到 0
 *
 * 易错点（面试时写成了直接赋值）
 * - 错：finishTime[next] = finishTime[cur] + durations[next]
 *     - 有多个前置任务时，后出队的前置会覆盖先出队的，结果取决于出队顺序
 *     - 例：0 耗时 5，1 耗时 1，2 耗时 1，依赖 0→2、1→2：0、1 依次出队，2 的完成时间被 1 覆盖成 2，答案 5，正确是 6
 * - 对：取最大值，要等最晚完成的前置任务
 *
 * 复杂度（V = taskCount，E = 依赖数）
 * - 时间 O(V + E)：建图 O(E)；每个任务出入队一次 O(V)；每条边在起点出队时处理一次 O(E)
 * - 空间 O(V + E)：邻接表 O(V + E)；indegree、finishTime、queue 各 O(V)
 *
 * 追问
 * - 输出关键路径：更新 max 时记录来自哪个前驱，最后从完成时间最大的节点往回走
 * - 最多同时做 k 个任务：变成调度问题（拓扑排序 + 优先队列模拟）；一般情况求最优解是 NP 难的
 */
public class MinCompletionTime {

    public int minCompletionTime(int taskCount, int[] durations, int[][] dependencies) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < taskCount; i++) graph.add(new ArrayList<>());
        int[] indegree = new int[taskCount];
        for (int[] d : dependencies) {
            graph.get(d[0]).add(d[1]);
            indegree[d[1]]++;
        }

        Deque<Integer> queue = new ArrayDeque<>();
        int[] finishTime = new int[taskCount];
        for (int i = 0; i < taskCount; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
                finishTime[i] = durations[i];
            }
        }

        int completed = 0, answer = 0;
        while (!queue.isEmpty()) {
            int cur = queue.poll();
            completed++;
            answer = Math.max(answer, finishTime[cur]);
            for (int next : graph.get(cur)) {
                // 取最大值：要等所有前置任务都完成
                finishTime[next] = Math.max(finishTime[next], finishTime[cur] + durations[next]);
                if (--indegree[next] == 0) queue.offer(next);
            }
        }
        return completed == taskCount ? answer : -1;
    }

    public static class TestMinCompletionTime {

        private final MinCompletionTime s = new MinCompletionTime();

        @Test
        public void multiplePrerequisitesTakeMax() {
            // 面试代码会返回 5
            Assert.assertEquals(6, s.minCompletionTime(3, new int[]{5, 1, 1}, new int[][]{{0, 2}, {1, 2}}));
        }

        @Test
        public void independentTasksRunInParallel() {
            Assert.assertEquals(4, s.minCompletionTime(3, new int[]{1, 4, 2}, new int[][]{}));
        }

        @Test
        public void chain() {
            Assert.assertEquals(6, s.minCompletionTime(3, new int[]{1, 2, 3}, new int[][]{{0, 1}, {1, 2}}));
        }

        @Test
        public void leetcode2050Example() {
            // n = 5, relations = [[1,5],[2,5],[3,5],[3,4],[4,5]], time = [1,2,3,4,5]（编号转成从 0 开始）
            Assert.assertEquals(12, s.minCompletionTime(5, new int[]{1, 2, 3, 4, 5},
                    new int[][]{{0, 4}, {1, 4}, {2, 4}, {2, 3}, {3, 4}}));
        }

        @Test
        public void cycleReturnsMinusOne() {
            Assert.assertEquals(-1, s.minCompletionTime(3, new int[]{1, 1, 1}, new int[][]{{0, 1}, {1, 2}, {2, 1}}));
        }
    }
}
