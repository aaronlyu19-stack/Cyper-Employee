package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 待还款账单查询响应
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HtjrDueRepayBillQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -7834806861016831551L;

    /**
     * 订单列表
     */
    private List<OrderInfo> orderInfos;


    /**
     * 订单详情
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderInfo implements Serializable  {
        private static final long serialVersionUID = -7881555026811398258L;
        /**
         * 借款外部单号
         */
        private String outOrderNo;
        /**
         * 借款时间戳
         */
        private Long loanTime;
        /**
         * 借款金额
         */
        private Long loanAmount;
        /**
         * 银行卡号【当前扣款卡】
         */
        private String cardNo;
        /**
         * 发卡行缩写【当前扣款卡】
         */
        private String abbreviation;
        /**
         * 发卡行名称【当前扣款卡】
         */
        private String bankName;
        /**
         * 总期次
         */
        private Integer termNum;
        /**
         * 当前期次
         */
        private Integer currentTerm;
        /**
         * 当期还款日期
         * 格式：yyyyMMdd，currentTerm期次的应还款日期
         */
        private String repayDate;
        /**
         * 应还总金额
         * repayPlanItems里各个期次数据的相应金额的总和，（优惠前的金额）
         */
        private Integer repayAmount;
        /**
         * 应还本金
         */
        private Integer repayPrincipal;
        /**
         * 应还利息
         */
        private Integer repayInterest;
        /**
         * 应还服务费
         */
        private Integer repayFee;
        /**
         * 应还逾期本金罚息
         */
        private Integer prinPenalty;
        /**
         * 应还逾期利息罚息
         */
        private Integer interPenalty;
        /**
         * 应还保险费用
         */
        private Integer insuranceAmount;
        /**
         * 应还担保费用
         */
        private Integer guaranteeAmount;
        /**
         * 应还担保咨询费用
         */
        private Integer guaranteeConsultAmount;
        /**
         * 当前最大逾期天数
         */
        private Integer overdueDays;
        /**
         * 状态提示信息
         */
        private String statusTagInfo;
        /**
         * 还款状态【“正常还款”发起时，还款计划内的所有期次都将被选中，不支持用户手动选期次】
         * REPAY：可发起正常还款和提前结清
         * PRE_REPAY：只可提前结清，不能发起正常还款
         * BAN_REPAY： 不能正常还款，也不能提前结清
         * REPAYING：还款中
         * BAN_PRE_REPAY： 只可发起正常还款，不能提前结清
         * REFUNDING退款中
         */
        private String status;
        /**
         * 还款计划列表
         * REPAY：返回可还款期次的还款计划（包括【待还、逾期】），无需返回不可还款的期次（已还清以及未到还款日的期次）。
         * PRE_REPAY：返回最近一期可还，有提前结清金额，用于向用户展示即将还款信息。
         * BAN_REPAY：返回最近一期可还，用于向用户展示即将还款信息。
         * BAN_PRE_REPAY：返回可还款期次的还款计划（包括【待还、逾期】）。
         * REPAYING：返回正在还的期次，用于向用户展示。
         */
        private List<RepayPlanItem> repayPlanItems;
        /**
         * 仅支持单笔按期还款
         * 默认为false，传true前端只能单选还款，限制多笔合并还款可返回
         */
        private String onlySingleRepay;
        /**
         * 提前结清总保险费用【提前结清需要
         */
        private Integer preInsuranceAmount;
        /**
         * 提前结清总担保费用【提前结清需要】
         */
        private Integer preGuaranteeAmount;
        /**
         *提前结清总担保咨询费用【提前结清需要】
         */
        private Integer preGuaranteeConsultAmount;
        /**
         * 提前结清总金额【提前结清需要】	=本金+利息+罚息+服务费+违约金+保险费用 （优惠前的金额）
         */
        private Integer preRepayAmount;
        /**
         * 提前结清优惠券减免金额【提前结清需要】
         */
        private Integer preReductionAmount;
        /**
         * 前结清应还本金【提前结清需要】
         */
        private Integer preRepayPrincipal;
        /**
         * 提前结清利息【提前结清需要】
         */
        private Integer preRepayInterest;
        /**
         * 提前结清应还利息逾期罚息【提前结清需要】
         */
        private Integer preRepayOvdInterPenalty;
        /**
         * 提前结清应还本金逾期罚息【提前结清需要】
         */
        private Integer preRepayOvdPrinPenalty;
        /**
         * 提前结清应还服务费【提前结清需要】
         */
        private Integer preRepayFee;
        /**
         * 提前还款违约金【提前结清需要】
         */
        private Integer prePenalty;
    }

    /**
     * 还款计划明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanItem implements Serializable {

        private static final long serialVersionUID = -5660018713135517384L;
        /**
         * 期次
         */
        private Integer termNo;
        /**
         * 本期应还总额
         */
        private Integer termAmount;
        /**
         * 本期应还本金
         */
        private Integer termPrincipal;
        /**
         * 本期应还利息
         */
        private Integer termInterest;
        /**
         * 本期应还本金罚息
         */
        private Integer termPrinPenalty;
        /**
         * 本期应还利息罚息
         */
        private Integer termInterPenalty;
        /**
         * 本期应还服务费
         */
        private Integer termFee;
        /**
         * 本期应还保险费用
         */
        private Integer termInsuranceAmount;
        /**
         * 本期应还担保费用
         */
        private Integer termGuaranteeAmount;
        /**
         * 本期应还担保咨询费用
         */
        private Integer termGuaranteeConsultAmount;
        /**
         * 本期优惠金额
         */
        private Integer termReductionAmount;
        /**
         * 应还款日期  格式：yyyyMMdd
         */
        private String shouldRepayDate;
        /**
         * 逾期天数
         */
        private Integer overdueDays;

    }
}
