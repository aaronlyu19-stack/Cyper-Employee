package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;

/**
 * bpm工具类
 * create date: 2020/9/16
 * @author yuzhimin
 */
public class BpmUtil {

    private static final String CUST_ACCOUNT_OPR = "custaccountopr";

    /**
     * 是否o系统，根据r_E
     * @return
     */
    public static boolean isOprSystem() {
        return CUST_ACCOUNT_OPR.equals(ParameterThreadLocal.getRequester());
    }
}
