package concurrent.singleton.staticimpl;

/**
 * 懒汉式（方法加锁）
 * - static synchronized 锁的是 Lazy.class
 * - 线程安全、懒加载
 * - 缺点：实例创建后每次 getInstance 仍要加锁
 * - 去掉 synchronized 就不安全：多个线程同时看到 instance == null，各自创建一个实例
 */
public class Lazy {

    private static Lazy instance;

    private Lazy() {}

    public static synchronized Lazy getInstance() {
        if (instance == null) instance = new Lazy();
        return instance;
    }
}
