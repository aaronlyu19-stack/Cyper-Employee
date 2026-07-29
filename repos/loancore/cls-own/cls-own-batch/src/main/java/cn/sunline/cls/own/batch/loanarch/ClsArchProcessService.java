package cn.sunline.cls.own.batch.loanarch;

import cn.sunline.cls.own.batch.loanarch.bo.ClsTermArchExternalData;
import cn.sunline.cls.own.batch.loanarch.bo.ClsTermArchRevertExternalData;

/**
 * <pre>
 * job执行结清订单分期计划归档
 * </pre>
 * Created by wangtaotao on 2021/1/29.
 */
public interface ClsArchProcessService {

    /**
     * job处理归档订单
     *
     * @param clsTermArchExternalData
     */
    void processArchLoan(ClsTermArchExternalData clsTermArchExternalData) throws InterruptedException;

    /**
     * job处理归档分期
     *
     * @param clsTermArchExternalData
     */
    void processArchTerm(ClsTermArchExternalData clsTermArchExternalData) throws InterruptedException;

    /**
     * job处理归档分期回灌
     *
     * @param clsTermArchRevertExternalData
     */
    void processArchTermRevert(ClsTermArchRevertExternalData clsTermArchRevertExternalData) throws InterruptedException;
}
