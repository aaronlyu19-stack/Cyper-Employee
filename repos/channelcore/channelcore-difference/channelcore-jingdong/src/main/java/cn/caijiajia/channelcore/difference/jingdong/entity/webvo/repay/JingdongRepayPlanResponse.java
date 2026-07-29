package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayPlanResponse extends JingdongBizInfo {
    /**
    注1:应还总金额 = 应还总本金 + 应还总利息 + 应还总担保服务费 + 应还总罚息 + 应还总复息 + 应还总违约金 + 应还总担保费 + 应还总保险费
    注2:应还 – 实还 =0 则为还清
    */
    private static final long serialVersionUID = 66525254549886356L;

//    /** 业务处理编码*/
//    private String bizCode="00000";
//
//    /** 业务处理描述*/
//    private String bizMsg="成功";

    /**提现单号 */
    private String paymentNo;

    /**应还总金额 */
    private Integer repaymentTotalAmount;

    /**应还总本金 */
    private Integer principal;

    /**应还总利息 */
    private Integer interest;

    /**应还总担保服务费 */
    private Integer poundageAmount;

    /**应还总罚息 */
    private Integer punish;

    /**应还总保险费 */
    private Integer insuranceAmt;

    /**应还总担保费 */
    private Integer guaranteeAmt;

    /**实际还款总金额 */
    private Integer repaymentRealTotalAmount;

    /**是否可结清还款
     * 0否  1是 由资方决定本次 还款是否可结清 还款，默认不可以
     * */
    private String settleAvailable;

    /**还款计划 */
    private List<RepaymentPlan> repaymentPlanList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class RepaymentPlan{

        /**当期还款期数 */
        private String paymentPeriod;

        /**当期计息开始时 间 */
        private String interestStartTime;

        /**当期计息结束时 间 */
        private String interestEndTime;

        /**当期还款日期 */
        private String repaymentDate;

        /**当期应还总金额 */
        private Integer totalAmount;

        /**当期应还本金 */
        private Integer principalAmount;

        /**当期应还利息 */
        private Integer interestAmount;

        /**当期应还担保服 务费 */
        private Integer poundageAmount;

        /**当期应还罚息 */
        private Integer punishAmount;

        /**当期应还违约金 */
        private Integer liquidatedDamages;

        /**当期应还复息 */
        private Integer repeatInterest;

        /**当期应还保险费 */
        private Integer insuranceAmt;

        /**当期应还担保费 */
        private Integer guaranteeAmt;

        /**当期还款状态
         * INIT 未到还款日
         * OVERDUE 已逾期
         * PARTPAY 部分还款
         * PAID  已还款
         * */
        private String paymentStatus;

        /**当期实际还款时 间 */
        private String repaymentRealTime;

        /**当期实际还款总 金额 */
        private Integer repaymentRealAmount;

        /**当期实还本金 */
        private Integer principalRealAmount;

        /**当期实还利息 */
        private Integer interestRealAmount;

        /**当期实还担保服 务费 */
        private Integer poundageRealAmount;

        /**当期实还违约金 */
        private Integer realLiquidatedDamages;

        /**当期实还罚息 */
        private Integer punishRealAmount;

        /**当期实还复息 */
        private Integer realRepeatInterest;

        /**当期实还保险费 */
        private Integer realInsuranceAmt;

        /**当期实还担保费 */
        private Integer realGuaranteeAmt;

        /**逾期天数 */
        private Integer overdueDays;

        /**是否可还款
         * 0 否 当期不可还款
         * 1 是 当期可还款
         *
         * */
        private String repaymentAvailable;

        /**逾期减免总金额 */
        private Integer overdueReduceAmount;

        /**减免科目列表 */
        private List<ReduceSubject> reduceSubjectList;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class ReduceSubject{

        /**减免类型
         * OVERDUE_REDUCE 催收减免
         * MAKETING_REDUCE 营销减免
         * */
        private String reduceType;

        /**科目类型
         * PRINCIPAL 本金
         * INTEREST 利息
         * PUNISH_AMOUNT 罚息
         * REPEAT_INTEREST 复息
         * POUNDAGE 担保服务费
         * LIQUIDATED_DAMAGES 违约金
         * */
        private String subjectType;

        /**金额 */
        private String amount;
    }


}
