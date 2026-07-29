package cn.caijiajia.fundcore.multidb.threadlocal;

/**
 * 业务流静态常量存储类
 *
 * @Author wangjingyuan
 * @Date 2019-05-11 14:39
 * @Version 1.0
 **/
public abstract class DbKeyThreadlocalStore {

    private static final ThreadLocal<String> bankThreadLocal = new ThreadLocal<>();

    /**
     * 获取资方标记
     *
     * @return
     */
    public static String getBankThreadLocal() {
        return bankThreadLocal.get();
    }

    /**
     * 设置资方标记
     *
     * @param bank
     */
    public static void setBankThreadLocal(String bank) {
        bankThreadLocal.set(bank);
    }

    /**
     * 清空资方标记
     */
    public static void clearBankThreadLocal() {
        bankThreadLocal.remove();
    }

}
