package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 还款试算响应对象
 *
 * @author: wuqingwu
 * @create: 2025/02/10 15:23
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayTrialResp extends BaseResp {

    private static final long serialVersionUID = -3752928522502136471L;

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 还款试算请求流水号
     */
    private String channelRepayTrialSerial;
    /**
     * 还款总金额
     */
    private Integer repayAmount;
    /**
     * 还款本金
     */
    private Integer repayPrincipal;
    /**
     * 还款利息
     */
    private Integer repayInterest;
    /**
     * 还款担保费
     */
    private Integer repayGuaranteeFee;
    /**
     * 还款罚息
     */
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    private Integer repayPreFee;
    /**
     * 还款试算分期列表
     */
    private List<RepayTrialPlan> repayTrialPlanList;

    @Getter
    @Setter
    @ToString
    public static class RepayTrialPlan {
        /**
         * 期数，标识当前还款所属的期次。
         */
        private Integer stageNo;
        /**
         * 还款日，指定本期还款的截止日期。
         */
        private Long repaymentDate;
        /**
         * 总应还金额
         */
        private Integer amount;
        /**
         * 总应还本金，本期应偿还的本金金额。
         */
        private Integer principal;
        /**
         * 总应还利息，本期应偿还的利息金额。
         */
        private Integer interest;
        /**
         * 总应还担保费，本期应偿还的担保费用。
         */
        private Integer guaranteeFee;
        /**
         * 总应还罚息，因逾期还款产生的罚息金额。
         */
        private Integer pen;
        /**
         * 总应还提前结清手续费，若提前结清贷款需支付的手续费。
         */
        private Integer preFee;
        /**
         * 本次还款总金额
         */
        private Integer repayAmount;
        /**
         * 本次还款本金
         */
        private Integer repayPrincipal;
        /**
         * 本次还款利息
         */
        private Integer repayInterest;
        /**
         * 本次还款担保费
         */
        private Integer repayGuaranteeFee;
        /**
         * 本次还款罚息
         */
        private Integer repayPen;
        /**
         * 本次还款提前结清手续费
         */
        private Integer repayPreFee;
    }

}
