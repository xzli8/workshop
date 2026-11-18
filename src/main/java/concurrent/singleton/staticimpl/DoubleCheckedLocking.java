package concurrent.singleton.staticimpl;

/**
 * 双重检查锁
 * - 第一次检查：实例已创建时不加锁
 * - 第二次检查：多个线程都通过了第一次检查，拿到锁后要再判断一次，否则会重复创建
 * - volatile：new 分三步（分配内存、初始化、赋值给 instance），后两步可能重排
 *     - 不加 volatile，其他线程可能在第一次检查时拿到已赋值但还没初始化完的对象
 */
public class DoubleCheckedLocking {

    private static volatile DoubleCheckedLocking instance;

    private DoubleCheckedLocking() {}

    public static DoubleCheckedLocking getInstance() {
        if (instance == null) {
            synchronized (DoubleCheckedLocking.class) {
                if (instance == null) instance = new DoubleCheckedLocking();
            }
        }
        return instance;
    }
}
