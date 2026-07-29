package cn.caijiajia.fundcore.util;

/**
 * @author liuchenglong
 * @date 2022/08/04/17:31
 */
public class ThreadLocalUtils {

    private static final ThreadLocal<String> PROPERTIES_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 获取配置
     *
     * @return 配置信息
     */
    public static String getProperties() {
        return PROPERTIES_THREAD_LOCAL.get();
    }

    /**
     * 设置配置信息
     *
     * @param property 配置信息
     */
    public static void setProperties(String property) {
        PROPERTIES_THREAD_LOCAL.set(property);
    }

    /**
     * 清空配置
     */
    public static void cleanProperties() {
        PROPERTIES_THREAD_LOCAL.remove();
    }

}
