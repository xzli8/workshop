# 港交所 LMEC Back-End Hiring Test（2026）准备

岗位：Associate - Java Developer - LMEC（深圳，Java 21 / Spring Boot / Kafka / OpenShift，重写清算平台）

## 测试形式
- HackerRank，两道题：Programming + Object Oriented Programming
- AI 监考：摄像头、录屏、浏览行为；被标记的场次人工复核
- 不确认允许时不用 AI、不切出页面

## 猎头题库中可能对上的题
- 给定时间，判断多个 TTL 是否过期；TTL cache（出现两次，可能性高）
    - 代码：coding/TTLCache.java
- 排球比赛计分，选出分数最高的球队（出现两次，可能是 OOP 题）
    - 代码：coding/VolleyballLeague.java（Solution1 输入整场比分；Solution2 输入逐球得分）
- 两队比赛，level 平衡的最小值（同 LeetCode 1049；416 是它的判定版）
    - 代码：coding/TeamBalance.java
- 区间（interval）
    - 合并区间：data_structure_algorithm/leetcode/_56merge.java
    - 插入区间：data_structure_algorithm/leetcode/_57insert.java
    - 会议室：data_structure_algorithm/leetcode/_252canAttendMeetings.java、_253minMeetingRooms.java
- 单例（可能在 OOP 题里要求线程安全）
    - 代码：concurrent/singleton/staticimpl/（static getInstance 写法）
    - 双重检查锁（instance 要加 volatile，防止指令重排拿到未初始化完的对象）
    - 静态内部类（类加载保证线程安全，懒加载）
    - 枚举（防反射、防反序列化破坏）

## 题库中不属于这两道题的（后续面试可能问）
- SQL：交易统计（括号数字表示负数）、竖表变横表、跨表查询、ROW_NUMBER、字符串分割、日期函数
- 问答（英文讲原理）：TCP 拥塞控制、ClassLoader、AQS、JMM、线程池、OOM、内存管理、socket
- 选择：Java GC 算法
- Spark、K8s：更像数据平台岗的测试
