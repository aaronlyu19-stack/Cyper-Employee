package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.*;

import lombok.Getter;
import lombok.Setter;


import java.util.Date;
import java.util.List;

/**
 * Created by heshuyuan on 17/4/19.
 */
@Setter
@Getter

public class TradeMsgDto {
    private String uid;
    //如果成功金额是0，则是失败，successAmount=totalAmount则是全部成功
    private TransType transType;

    private String cardNo;
    private String cardBank;
    private Integer successAmount;
    private Integer totalAmount;

    private Date transDate;
    private List<RepayDetail> repayDetailList;
    private String transLogId;
    private String incomeSerial;
    private String bank;

    //仅有在放款交易的时候有值
    private String stageOrderNo;
    private String cusOrderId;
    private PayBusinessTypeEnum lendBusinessType;
    private String accountNo;
    private String product;

    //仅在还款交易的时候有值
    private DeductTypeEnum deductType;
    private String payType;

    //如果是true，需要（loanproduct和bankgateway）忽略这个消息
    private Boolean msgIgnored;

    private Integer lendCountByType;

    /*
     * 未结清的最大逾期天数
     */
    private Integer exceedDay;

    /**
     * 真实还款入账总金额
     */
    private int realTotalRepayAmount;

    @Setter
    @Getter
    public static class RepayDetail {
        private String stageOrderNo;
        private Integer stage;
        private Integer totalStage;
        private PayBusinessTypeEnum orderBusinessType;
        private RepayStatusEnum repayStatus;
        private Integer amount;
        private String accountNo;
        private String product;
        private String bank;
        private LockPlanLogBo lockPlanLog;
        private String incomeSerial;

        private Date repaymentDate;

        private String uid;

        private String stagePlanNo;

        /**
         * 本次还款入账成分
         */
        private List<ComponentsEnum> repayComponents;
        /**
         * 分期本次应还金额
         */
        private Integer repayAmount;
        /**
         * 分期总应还金额
         */
        private Integer leftAmount;
        /**
         * 实际还款总金额
         */
        private Integer realRepayAmount;
        /**
         * 还款本金
         */
        private Integer principle;
        /**
         * 还款手续费
         */
        private Integer fee;
        /**
         * 还款担保费
         */
        private Integer warrantyFee;
        /**
         * 还款滞纳金
         */
        private Integer lateFee;
        /**
         * 还款罚息
         */
        private Integer interest;
        /**
         * 还款服务费
         */
        private Integer merchantFee;
        /**
         * 还款提前结清手续费
         */
        private Integer prepaymentFee;
        /**
         * 还款提现手续费
         */
        private Integer withdrawCashFee;
    }
}
