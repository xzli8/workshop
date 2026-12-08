# 微软 Core AI（Azure Intelligent Container Platform）SWE II Loop 面经

岗位：Software Engineer II, Core AI，北京（JD 见 resume/docs/jd/microsoft-swe2-core-ai.md）

## 第一轮：带依赖的任务最短完成时间
- 题目
    - n 个任务，每个有耗时；依赖 [before, after] 表示 before 完成后 after 才能开始
    - 无依赖关系的任务可以并行，求全部完成的最短时间；有环返回 -1
- 原题：LeetCode 2050.并行课程III（相关 1136、207、210）
- 解法：拓扑排序（Kahn）+ DP
    - 完成时间 = max(所有前置任务的完成时间) + 自己的耗时
    - 答案 = 所有任务完成时间的最大值（关键路径）
    - 出队任务数 < n 说明有环
- 复杂度：时间 O(V + E)，空间 O(V + E)
- 面试代码（Go）的问题
    - 更新后继时直接赋值，没取 max；有多个前置任务时结果取决于出队顺序
- 追问：输出关键路径；最多同时做 k 个任务
- 代码：coding/MinCompletionTime.java

## 第二轮：两道题

### 题 1：服务 5xx 告警
- 题目
    - 日志逐条到达（timestamp、serviceName、code）
    - 某服务在时间窗口 PERIOD 内的 5xx 数超过 MAX_COUNT 就告警，返回服务名；否则返回 null
- 原题：无直接对口，同类是 LeetCode 362.敲击计数器
- 解法：Map<serviceName, Deque<timestamp>>，每个服务一个滑动窗口
    - 来一条 5xx：弹出窗口外的时间戳，加入当前时间戳，队列长度 > MAX_COUNT 就告警
    - 时间均摊 O(1)
- 面试代码的问题
    - 字符串用 != 比较（要用 equals；"503" 这类也应算 5xx）
    - getOrDefault 拿到的新队列没 put 回 map，永远不会告警
    - 阈值写死成 5，没用 MAX_COUNT
- 追问方向：告警冷却去重、每秒错误量大（改环形桶）、日志乱序、map 清理、多线程、分布式（按服务名分区）
- 代码：coding/ServiceErrorAlarm.java

### 题 2：出现次数超过一半的数
- 原题：LeetCode 169.多数元素（追问 229）
- 解法：Boyer-Moore 投票，时间 O(N)，空间 O(1)
- 面试代码的问题
    - count 减到 0 换候选人时没有把 count 设成 1
    - 反例 [1, 2, 3, 3, 3]：应返回 3，面试代码返回 2
- 追问：不保证存在多数元素时再遍历验证一次；超过 n/3 用两个候选人
- 代码：coding/MajorityElement.java

## 第三轮：只出现一次的数字三连
- 136.只出现一次的数字
    - 其他数都出现两次，找出只出现一次的那个
    - 全部异或：相同的数异或为 0，剩下的就是答案；时间 O(N)，空间 O(1)
- 137.只出现一次的数字II
    - 其他数都出现三次
    - 按位统计：每一位上 1 的个数对 3 取模，余下的就是答案在这一位的值
    - 进阶：状态机（ones / twos 两个变量）做到 O(1) 空间、一次遍历
- 260.只出现一次的数字III
    - 有两个数只出现一次，其他都出现两次
    - 全部异或得到 x = a ^ b；取 x 的最低位 1（x & -x），按这一位把数分成两组，每组各自异或得到 a、b
    - 注意 x 为 Integer.MIN_VALUE 时 x & -x 仍是它本身，不影响结果
- 代码：data_structure_algorithm/leetcode/_136singleNumber.java、_137singleNumber.java、_260singleNumber.java

## AI Coding 轮：仓库构建计划命令行工具
- 题目（原文）
    - A repository contains multiple components that are built and released together. Each component will have a self-contained Dockerfile.
    - We want a command-line tool that discovers the buildable components in a repository and generates a build plan.
    - A repository build has one version, and every artifact produced by that build must use that version.
