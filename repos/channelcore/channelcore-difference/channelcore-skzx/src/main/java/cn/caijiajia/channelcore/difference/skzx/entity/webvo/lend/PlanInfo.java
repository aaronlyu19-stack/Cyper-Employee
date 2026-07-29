package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:35
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanInfo implements Serializable {
    private static final long serialVersionUID = 2985281225331471560L;
    /**
     * 计划号
     * 合作方若无，以请求号拼接期 数，如${partnerLoanNo}_1
     */
    private String planNo;

    /**
     * 期数
     * 从 1 开始
     */
    private String term;

    /**
     * 起息日期
     * yyyyMMdd，试算若没有，填当前 日期
     */
    private String startDate;

    /**
     * 到期日期
     * yyyyMMdd，必需晚于起算日期
     */
    private String dueDate;

    /**
     * 还款计划状态
     * 0-正常期,1-逾期,2-本期结清
     */
    private String planStatus;

    /**
     * 应还本金
     */
    @Builder.Default
    private String prinAmt = "0.00";

    /**
     * 应还利息
     * 如有优惠减免金额，该字段为 减免后的金额
     */
    @Builder.Default
    private String intAmt = "0.00";

    /**
     * 应还罚息
     */
    @Builder.Default
    private String ointAmt = "0.00";

    /**
     * 应还手续费
     */
    @Builder.Default
    private String feeAmt = "0.00";

    /**
     * 应还违约金
     */
    @Builder.Default
    private String lateFeeAmt = "0.00";

    /**
     * 其他应还
     */
    @Builder.Default
    private String otherAmt = "0.00";

    /**
     * 担保费
     */
    @Builder.Default
    private String guaranteeAmt = "0.00";

    /**
     * 咨询费(担保)
     */
    @Builder.Default
    private String adviceAmt = "0.00";

    /**
     * 保险费
     */
    @Builder.Default
    private String insureAmt = "0.00";

    /**
     * 优惠减免金额
     */
    @Builder.Default
    private String deductAmt = "0.00";

    /**
     * 实还本金
     */
    @Builder.Default
    private String actPrinAmt = "0.00";

    /**
     * 实还利息
     */
    @Builder.Default
    private String actIntAmt = "0.00";

    /**
     * 实还罚息
     */
    @Builder.Default
    private String actOintAmt = "0.00";

    /**
     * 实还手续费
     */
    @Builder.Default
    private String actFeeAmt = "0.00";

    /**
     * 实还违约金
     */
    @Builder.Default
    private String actLateFeeAmt = "0.00";

    /**
     * 其他实还
     */
    @Builder.Default
    private String actOtherAmt = "0.00";

    /**
     * 实还担保费
     */
    @Builder.Default
    private String actGuaranteeAmt = "0.00";

    /**
     * 实还咨询费
     */
    @Builder.Default
    private String actAdviceAmt = "0.00";

    /**
     * 实还保险费
     */
    @Builder.Default
    private String actInsureAmt = "0.00";

    /**
     * 实还优惠减免 金额
     */
    @Builder.Default
    private String actDeductAmt = "0.00";

    /**
     * 宽限日期
     * yyyyMMdd 若没有，同到到期日
     */
    private String graceDate;

    /**
     * 结清日期
     * 格式： yyyyMMddHHmmss
     * 若未结清，为空
     */
    private String settleTime;
}
