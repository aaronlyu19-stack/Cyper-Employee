package cn.caijiajia.hbloandeal.threadLocal;

/**
 * @author wuxiaoxing
 * @description
 * @create 2018-11-22 上午10:07
 */
public class MonitorThreadLocal {
    private static ThreadLocal<String> assetBank = new ThreadLocal<String>();
    private static ThreadLocal<String> assetProductId = new ThreadLocal<String>();
    private static ThreadLocal<String> lendAmount = new ThreadLocal<String>();
    private static ThreadLocal<Integer> stage = new ThreadLocal<Integer>();
    private static ThreadLocal<Integer> seq_no = new ThreadLocal<Integer>();
    private static ThreadLocal<String> blockedMsg = new ThreadLocal<String>();
    private static ThreadLocal<String> businessType = new ThreadLocal<String>();
    private static ThreadLocal<String> step = new ThreadLocal<String>();
    private static ThreadLocal<String> lendType = new ThreadLocal<String>();

    public static String getAssetBank() {
        return assetBank.get();
    }

    public static void setAssetBank(String value) {
        assetBank.set(value);
    }

    public static String getAssetProductId() {
        return assetProductId.get();
    }

    public static void setAssetProductId(String value) {
        assetProductId.set(value);
    }

    public static String getLendAmount() {
        return lendAmount.get();
    }

    public static void setLendAmount(String value) {
        lendAmount.set(value);
    }

    public static Integer getStage() {
        return stage.get();
    }

    public static void setStage(Integer value) {
        stage.set(value);
    }

    public static Integer getSeq_no() {
        return seq_no.get();
    }

    public static void setSeq_no(Integer value) {
        seq_no.set(value);
    }

    public static String getBlockedMsg() {
        return blockedMsg.get();
    }

    public static void setBlockedMsg(String value) {
        blockedMsg.set(value);
    }

    public static String getBusinessType() {
        return businessType.get();
    }

    public static void setBusinessType(String value) {
        businessType.set(value);
    }

    public static String getStep() {
        return step.get();
    }

    public static void setStep(String value) {
        step.set(value);
    }

    public static String getLendType() {
        return lendType.get();
    }

    public static void setLendType(String value) {
        lendType.set(value);
    }

    public static void clear() {
        assetBank.remove();
        assetProductId.remove();
        lendAmount.remove();
        stage.remove();
        seq_no.remove();
        blockedMsg.remove();
        businessType.remove();
        step.remove();
        lendType.remove();
    }
}
