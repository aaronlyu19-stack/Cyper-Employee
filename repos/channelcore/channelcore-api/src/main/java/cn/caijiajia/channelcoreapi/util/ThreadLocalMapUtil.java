package cn.caijiajia.channelcoreapi.util;

import java.util.HashMap;
import java.util.Map;

/**
 * ThreadLocal工具类
 *
 * @author wangtaotao
 */
public class ThreadLocalMapUtil {

    /**
     * api迁移数据标识
     */
    public static final String API_MIGRATE = "API_MIGRATE";

    /**
     * 每个线程创建了一个独立的 HashMap 实例
     */
    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL_MAP = ThreadLocal.withInitial(HashMap::new);

    public static void put(String key, Object value) {
        THREAD_LOCAL_MAP.get().put(key, value);
    }

    public static void setCommonParams(String channel, String bizSerial, String uid) {
        put("channel", channel);
        put("bizSerial", bizSerial);
        put("uid", uid);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(String key) {
        final Object o = THREAD_LOCAL_MAP.get().get(key);
        return o == null ? null : (T) o;
    }

    public static void remove(String key) {
        THREAD_LOCAL_MAP.get().remove(key);
    }

    public static void clear() {
        THREAD_LOCAL_MAP.get().clear();
        THREAD_LOCAL_MAP.remove();
    }
}    