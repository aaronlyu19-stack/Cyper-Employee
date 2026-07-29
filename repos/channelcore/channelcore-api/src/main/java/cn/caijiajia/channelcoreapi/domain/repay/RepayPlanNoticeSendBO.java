package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * 还款计划通知对象（传输至channelgw）
 *
 * @author liuchenglong
 * @date 2025-03-03 15:51
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayPlanNoticeSendBO {

    /**
     * 渠道用户 id
     */
    private String cuid;

    /**
     * 订单信息
     */
    private RepayPlanNoticeSendBO.StageOrderSendBO stageOrder;

    /**
     * 借款流水号
     */
    private String lendSerial;

    @Getter
    @Setter
    @ToString
    public static class StageOrderSendBO {
        /**
         * 数禾用户标识
         */
        private String uid;
        /**
         * 渠道订单号
         */
        private String channelLoanId;
        /**
         * 渠道借款流水号
         */
        private String channelLendSerial;
        /**
         * 借款金额
         */
        private Integer lendAmount;
        /**
         * 数禾订单号
         */
        private String orderNo;
        /**
         * 总分期数
         */
        private Integer totalStage;
        /**
         * 订单状态
         */
        private OrderStatus orderStatus;
        /**
         * 所属渠道
         */
        private String channel;
        /**
         * 订单所属产品编码
         */
        private String productCd;
        /**
         * 放款资方
         */
        private String assetBank;
        /**
         * 资产包
         */
        private String assetId;
        /**
         * 逾期天数
         */
        private Integer overDueDays;
        /**
         * 结清时间
         */
        private Long paidOutDate;
        /**
         * 结清时间
         */
        private Long firstInterestDate;
        /**
         * 订单年化利率
         */
        private BigDecimal interestRate;
        /**
         * 借款本金
         */
        private Integer loanPrincipal;
        /**
         * 还款分期列表，列表元素类型为 StagePlanBO
         */
        private List<RepayPlanNoticeSendBO.StagePlanSendBO> stagePlanBos;
    }

    @Getter
    @Setter
    @ToString
    public static class StagePlanSendBO {
        /**
         * 期数
         */
        private Integer stageNo;
        /**
         * 分期号
         */
        private String stagePlanNo;
        /**
         * 分期状态
         */
        private PlanStatus planStatus;
        /**
         * 还款日
         */
        private Long repaymentDate;
        /**
         * 结清时间
         */
        private Long paidOutTime;
        /**
         * 逾期天数
         */
        private Integer overdueDays;
        /**
         * 总应还金额，单位为分
         */
        private Integer amount;
        /**
         * 总应还本金，单位为分
         */
        private Integer principal;
        /**
         * 总应还利息，单位为分
         */
        private Integer interest;
        /**
         * 总应还担保费，单位为分
         */
        private Integer guaranteeFee;
        /**
         * 总应还罚息，单位为分
         */
        private Integer pen;
        /**
         * 总应还提前结清手续费，单位为分
         */
        private Integer preFee;
        /**
         * 优惠总金额，单位为分
         */
        private Integer couponAmount;
        /**
         * 优惠本金，单位为分
         */
        private Integer couponPrincipal;
        /**
         * 优惠利息，单位为分
         */
        private Integer couponInterest;
        /**
         * 优惠担保费，单位为分
         */
        private Integer couponGuaranteeFee;
        /**
         * 调减利息，单位为分
         */
        private Integer adjustInterest;
        /**
         * 调减担保费，单位为分
         */
        private Integer adjustGuaranteeFee;
        /**
         * 调减罚息，单位为分
         */
        private Integer adjustPen;
        /**
         * 已还总金额，单位为分
         */
        private Integer paidAmount;
        /**
         * 已还本金，单位为分
         */
        private Integer paidPrincipal;
        /**
         * 已还利息，单位为分
         */
        private Integer paidInterest;
        /**
         * 已还担保费，单位为分
         */
        private Integer paidGuaranteeFee;
        /**
         * 已还罚息，单位为分
         */
        private Integer paidPen;
        /**
         * 已还提前结清手续费，单位为分
         */
        private Integer paidPreFee;
        /**
         * 未还总金额，单位为分
         */
        private Integer unpaidAmount;
        /**
         * 未还本金，单位为分
         */
        private Integer unpaidPrincipal;
        /**
         * 未还利息，单位为分
         */
        private Integer unpaidInterest;
        /**
         * 未还担保费，单位为分
         */
        private Integer unpaidGuaranteeFee;
        /**
         * 未还罚息，单位为分
         */
        private Integer unpaidPen;
        /**
         * 未还提前结清手续费，单位为分
         */
        private Integer unpaidPreFee;
        /**
         * 逾期状态
         */
        private String exceedStatus;
        /**
         * 扣款类型
         */
        private String deductType;

    }
}
