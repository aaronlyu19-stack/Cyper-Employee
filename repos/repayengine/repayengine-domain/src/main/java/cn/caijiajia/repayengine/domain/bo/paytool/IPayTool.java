package cn.caijiajia.repayengine.domain.bo.paytool;

import cn.caijiajia.repayengine.common.enums.PayType;

/**
 * @author liMingLiang
 * @date 2018/12/4
 */
public interface IPayTool {

    /**
     * 支付方式号
     * 如：
     * 1. 银行卡支付：CardNo
     * 2. 微信支付：bizSerial
     * 3. 溢缴款支付：溢缴款账户
     *
     * @return
     */
    String getPayToolNo();

    /**
     * 获取支付方式类型
     *
     * @return
     */
    PayType getPayType();

    /**
     * 获取本次支付金额
     *
     * @return
     */
    Integer getPayAmount();

    /**
     * 指定支付工具减去指定金额
     *
     * @param amount
     * @return
     */
    IPayTool buildPayTool(Integer amount);
}
