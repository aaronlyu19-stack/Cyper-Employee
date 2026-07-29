package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.lang.Integer;
import java.util.List;

/**
 * 还款入账
 *
 * @author wuxiaoxing
 * @date 2024/6/13 15:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MsxjRepayAccountResponse implements Serializable {
    private static final long serialVersionUID = 6348338008802084926L;
    /**
     * 支付流水号（与支付通道之间的流水号,有则必填）
     */
    private String paymentSerialNo;
    /**
     * 提现流水号。指定借据还款和借据提前结清必传
     */
    private String loanNo;
    /**
     * 还款方式
     * 001 主动还款;002 批扣;003 单笔划扣;004 豁免;005 线下还款;999其他;
     */
    private String repayMode;
    /**
     * 资金方申请编号
     */
    private String partnerApplyNo;
    /**
     * 银行卡名称(银行中文简称)
     */
    private String bankName;
    /**
     * 还款总本金
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalCapital;
    /**
     * 其他费项
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalOtherFee;
    /**
     * 扣款卡号
     */
    private String cardNo;
    /**
     * 还款类型。001 合同级还款  002 指定借据还款  003 借据提前结清
     */
    private String repayType;
    /**
     * 还款流水号(我司还款必传)
     */
    private String repayNo;
    /**
     * 还款总利息
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalInterest;
    /**
     * 入账时间戳(毫秒级时间戳)
     */
    private String entryTimestamp;
    /**
     * 还款结清手续费
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalSettleFee;
    /**
     * 渠道编码
     */
    private String cooperatorId;
    /**
     * 是否逾期还款
     * 1逾期0非预期
     */
    private Integer isOverduePay;
    /**
     * 总抵扣额
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer deductTotalAmt;
    /**
     * 还款保费
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalInsuranceFee;
    /**
     * 银行code
     */
    private String bankCode;
    /**
     * 资方还款流水号
     */
    private String partnerRepayNo;
    /**
     * 还款服务费
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalServiceFee;
    /**
     * 还款总罚息
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalPenaltyInt;
    /**
     * 还款时间 yyyy-MM-dd HH:mm:ss
     */
    private String repayTime;
    /**
     * 扣款卡类型.001银行卡,002 支付宝,003 微信
     */
    private String cardType;
    /**
     * 现金还款金额
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayMoneyAmt;
    /**
     * 借据还款明细
     */
    private List<RepayLoan> repayLoanList;
    /**
     * 产品编码
     */
    private String productCode;
    /**
     * 是否全额还.1全额还0部分还.
     * 全额还判断：针对借据还款，全额还依据借据欠款判断。针对合同还款，全额还依据所有借据欠款判断
     */
    private Integer isFullRepay;
    /**
     * 传入的申请单号
     */
    private String applyNo;
    /**
     * 资方提现流水。指定借据还款和借据提前结清必传
     */
    private String partnerLoanNo;
    /**
     * 用户标识
     */
    private String uniqueId;
    /**
     * 还款手续费（提现手续费）
     */
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayTotalCashFee;

    /**
     * 借据还款明细
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayLoan implements Serializable {
        private static final long serialVersionUID = 5642973569776302679L;
        /**
         * 提现流水号。指定借据还款和借据提前结清必传
         */
        private String loanNo;
        /**
         * 资方提现流水。指定借据还款和借据提前结清必传
         */
        private String partnerLoanNo;
        /**
         * 借据还款额
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayAmt;
        /**
         * 是否全额还。1全额还0部分还。
         * 全额还判断：针对借据还款，全额还依据借据欠款判断。针对合同还款，全额还依据所有借据欠款判断
         */
        private Integer isFullRepay;
        /**
         * 借据欠款是否结清
         * 1已结清 0未结清(已出欠款是否结清)
         */
        private Integer loanClearFlag;
        /**
         * 借据当前期次
         * 当前用户还款/结清时，所处的期数是第几期
         */
        private Integer loanCurrTerm;
        /**
         * 期还信息
         */
        private List<RepayTerm> repayTermList;
        /**
         * 还款计划
         */
        private List<RepaymentPlan> repayPlan;

    }

    /**
     * 期还信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayTerm implements Serializable {
        private static final long serialVersionUID = 8522440566639710528L;
        /**
         * 期次
         * 当前用户还款/结清时，所处的期数是第几期
         */
        private Integer term;
        /**
         * 本期还款抵扣额
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermAmt;
        /**
         * 本期还款抵扣本金
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermCapital;
        /**
         * 本期还款抵扣利息
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermInterest;
        /**
         * 本期还款抵扣服务费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermServiceFee;
        /**
         * 本期还款抵扣手续费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermCashFee;
        /**
         * 本期还款抵扣结清手续费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermSettleFee;
        /**
         * 本期还款抵扣保费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermInsuranceFee;
        /**
         * 本期还款抵扣罚息
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermPenaltyInt;
        /**
         * 本期还款抵扣其他费项
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayTermOtherFee;
        /**
         * 是否全额还. 1全额还0部分还,依据本期应还判断
         */
        private Integer isFullRepay;
        /**
         * 借据欠款是否结清.1已结清 0未结清
         */
        private Integer clearFlag;
        /**
         * 借据是否逾期.1已逾期 0未逾期
         */
        private Integer overdueFlag;

    }

    /**
     * 还款计划
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepaymentPlan implements Serializable {
        private static final long serialVersionUID = -8100758295462786923L;
        /**
         * 当前状态
         */
        private String status;
        /**
         * 剩余应还
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainTotalAmt;
        /**
         * 当期应还剩余本金
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainCapital;
        /**
         * 剩余应还利息
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainInterest;
        /**
         * 剩余应还服务费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainServiceFee;
        /**
         * 剩余应还提现手续费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainCashFee;
        /**
         * 剩余应还保费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainInsuranceFee;
        /**
         * 剩余其他费用
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainOtherFee;
        /**
         * 剩余罚息
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainPenaltyInt;
        /**
         * 提前结清手续费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer settleFee;
        /**
         * 总罚息
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer repayPenaltyInt;
        /**
         * 剩余提前结清手续费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainSettleFee;
        /**
         * 当前期数
         */
        private Integer term;
        /**
         * 当期开始计息时间 yyyyMMdd
         */
        private String startDate;
        /**
         * 当期截止计息时间 yyyyMMdd
         */
        private String endDate;
        /**
         * 当期还款日
         */
        private String payDate;
        /**
         * 当期总还款额
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termTotalAmt;
        /**
         * 当期本金
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termCapital;
        /**
         * 当期利息
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termInterest;
        /**
         * 当期服务费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termServiceFee;
        /**
         * 当期手续费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termCashFee;
        /**
         * 当期保费
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termInsuranceFee;
        /**
         * 当期其他费用
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer termOtherFee;
        /**
         * 逾期天数.非逾期：0逾期>0
         */
        private Integer dpd;
        /**
         * 结清日期
         */
        private String clearDate;
        /**
         * 账单日
         */
        private String stmtDate;
        /**
         * 宽限日
         */
        private String graceDate;

    }
}
