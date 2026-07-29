package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author wuxiaoxing
 * @date 2023/6/19 14:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdLendResultNotify implements Serializable {
    private static final long serialVersionUID = 935616217029279730L;
    /**
     * 小赢用户标识
     */
    private String xyUserId;
    /**
     * 借款提现订单号
     */
    private String loanOrderId;

    /**
     * 借款审核结果
     */
    private String status;

    /**
     * 失败或者拒绝的原因
     */
    private String msg;

    /**
     * 放款成功的时间
     */
    private Integer loanSuccessTime;

    /**
     * 放款金额
     */
    private Integer loanAmount;

    /**
     * 合作方交易订单号
     */
    private String orderNo;

    /**
     * 年化利率
     */
    private BigDecimal yearRate;

    /**
     * 放款的资金通道
     */
    private String loanFundMode;
}
