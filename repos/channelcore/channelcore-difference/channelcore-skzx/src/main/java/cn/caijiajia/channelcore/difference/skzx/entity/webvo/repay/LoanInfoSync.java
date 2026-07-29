package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 15:57
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanInfoSync implements Serializable {
    private static final long serialVersionUID = 2528667864663608246L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    private String userId;

    /**
     * 申请单号
     * 智信引擎还款申请单号
     */
    private String loanApplyNo;

    /**
     * 合作方借款流水
     * 合作方内部借款申请单号，多用于问题排查
     */
    private String partnerLoanNo;

    /**
     * 提现产品
     * 合作方提供,用于区分合作方内部产品线
     */
    private String productCode;


    /**
     * 剩余本金
     */
    private String loanBal;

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
     * 代偿类型
     * 借据发生代偿时必填
     * NCP-未代偿
     * ECP-提前代偿
     * OCP-逾期代偿
     * TCP-按期代偿
     */
    private String compensateType;

    /**
     * 代偿日期
     * 借据发生代偿时必填
     * 格式： yyyyMMddHHmmss
     */
    private String compensateDate;

    /**
     * 更新时间
     * 格式： yyyyMMddHHmmss，借据有更 新时，需保证比上一次返回的时间 更加新
     */
    private String statusTime;

    /**
     * 结清时间
     * 格式： yyyyMMddHHmmss
     * 若借据未结清，不填
     */
    private String settleTime;

}
