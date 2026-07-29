package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 还款计划落库结果类
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 11:31
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanStoreResult implements IBaseResult {

    /**
     * 是否查询成功
     */
    private StatusEnum status;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 还款计划列表
     */
    private List<RepayPlan> plans;

    /**
     * 联合贷还款计划
     */
    private List<SubLoanReceiptBo> subLoanReceiptBoList;

    /**
     * 订单贷款状态（是否结清）
     */
    private Boolean settleUp;

    //是否理赔
    private Boolean isClaim;
    //理赔日期
    private Date claimDate;

    /**
     * 是否还款中
     * 00-还款处理已完成
     * 01-还款中
     */
    private String loanPaySts;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlan {

        /**
         * 联合贷用虚拟资金包
         */
        private String subAssetId;

        /**
         * 子借据号
         */
        private String subLoanReceiptNo;

        /**
         * 还款期号
         */
        private Integer stageNo;

        /**
         * 总期数
         */
        private Integer totalStage;

        /**
         * 还款日期
         */
        private Date repayDate;

        /**
         * 本金
         */
        private Integer principal;

        /**
         * 利息
         */
        private Integer interest;

        /**
         * 总金额
         */
        private Integer totalAmount;

        /**
         * 资方
         */
        private String fund;

        /**
         * 手续费
         */
        private Integer fee;

        /**
         * AMC资产管理费
         */
        private Integer amcServiceFee;

        /**
         * 借据号
         */
        private String loanNo;

        /**
         * 罚息
         */
        private Integer damageFee;

        /**
         * 应还违约金（提前结清）
         */
        private Integer breachEarlySettle;

        /**
         * 减免金额
         */
        private Integer reduAmount;

        /**
         * 计划还款违约金
         */
        private Integer overFee;

        /**
         * 当期实还总金额
         */
        private Integer paidAmount;

        /**
         * 当期剩余应还金额
         */
        private Integer remainAmount;

        /**
         * 当期的贷款状态
         */
        private BankPlanStatusEnum currentStatus;

        /**
         * 还款成功时间
         */
        private Date repaySuccessDate;

        /**
         * 应还的成分
         */
        private List<BankStagePlanBo.BalanceItem> components;

        /**
         * 已还的成分
         */
        private List<BankStagePlanBo.BalanceItem> realComponents;

        /**
         * 未还的成分
         */
        private List<BankStagePlanBo.BalanceItem> oweComponents;

        /**
         * 账单id
         */
        private String repayId;

        /**
         * 扩展字段, 存放一些其他的费用字段
         * shdPayPenalty：应还罚息
         * realPayPenalty：实还罚息
         * shdPayProcedureFee：应还服务费
         * realPayProcedureFee：实还服务费
         * realPayPrincipal：实还本金
         * realPayInterest：实还利息
         */
        private JSONObject extParam;

        /**
         * 担保费
         */
        private Integer warrantyFee;
    }

}
