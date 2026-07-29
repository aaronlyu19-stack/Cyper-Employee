package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.constant.RepayTxnModel;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/12/16 21:04
 **/
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单详情列表")
public class OrderRepayTrial {


    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "总期数")
    private Integer totalStage;

    @ApiModelProperty(value = "所属资方")
    private String assetBank;

    @ApiModelProperty(value = "所属资产包")
    private String assetId;

    @ApiModelProperty(value = "资金标签")
    private String fundTag;

    @ApiModelProperty(value = "还款模式")
    private RepayTxnModel repayTxnModel;

    @ApiModelProperty(value = "回灌类型,NORMAL-常规,ALL_RECHARGE-全回灌,PF_RECHARGE-本息回灌")
    private String rechargeType;

    @ApiModelProperty("订单是否提前结清标志")
    private EarlySettleTypeEnum earlySettleTypeEnum;

    @ApiModelProperty("试算前订单总应还金额")
    private Integer orderLeftAmount;

    @ApiModelProperty("试算后订单本次还款金额")
    private Integer orderRepayAmount;

    @ApiModelProperty("试算后订单本次优惠返现金额")
    private Integer orderRebateAmount;

    @ApiModelProperty("试算后订单本次结清应返现金额")
    private Integer orderRefundAmount;


    @ApiModelProperty("实还总本金")
    private Integer realTotPrincipal;

    @ApiModelProperty("实还总利息")
    private Integer realTotFee;

    @ApiModelProperty("实还总担保费")
    private Integer realTotWarrantyFee;

    @ApiModelProperty("实还总提前结清手续费")
    private Integer realTotEarlySettleFee;

    @ApiModelProperty("实还总滞纳金")
    private Integer realTotLateFee;

    @ApiModelProperty("实还总罚息")
    private Integer realTotInterest;

    @ApiModelProperty("实还总资产管理咨询费")
    private Integer realTotAmcFee;

    @ApiModelProperty("实还总服务费")
    private Integer realTotMerchantFee;

    @ApiModelProperty("实还总复利")
    private Integer realTotCompoundInterest;

    @ApiModelProperty("优惠券调减总金额")
    private Integer realTotCouponDownAmt;

    /**
     * 助贷平台方，数禾、数极
     */
    @ApiModelProperty(value = "助贷平台方")
    private String loanSubject;

    @ApiModelProperty("应还分期明细")
    private List<StageRepayTrial> planRepayTrialList;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("分期维度试算结果")
    public static class StageRepayTrial {

        @ApiModelProperty(value = "订单号")
        private String stageOrderNo;

        @ApiModelProperty(value = "分期号")
        private String stagePlanNo;

        @ApiModelProperty("期数")
        private Integer stageNo;

        @ApiModelProperty("应还款日期")
        private Date pmtDueDate;

        @ApiModelProperty("账期号")
        private String billNo;

        @ApiModelProperty("是否全额结清")
        private Boolean planAllPayOff;

        @ApiModelProperty("试算前分期总待还金额(即分期leftAmount)")
        private Integer totalLeftAmount;

        @ApiModelProperty("试算后本次分期应还总金额")
        private Integer planRepayAmount;

        @ApiModelProperty("试算后本次分期应还各成分明细 ,用于代替原来接口中各固化的成分金额")
        private List<RepayComponentInfo> repayComponentInfo;
        @ApiModelProperty("试算后本次分期应还各子成分明细")
        private List<RepaySubComponentInfo> subRepayComponentInfo;

        @ApiModelProperty("试算后本次分期应还本息")
        private Integer principal;

        @ApiModelProperty("试算后本次分期应还手续费")
        private Integer fee;

        @ApiModelProperty("试算后本次分期应还保费")
        private Integer warrantyFee;

        @ApiModelProperty("试算后本次分期应还滞纳金")
        private Integer lateFee;

        @ApiModelProperty("试算后本次分期应还罚息")
        private Integer interest;

        @ApiModelProperty("试算后本次分期应还提前结清手续费")
        private Integer earlySettleFee;

        @ApiModelProperty("试算后本次分期应还资产管理咨询费")
        private Integer amcFee;

        @ApiModelProperty("试算后剩余应还总额")
        private Integer postTotalAmount;

        @ApiModelProperty("试算后剩余应还本金")
        private Integer postPrincipal;

        @ApiModelProperty("试算后剩余应还手续费")
        private Integer postFee;

        @ApiModelProperty("试算后剩余应还保费")
        private Integer postWarrantyFee;

        @ApiModelProperty("试算后剩余应还滞纳金")
        private Integer postLateFee;

        @ApiModelProperty("试算后剩余应还罚息")
        private Integer postInterest;

        @ApiModelProperty("试算后剩余应还提前结清手续费")
        private Integer postEarlySettleFee;

        @ApiModelProperty("试算后剩余应还资产管理咨询费")
        private Integer postAmcFee;

        @ApiModelProperty("试算后本次分期应还复利")
        @Deprecated
        private Integer compoundInterest;

        @ApiModelProperty("试算后优惠券调减金额")
        private Integer repayCouponDownAmt;

        /**
         * 还款场景，枚举
         *
         * 提前结清（EARLY_SETTLE）
         * 逾期还款（OVERDYE_REPAY）
         * 到期还款（DUE_REPAY）
         * 提前还款（EARLY_REPAY）
         * 未来期还款（AFTER_EARLY_REPAY）
         */
        @ApiModelProperty(value = "还款场景")
        private String repayScene;
        @ApiModelProperty(value = "回灌类型,NORMAL-常规,ALL_RECHARGE-全回灌,PF_RECHARGE-本息回灌")
        private String rechargeType;

    }
}
