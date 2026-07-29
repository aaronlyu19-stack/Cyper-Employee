package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * 台账推送扩展信息
 * @author zfl
 * @date 2024/11/7 15:04
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SelfStageExtraContent {
    /**
     * 订单创建时间
     */
    private Date orderCreateTime;

    /**
     * 首息日
     */
    private Date firstInterestDate;

    /**
     * 放款机构编号
     */
    private String lendFundCode;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 扣款 + 入账流水号
     */
    private String incomeSerial;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 调账工单号/还款冲销工单号
     */
    private String adjustId;

    /**
     * 退款渠道
     */
    private String refundChannel;

    /**
     * 工单类型
     */
    private String workOrderType;

    /**
     * 优惠券
     */
    private String coupon;

    /**
     * 应退金额
     */
    private Integer refundAmount;

    /**
     * 实退金额
     */
    private Integer refundedAmount;

    /**
     * 交易立减冲销金额
     */
    private Integer instantDiscountReverse;

    /**
     * 交易立减使用金额
     */
    private Integer instantDiscountUse;

    /**
     *
     */
    private String transSerial;

    /**
     * 退货
     */
    private String refund;


    /**
     * 退款类型
     * |- 还款返现：REFUNDED_REBATE
     */
    private String refundType;

    /**
     * 返现明细列表
     */
    private String rebateDetails;

    /**
     * 借据类型
     */
    private LoanTypeEnum loanType;

    /**
     * 主借据号
     */
    private String mainOrderNo;
    /**
     * 结清类型
     */
    private String paidOutType;


}
