package cn.caijiajia.fundcore.bo.repay.bank;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author : majunchi
 * create at:  2022/11/9  10:12 上午
 * @description: 浦发还款通知上下文
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SpdBankRepayPlanSyncBo {

    /**
     * 放款请求流水号
     */
    private String loanReqNo;

    /**
     * 借据号
     */
    private String receiptNo;

    /**
     * 还款计划成分项
     */
    private List<RepayPlanItem> receiptList;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayPlanItem {

        /** 期次 */
        private String term;
        /** 应还总金额*/
        private String dueRpyTotalAmt;
        /** 应还日*/
        private String dueRpyDate;
        /** 应还本金*/
        private String dueRpyPrincipal;
        /** 应还利息*/
        private String dueRpyInterest;
        /** 应还本金罚息*/
        private String dueRpyPrinPenalInterest;
        /** 应还利息罚息*/
        private String dueRpyInterPenalInterest;
        /** 应还其它费用*/
        private String dueRpyOtherAmt;
        /** 应还担保费*/
        private String dueRpyGuaranteeFee;
        /** 应还担保费罚费*/
        private String dueRpyGuaranteePenalFee;
        /** 实还日*/
        private String rpyDate;
        /** 实还总金额*/
        private String rpyTotalAmt;
        /** 实还本金*/
        private String rpyPrincipal;
        /** 实还利息*/
        private String rpyInterest;
        /** 实还本金罚息*/
        private String rpyPrinPenalInterest;
        /** 实还利息罚息*/
        private String rpyInterPenalInterest;
        /** 实还其它费用*/
        private String rpyOtherAmt;
        /** 实还担保费*/
        private String rpyGuaranteeFee;
        /** 实还担保费罚费*/
        private String rpyGuaranteePenalFee;
        /** 剩余总金额*/
        private String remainTotalAmt;
        /** 剩余本金*/
        private String remainPrincipal;
        /** 剩余利息*/
        private String remainInterest;
        /** 剩余本金罚息*/
        private String remainPrinPenalInterest;
        /** 剩余利息罚息*/
        private String remainInterPenalInterest;
        /** 剩余其他费用*/
        private String remainOtherAmt;
        /** 剩余担保费*/
        private String remainGuaranteeFee;
        /** 剩余担保费罚费*/
        private String remainGuaranteePenalFee;
        /** 期次状态*/
        private String termStatus;

    }
}
