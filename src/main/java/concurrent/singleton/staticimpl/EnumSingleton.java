package concurrent.singleton.staticimpl;

/**
 * 枚举
 * - 实例在枚举类初始化时创建，JVM 保证线程安全
 * - 反射不能创建枚举实例（Constructor.newInstance 会抛 IllegalArgumentException）
 * - 反序列化按名字返回已有实例，不会创建新对象
 * - 不叫 Enum，避免和 java.lang.Enum 重名
 */
public enum EnumSingleton {

    INSTANCE;

    public static EnumSingleton getInstance() {
        return INSTANCE;
    }
}
