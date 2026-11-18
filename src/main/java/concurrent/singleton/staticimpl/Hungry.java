package concurrent.singleton.staticimpl;

/**
 * 饿汉式
 * - 类初始化时创建实例，JVM 保证类初始化只执行一次且线程安全
 * - 不是懒加载：类一初始化就创建（访问类的任何静态成员都会触发初始化）
 */
public class Hungry {

    private static final Hungry INSTANCE = new Hungry();

    private Hungry() {}

    public static Hungry getInstance() {
        return INSTANCE;
    }
}
