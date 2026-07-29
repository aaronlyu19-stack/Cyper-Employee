package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.common.WithdrawHandleResult;

/**
 * 提现传输BO
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 16:36
 * @Version 1.0
 **/
public interface IWithdrawTransBo extends IFundStatusBo {

    /**
     * 获取授信申请号
     *
     * @return
     */
    String getCreditApplyNo();


    /**
     * 获取放款申请号
     *
     * @return
     */
    String getLendApplyNo();

    /**
     * 获取提现结果
     *
     * @return
     */
    WithdrawHandleResult getWithdrawHandleResult();

    /**
     * 设置提现结果
     *
     * @param result
     */
    void setWithdrawHandleResult(WithdrawHandleResult result);

}
