package interview.microsoft_CoreAI_2026.coding;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Loop 第二轮（题 1）：服务 5xx 告警
 *
 * 题目
 * - 日志按时间顺序逐条到达：timestamp、serviceName、code
 * - 某个服务在 PERIOD 时间窗口内的 5xx 错误数超过 MAX_COUNT，就告警
 * - recv(log)：不告警返回 null，告警返回该服务名
 *
 * 原题：无直接对口，同类是 LeetCode 362.敲击计数器（滑动窗口计数）
 *
 * 思路：每个服务一个时间戳队列（滑动窗口）
 * - Map<serviceName, Deque<timestamp>>，只存 5xx 的时间戳
 * - 收到 5xx：先弹出窗口外的旧时间戳，再加入当前时间戳
 * - 队列长度 > MAX_COUNT：告警
 * - 时间 均摊 O(1)（每个时间戳只入队出队一次）；空间 O(服务数 × MAX_COUNT 级别)
 *
 * 面试代码的问题
 * - log.code != "5xx"：字符串用 != 比较的是引用，要用 equals；"503" 这类具体码也应算 5xx，这里用 startsWith("5")
 * - getOrDefault(..., new ArrayDeque<>()) 拿到的新队列没有 put 回 map，下次来又是空队列，永远不会告警
 * - 阈值写死成 5，没用常量 MAX_COUNT
 *
 * 追问
 * - 同一服务持续告警：记录上次告警时间，冷却期内不重复告警
 * - 每秒错误量很大：队列改成每秒一个桶（环形桶，同 HitCounter），内存固定
 * - 日志乱序：按时间排序的结构（TreeMap）或允许一定延迟的水位线
 * - 服务很多、长期不报错：定期清理空队列，避免 map 无限增长
 * - 多线程：ConcurrentHashMap + 每个服务的队列加锁
 * - 分布式：按 serviceName 分区到同一个消费者（Kafka 按 key 分区），保证同一服务的日志在一个实例里计数
 */
public class ServiceErrorAlarm {

    public static class Log {
        final long timestamp;
        final String serviceName;
        final String code;

        public Log(long timestamp, String serviceName, String code) {
            this.timestamp = timestamp;
            this.serviceName = serviceName;
            this.code = code;
        }
    }

    private final long period;

    private final int maxCount;

    private final Map<String, Deque<Long>> errors = new HashMap<>();

    public ServiceErrorAlarm(long period, int maxCount) {
        this.period = period;
        this.maxCount = maxCount;
    }

    public String recv(Log log) {
        if (log == null || log.code == null || !log.code.startsWith("5")) return null;

        Deque<Long> q = errors.computeIfAbsent(log.serviceName, k -> new ArrayDeque<>());
        // 窗口是 [timestamp - period, timestamp]
        while (!q.isEmpty() && q.peekFirst() < log.timestamp - period) q.pollFirst();
        q.offerLast(log.timestamp);
        return q.size() > maxCount ? log.serviceName : null;
    }

    public static class TestServiceErrorAlarm {

        @Test
        public void alarmWhenExceedingThresholdInWindow() {
            ServiceErrorAlarm a = new ServiceErrorAlarm(100, 2);
            Assert.assertNull(a.recv(new Log(1, "svcA", "500")));
            Assert.assertNull(a.recv(new Log(2, "svcA", "503")));
            Assert.assertEquals("svcA", a.recv(new Log(3, "svcA", "502")));
        }

        @Test
        public void non5xxIgnored() {
            ServiceErrorAlarm a = new ServiceErrorAlarm(100, 1);
            Assert.assertNull(a.recv(new Log(1, "svcA", "200")));
            Assert.assertNull(a.recv(new Log(2, "svcA", "404")));
            Assert.assertNull(a.recv(new Log(3, "svcA", "500")));
        }

        @Test
        public void oldErrorsExpire() {
            ServiceErrorAlarm a = new ServiceErrorAlarm(10, 2);
            a.recv(new Log(1, "svcA", "500"));
            a.recv(new Log(2, "svcA", "500"));
            // 1、2 都已经在窗口外
            Assert.assertNull(a.recv(new Log(20, "svcA", "500")));
        }

        @Test
        public void servicesCountedSeparately() {
            ServiceErrorAlarm a = new ServiceErrorAlarm(100, 1);
            Assert.assertNull(a.recv(new Log(1, "svcA", "500")));
            Assert.assertNull(a.recv(new Log(2, "svcB", "500")));
            Assert.assertEquals("svcB", a.recv(new Log(3, "svcB", "500")));
        }
    }
}
