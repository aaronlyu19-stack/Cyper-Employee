package cn.caijiajia.fundcore.bo.repay.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : majunchi
 * create at:  2022/11/9  10:12 上午
 * @description: 浦发还款通知上下文
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SpdBankRepayNotifyBo {

    /**
     * 还款请求流水号
     */
    private String rpyReqNo;

    /**
     * 放款请求流水号
     */
    private String loanReqNo;

    /**
     * 借据号
     */
    private String receiptNo;

    /**
     * 还款流水号
     */
    private String rpyChannelNo;

    /**
     * 还款渠道
     */
    private String rpyChannel;

    /**
     * 还款类型
     */
    private String rpyType;

    /**
     * 期次
     */
    private String term;

    /**
     * 实还对客总金额
     */
    private String rpyCustTotalAmt;

    /**
     * 实还对客本金
     */
    private String rpyCustPrincipal;

    /**
     * 实还对客利息
     */
    private String rpyCustInterest;

    /**
     * 实还对客本金罚息
     */
    private String rpyCustPrinPenalInterest;

    /**
     * 实还对客利息罚息
     */
    private String rpyCustInterPenalInterest;

    /**
     * 实还对客其他费用
     */
    private String rpyCustOtherAmt;

    /**
     * 实还对客担保费
     */
    private String rpyCustGuaranteeFee;

    /**
     * 实还对客担保费罚费
     */
    private String rpyCustGuaranteePenalFee;

    /**
     * 实还对客减免金额
     */
    private String rpyCustReductAmt;

    /**
     * 实还资金方总金额
     */
    private String rpyTotalAmt;

    /**
     * 实还资金方本金
     */
    private String rpyPrincipal;

    /**
     * 实还资金方利息
     */
    private String rpyInterest;

    /**
     * 实还资金方本金罚息
     */
    private String rpyPrinPenalInterest;

    /**
     * 实还资金方利息罚息
     */
    private String rpyInterPenalInterest;
    /**
     * 实还资金方其它费用
     */
    private String rpyOtherAmt;

    /**
     * 还款日期
     */
    private String rpyPostDate;
}
