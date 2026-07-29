package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.common.WipeOutResult;

/**
 * 抹账传输BO
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 19:40
 * @Version 1.0
 **/
public interface IWipeOutTransBo extends IFundStatusBo {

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
     * 获取抹账结果
     *
     * @return
     */
    WipeOutResult getWipeOutResult();

    /**
     * 设置抹账结果
     *
     * @param result
     */
    void setWipeOutResult(WipeOutResult result);

}
