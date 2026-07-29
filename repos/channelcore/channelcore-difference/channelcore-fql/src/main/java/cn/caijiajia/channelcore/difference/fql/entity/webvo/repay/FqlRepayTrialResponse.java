package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/3/29 18:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlRepayTrialResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -3082347755596818175L;
    /**
     * 每月还款日
     */
    private Integer repayDay;

    /**
     * 月供
     * 单位：元
     */
    private Double monPay;

    /**
     * 合计应还
     * 合计应还 = 合计已还+合计待还
     * 单位：元
     */
    private Double dueAmount;

    /**
     * 合计已还
     */
    private Double paidAmount;

    /**
     * 合计待还
     * 本次提前结清需要还的金额
     * 本金+综合费用+逾期罚金-提前还款优惠-优惠券减免金额
     */
    private Double repayAmount;

    /**
     * 本金 (本次提前结清所还的本金金额)
     */
    private Double capitalAmount;

    /**
     * 综合费用
     */
    private Double feeAmount;

    /**
     * 服务费
     */
    private Double serviceFee;

    /**
     * 担保费
     */
    private Double guaranteeFee;

    /**
     * 逾期罚金
     */
    private Double penaltyAmount;

    /**
     * 提前还款优惠金额
     */
    private Double prepayReduceAmount;

    /**
     * 优惠券减免金额
     */
    private Double discountReduceAmount;

    /**
     * 提前结清违约金
     * 单位：元，保留两位小数
     */
    private Double ldAmount;
}
