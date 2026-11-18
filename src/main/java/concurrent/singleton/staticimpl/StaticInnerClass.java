package concurrent.singleton.staticimpl;

/**
 * 静态内部类
 * - Holder 在第一次调用 getInstance 时才初始化，所以是懒加载
 * - 由 JVM 保证类初始化线程安全，getInstance 不用加锁
 */
public class StaticInnerClass {

    private StaticInnerClass() {}

    private static class Holder {
        static final StaticInnerClass INSTANCE = new StaticInnerClass();
    }

    public static StaticInnerClass getInstance() {
        return Holder.INSTANCE;
    }
}
