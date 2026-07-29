package cn.caijiajia.repayengineapi.integration.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 还款试算结果
 * @author: wuqingwu
 * @create: 2024/09/25 14:25
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialRespBo {

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 是否为联合贷
     * Y/N
     */
    private String jointLoan;
    /**
     * 总还款金额
     */
    private Integer repayAmount;

    private List<StagePlanTrialResult> stagePlanTrialResultList;

    private List<SubOrderResult> subOrderResultList;


    /**
     * 分期明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanTrialResult {

        private String stageOrderNo;

        private String stagePlanNo;

        private Integer stageNo;

        private Integer repayAmount;

        private List<PlanComponentInfo> planComponentList;

        /**
         * 还款场景
         *
         * 提前结清（EARLY_SETTLE）
         * 逾期还款（OVERDYE_REPAY）
         * 到期还款（DUE_REPAY）
         * 提前还款（EARLY_REPAY）
         * 未来期还款（AFTER_EARLY_REPAY）
         */
        private String repayScene;

        /**
         * 回灌类型, NORMAL-常规,ALL_RECHARGE-全回灌,PF_RECHARGE-本息回灌
         */
        private String rechargeType;

    }

    /**
     * 子订单明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubOrderResult {

        /**
         * 子订单编号
         */
        private String subOrderNo;

        /**
         * 子订单资金包
         */
        private String subAssetId;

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
