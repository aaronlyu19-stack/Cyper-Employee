package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 18:38
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanInfo implements Serializable {
    private static final long serialVersionUID = 1523062244348361635L;
    /**
     * 用户 ID
     * 引擎分配的合作方用户 ID
     */
    private String userId;

    /**
     * 申请单号
     * 智信引擎借款申请单号
     */
    private String loanApplyNo;

    /**
     * 合作方借款 流水
     * 合作方内部借款申请单号， 多用于问题排查
     */
    private String partnerLoanNo;

    /**
     * 提现产品
     * 合作方合作方内部产品线
     */
    private String productCode;

    /**
     * 提现金额
     */
    @Builder.Default
    private String loanAmt = "0.00";

    /**
     * 剩余本金
     */
    @Builder.Default
    private String loanBal = "0.00";

    /**
     * 期数
     */
    private String term;

    /**
     * 还款方式
     */
    private String repayMethod;

    /**
     * 提现时间
     * 格式： yyyyMMddHHmmss
     */
    private String loanTime;

    /**
     * 资金到账日期
     * yyyyMMdd
     */
    private String cashDate;

    /**
     * 起息日期
     * yyyyMMdd
     */
    private String instDate;

    /**
     * 贷款止期
     * yyyyMMdd
     */
    private String endDate;

    /**
     * 银行编号
     * 与对象bankCardInfo的枚举保持一致
     */
    private String bankCode;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 每月还款日
     */
    private String repayDay;

    /**
     * 逾期天数
     */
    private String overDueDays;

    /**
     * 借据状态
     * RP-还款中,OD-逾期中,FP-结清
     */
    private String status;

    /**
     * 借据更新时间
     * 格式： yyyyMMddHHmmss，
     * 借据有更新时，需保证比上一次返 回的时间更加新
     */
    private String statusTime;

    /**
     * 结清时间
     * 格式： yyyyMMddHHmmss
     * 若借据未结清，不填
     */
    private String settleTime;

    /**
     * 出借机构
     * 该笔借款对应出借机构名称
     * 接口借款成功 必填
     */
    private String lender;

    /**
     * 利率
     * 年化利率，浮点数，如利率为 5‰，则传 0.005，精度最大 6位,不传则为授信产品为准
     */
    private String yearRate;

    /**
     * 利率类型
     * 0 单利 1 复利,不传则为授信产品为准
     */
    private String rateType;
}
