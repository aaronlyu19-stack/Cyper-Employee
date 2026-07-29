package cn.caijiajia.fundcore.bo.filetransform;

import lombok.Data;

/**
 * 同步对客还款计划对象
 */
@Data
public class SyncHbRepayPlanBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 产品编码
     */
    private String productCode;

    /**
     * 总期数
     */
    private String totalStage;

    /**
     * 总本金
     */
    private String totalPrincipal;

    /**
     * 起息日
     */
    private String interestDate;

    /**
     * 期数
     */
    private String stage;

    /**
     * 应还款日
     */
    private String repayDate;

    /**
     * 应还本金
     */
    private String duePrincipal;

    /**
     * 应还利息
     */
    private String dueInterest;

    /**
     * 应还担保费
     */
    private String dueWarrantyFee;

    /**
     * 应还提前结清手续费
     */
    private String dueEarlyClearFee;

    /**
     * 应还罚息
     */
    private String duePenaltyInterest;

    /**
     * 应还滞纳金
     */
    private String dueLateFee;

    /**
     * 已还本金
     */
    private String repaidPrincipal;

    /**
     * 已还利息
     */
    private String repaidInterest;

    /**
     * 已还担保费
     */
    private String repaidWarrantyFee;

    /**
     * 已还提前结清手续费
     */
    private String repaidEarlyClearFee;

    /**
     * 已还罚息
     */
    private String repaidPenaltyInterest;

    /**
     * 已还滞纳金
     */
    private String repaidLateFee;

    /**
     * 分期是否结清
     */
    private String stageAlreadyClear;

    /**
     * 分期结清日期
     */
    private String stageClearDate;

    /**
     * 订单是否提前结清
     */
    private String orderAlreadyClear;

    /**
     * 提前结清对应期数
     */
    private String earlyStages;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 还款计划是否变更
     */
    private String repayPlanIsModify;

}
