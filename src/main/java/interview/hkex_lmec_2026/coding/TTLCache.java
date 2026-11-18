package interview.hkex_lmec_2026.coding;

import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * 题库：给定一个时间，计算多个 TTL 是否过期；TTL cache
 *
 * 题目（推测）
 * - 实现带 TTL 的缓存：put(key, value, ttl, now)、get(key, now)
 * - 过期的 key 取不到，并且要能被清理掉
 *
 * 先确认的点
 * - 边界：now == put 时间 + ttl 算不算过期（这里按算过期，即存活区间 [put 时间, put 时间 + ttl)）
 * - ttl 单位（秒 / 毫秒），时间用 long，now + ttl 可能溢出
 * - ttl <= 0 的含义（立即过期 / 永不过期），这里按立即过期
 * - 时间由参数传入，不用 System.currentTimeMillis()（方便测试）
 *
 * 思路：map + 最小堆 + lazy delete
 * - 一个 Node(key, value, expireAt) 同时放进 map 和最小堆，两边引用同一个对象（expireAt 只存一份）
 * - HashMap<key, Node>：按 key 查
 * - 按 expireAt 排序的最小堆：每次操作前弹出已过期的（主动清理，不访问的过期 key 也能删掉）
 * - 只用 map、get 时才删：从不访问的过期 key 会一直占内存，所以加堆
 * - 同一个 key 被覆盖后，旧 Node 还在堆里（堆不支持按 key 删），等它到期弹出时再处理（lazy delete）
 *     - 弹出时只有 map 里当前的 Node 就是它（引用相等）才删
 *     - 不是它：说明是旧 Node，map 里的新值不能删；新值如果也过期了，它自己的 Node 会在同一轮循环里弹出并删除
 * - 时间复杂度：put O(log N)；get 均摊 O(log N)（含清理）
 * - 空间复杂度：O(N + 覆盖次数)
 *
 * 追问
 * - 多线程：map 和堆要一起改，单独换成 ConcurrentHashMap / PriorityBlockingQueue 不够，要整体加锁（或读写锁）
 * - 容量上限：再加 LRU（LinkedHashMap accessOrder = true）
 * - 堆里的旧 Node 太多：定期重建堆
 */
public class TTLCache<K, V> {

    private static class Node<K, V> {
        final K key;
        final V value;
        final long expireAt;

        Node(K key, V value, long expireAt) {
            this.key = key;
            this.value = value;
            this.expireAt = expireAt;
        }
    }

    private final Map<K, Node<K, V>> map = new HashMap<>();

    private final PriorityQueue<Node<K, V>> heap =
            new PriorityQueue<>((a, b) -> Long.compare(a.expireAt, b.expireAt));

    public void put(K key, V value, long ttl, long now) {
        evictExpired(now);
        if (ttl <= 0) {
            map.remove(key);
            return;
        }
        // 溢出时按永不过期处理
        long expireAt = now > Long.MAX_VALUE - ttl ? Long.MAX_VALUE : now + ttl;
        Node<K, V> node = new Node<>(key, value, expireAt);
        map.put(key, node);
        heap.offer(node);
    }

    public V get(K key, long now) {
        evictExpired(now);
        Node<K, V> node = map.get(key);
        return node == null ? null : node.value;
    }

    public int size(long now) {
        evictExpired(now);
        return map.size();
    }

    private void evictExpired(long now) {
        while (!heap.isEmpty() && heap.peek().expireAt <= now) {
            Node<K, V> node = heap.poll();
            // 只删 map 里当前的就是这个 Node 的情况（Node 没重写 equals，比较的是引用）
            map.remove(node.key, node);
        }
    }

    public static class TestTTLCache {

        @Test
        public void getAndExpire() {
            TTLCache<String, Integer> c = new TTLCache<>();
            c.put("a", 1, 10, 0);
            Assert.assertEquals(Integer.valueOf(1), c.get("a", 9));
            // 边界：到 10 就过期
            Assert.assertNull(c.get("a", 10));
        }

        @Test
        public void overwriteExtendsTTL() {
            TTLCache<String, Integer> c = new TTLCache<>();
            c.put("a", 1, 10, 0);
            c.put("a", 2, 10, 5);
            // 旧 Node 10 过期，不能把新值删掉
            Assert.assertEquals(Integer.valueOf(2), c.get("a", 12));
            Assert.assertNull(c.get("a", 15));
        }

        @Test
        public void overwriteShortensTTL() {
            TTLCache<String, Integer> c = new TTLCache<>();
            c.put("a", 1, 100, 0);
            c.put("a", 2, 5, 1);
            // 新值 6 过期；旧 Node 100 还在堆里，不影响
            Assert.assertNull(c.get("a", 10));
            c.put("a", 3, 200, 50);
            // 100 时弹出旧 Node，map 里已经是新 Node，不能删
            Assert.assertEquals(Integer.valueOf(3), c.get("a", 120));
        }

        @Test
        public void activeEviction() {
            TTLCache<String, Integer> c = new TTLCache<>();
            c.put("a", 1, 5, 0);
            c.put("b", 2, 20, 0);
            // a 没被访问过，也会被清掉
            Assert.assertEquals(1, c.size(10));
        }

        @Test
        public void nonPositiveTTL() {
            TTLCache<String, Integer> c = new TTLCache<>();
            c.put("a", 1, 10, 0);
            c.put("a", 2, 0, 1);
            Assert.assertNull(c.get("a", 1));
        }
    }
}
