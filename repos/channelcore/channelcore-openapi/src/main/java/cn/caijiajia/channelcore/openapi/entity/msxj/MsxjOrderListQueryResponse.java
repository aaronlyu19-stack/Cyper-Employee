package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 借据列表信息查询
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MsxjOrderListQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -1937120806862890041L;

    //借据欠款信息列表
    private List<LoanInfo> loanInfoList;


    /**
     * 借据欠款信息
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanInfo implements Serializable {
        private static final long serialVersionUID = 3759038721887886436L;
        //提现流水号
        private String loanNo;
        //申请单号
        private String applyNo;
        //分期总本金
        private BigDecimal totalCapital;
        //分期总期数
        private Integer loanTerm;
        /**还款日
         * yyyy-MM-dd  借据未逾期，取该笔借据正常的还款日；借据已逾期，取该笔借据最开始逾期时间
         */
        private String repayDate;
        //逾期天数
        private Integer overDueDays;
        /**
         * 当前期数
         * 最开始需要还款，但未还款的那个还款期数
         * 例：分期12期，1期已还，2期逾期未还，3期已出未还，当前期次传2，还款日期传2期的还款日期。
         * 如已结清，则传当前结清所在期次；
         * 特殊情况： 如刚放款没有已出的传1，或已出的都已还，则传最近一期未出的期次
         */
        private String currTerm;
        /**当前总金额
         * 借据已出账，所有已出账单欠款  借据未出账，当期总应还金额必传
         */
        private BigDecimal totalAmount;
        //资方提现流水
        private String partnerLoanNo;
        /**
         * 是否可以还款
         * Y 可以还款，N不可以还款
         */
        private String repayPermission;
        //展示机构名称
        private String organizationName;
        //收款银行卡号
        private String bankCardNo;
        //收款银行卡号后四位
        private String bankNoSuffix;
        //银行名称
        private String bankName;
        /**
         * 提现时间
         * yyyy-MM-dd HH:mm:ss
         */
        private String loanTime;
        /**
         * 还款处理中
         * Y 处理中，N 非处理中
         */
        private String repayProcess;
        //还款处理中的订单金额
        private String repayProcessAmt;
        //还款处理中的还款流水号
        private String repayNo;
        //品牌名称-天矶配置前端展示需要
        private String brandName;

        private String assetBank;

    }
}
