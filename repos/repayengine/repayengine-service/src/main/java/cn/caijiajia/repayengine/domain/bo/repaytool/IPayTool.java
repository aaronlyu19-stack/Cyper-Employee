package cn.caijiajia.repayengine.domain.bo.repaytool;

import cn.caijiajia.repayengine.common.enums.PayType;

/**
 * @author liMingLiang
 * @desc 灰度结束后删除
 * @date 2018/12/4
 */
@Deprecated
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
     * 获取支付金额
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
    IPayTool split(Integer amount);
}
