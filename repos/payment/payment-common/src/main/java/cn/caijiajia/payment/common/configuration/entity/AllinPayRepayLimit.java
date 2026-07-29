package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

/**
 * 通联代扣限制
 */
@Data
public class AllinPayRepayLimit {

    /**
     * 每个商户号每天成功交易次数限制
     */
    private Integer daySuccessCountLimit;

    /**
     * 当日余额不足扣款次数限制
     */
    private Integer dayMoneyLackCountLimit;

    /**
     * 余额不足话术, 默认: 余额不足
     */
    private String moneyLackMessage = "余额不足";

    /**
     * 签约失败次数限制, 达上限后不走该渠道
     */
    private Integer signFailedCountLimit;

}
