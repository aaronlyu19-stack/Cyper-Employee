package cn.caijiajia.fundcore.util.substitutor;

/**
 * @author chenlong
 * @date 2019-05-15 17:14
 */
public class SelfParameterThreadLocal {
    private static ThreadLocal<String> selfRequestId = new ThreadLocal();
    private static ThreadLocal<String> selfInterfaceId = new ThreadLocal();

    public static void setSelfRequestId(String requestId) {
        selfRequestId.set(requestId);
    }

    public static String getSelfRequestId() {
        return selfRequestId.get();
    }

    public static void setSelfRequestId(ThreadLocal<String> selfRequestId) {
        SelfParameterThreadLocal.selfRequestId = selfRequestId;
    }

    public static String getSelfInterfaceId() {
        return selfInterfaceId.get();
    }

    public static void setSelfInterfaceId(ThreadLocal<String> selfInterfaceId) {
        SelfParameterThreadLocal.selfInterfaceId = selfInterfaceId;
    }

    public static void setSelfInterfaceId(String interfaceId) {
        selfInterfaceId.set(interfaceId);

    }

    public static void clear() {
        selfRequestId.set(null);
        selfInterfaceId.set(null);
    }
}
