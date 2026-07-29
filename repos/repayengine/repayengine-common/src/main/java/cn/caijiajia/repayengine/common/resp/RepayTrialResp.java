package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.WelfareType;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lujie
 * @desc 还款试算接口响应报文，支持账期制和分期制,支持还款优惠券
 * @date 2019-08-19 18:28:05
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款试算结果")
public class RepayTrialResp implements ILogExtend {

    @ApiModelProperty(value = "用户id", required = true)
    private String uid;

    @ApiModelProperty(value = "请求方流⽔号", required = true)
    private String bizSerial;

    @ApiModelProperty("总待还金额")
    private Integer totalAmount;

    @ApiModelProperty("本次总应还金额")
    private Integer repayAmount;

    @ApiModelProperty("本次总优惠返现金额")
    private Integer rebateAmount;

    @ApiModelProperty("本次总结清返现金额")
    private Integer refundAmount;



    @ApiModelProperty("实还总本金")
    private Integer repayTotPrincipal;

    @ApiModelProperty("实还总利息")
    private Integer repayTotFee;

    @ApiModelProperty("实还总担保费")
    private Integer repayTotWarrantyFee;

    @ApiModelProperty("实还总提前结清手续费")
    private Integer repayTotEarlySettleFee;

    @ApiModelProperty("实还总滞纳金")
    private Integer repayTotLateFee;

    @ApiModelProperty("实还总罚息")
    private Integer repayTotInterest;

    @ApiModelProperty("实还总资产管理咨询费")
    private Integer repayTotAmcFee;

    @ApiModelProperty("实还总服务费")
    private Integer repayTotMerchantFee;

    @ApiModelProperty("实还总复利")
    private Integer repayTotCompoundInterest;



    @Deprecated
    @ApiModelProperty("原始总本金")
    private Integer originTotalPrincipal;

    @Deprecated
    @ApiModelProperty("原始总利息")
    private Integer originTotalFee;

    @Deprecated
    @ApiModelProperty("原始总担保费")
    private Integer originTotalWarrantyFee;

    @Deprecated
    @ApiModelProperty("原始总滞纳金")
    private Integer originTotalLateFee;

    @Deprecated
    @ApiModelProperty("原始总罚息")
    private Integer originTotalInterest;

    @Deprecated
    @ApiModelProperty("原始总提前结清手续费")
    private Integer originTotalEarlySettleFee;

    @ApiModelProperty("支付方式组合（优惠券、溢缴款等）")
    private List<List<PaymentType>> paymentTypeList;

    @ApiModelProperty("优惠券信息")
    private List<CouponVerifyResp.CouponVerify> couponVerifyList;



    @ApiModelProperty("应还分期明细")
    private List<RepayTrialResp.StageRepayTrial> planRepayTrialList;
    @ApiModelProperty("应还订单详情")
    private List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList;


    @Deprecated
    @ApiModelProperty("资方提供的应还分期明细，设计缺陷，仅内部使用，调用方不要使用")
    private List<StagePlanRepayComponent> stagePlanInfoByDockingList;

    @Deprecated
    @ApiModelProperty("分期维度还款成分信息，设计缺陷，仅内部使用，调用方不要使用")
    private List<StagePlanRepayComponent> stagePlanRepayComponentList;

    @Deprecated
    @ApiModelProperty("按照bank-assetId拆分完整的还款明细，设计缺陷，仅内部使用，调用方不要使用")
    private Map<String, RepayTrialPlanListComponentVo> repayTrialPlanListComponentMap;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("paymentTypeListSize", CollectionUtils.isEmpty(paymentTypeList) ? 0 : paymentTypeList.size());
        map.put("orderRepayTrialListSize", CollectionUtils.isEmpty(orderRepayTrialList) ? 0 : orderRepayTrialList.size());
        return map;
    }


    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("订单详情列表")
    public static class OrderRepayTrial {

        @ApiModelProperty(value = "订单号")
        private String stageOrderNo;

        @ApiModelProperty("订单是否提前结清标志")
        private Boolean earlySettle;

        @ApiModelProperty("试算后订单本次结清应返现金额")
        private Integer orderRefundAmount;

        @Deprecated
        @ApiModelProperty("分期总数，目前仅在特定流程中实现，仅内部使用")
        private Integer totalStage;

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


        @Deprecated
        @ApiModelProperty(value = "资方试算 当前订单提前结清金，仅内部使用，试算V1透传")
        private Integer bankEarlySettleAmount;

        @Deprecated
        @ApiModelProperty("提前结清计算规则，仅内部使用，试算V1透传")
        private String earlySettleFeeRule;

        @Deprecated
        @ApiModelProperty("资方提前结清收取金额明细，仅内部使用")
        private RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo;

        @Deprecated
        @ApiModelProperty("还款试算结果 By 订单，仅内部使用，保存透传")
        private RepayTrialConfigsV2 repayTrialConfig;

        /**
         * 注：针对一次还款行为是否希望结清指定分期，由于试算是整体行为，故对分期结清的判断应放在借款订单层级
         */
        @Deprecated
        @ApiModelProperty("试算后该分期是否结清，仅内部使用")
        private Boolean planSettle;

        @Deprecated
        @ApiModelProperty("订单逾期状态，目前仅在特定流程中实现，仅内部使用")
        private String orderExceedStatus;

        @Deprecated
        @ApiModelProperty("资方还款成分，目前仅大地保险使用，仅内部使用")
        private Map<ComponentsEnum, Integer> bankComponents;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("组合支付方式列表")
    @Deprecated
    public static class PaymentType {

        @ApiModelProperty(value = "支付类型名称（优惠券、溢缴款等）")
        private PayType payType;

        @Deprecated
        @ApiModelProperty(value = "支付类型总金额,同 paymentAmount ,拼写错误，建议不要使用")
        private Integer payemntAmount;

        @ApiModelProperty(value = "支付类型总金额")
        private Integer paymentAmount;

        @ApiModelProperty("支付类型ID:如优惠券 ID，溢缴款账户号等")
        private String paymentId;
    }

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

        @ApiModelProperty("分期总待还金额(即分期leftAmount)")
        private Integer totalAmount;

        @ApiModelProperty("原始本金")
        private Integer originPrincipal;

        @ApiModelProperty("原始手续费")
        private Integer originFee;

        @ApiModelProperty("原始保费")
        private Integer originWarrantyFee;

        @ApiModelProperty("原始滞纳金")
        private Integer originLateFee;

        @ApiModelProperty("原始罚息")
        private Integer originInterest;

        @ApiModelProperty("原始提前结清手续费")
        private Integer originEarlySettleFee;

        @ApiModelProperty("分期应还总金额")
        private Integer planRepayAmount;

        @ApiModelProperty("应还本金")
        private Integer principal;

        @ApiModelProperty("应还手续费")
        private Integer fee;

        @ApiModelProperty("应还保费")
        private Integer warrantyFee;

        @ApiModelProperty("应还滞纳金")  
        private Integer lateFee;

        @ApiModelProperty("应还资产管理咨询费")
        private Integer amcFee;

        @ApiModelProperty("应还罚息")
        private Integer interest;

        @ApiModelProperty("应还提前结清手续费")
        private Integer earlySettleFee;

        @ApiModelProperty("试算后剩余应还总额")
        private Integer postTotalAmount;

        @ApiModelProperty("试算后剩余应还本金")
        private Integer postPrincipal;

        @ApiModelProperty("试算后剩余应还手续费")
        private Integer postFee;

        @ApiModelProperty("试算后剩余应还资产管理咨询费")
        private Integer postAmcFee;

        @ApiModelProperty("试算后剩余应还保费")
        private Integer postWarrantyFee;

        @ApiModelProperty("试算后剩余应还滞纳金")
        private Integer postLateFee;

        @ApiModelProperty("试算后剩余应还罚息")
        private Integer postInterest;

        @ApiModelProperty("试算后剩余应还提前结清手续费")
        private Integer postEarlySettleFee;

        @ApiModelProperty("所有费用调整列表：正数标识调增，负数表示调减")
        private List<RepayTrialResp.WelfareDetail> welfareDetailList;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("费用变动列表")
    public static class WelfareDetail {

        @ApiModelProperty("分期号")
        private String stagePlanNo;

        @ApiModelProperty("费用调整类型")
        private WelfareType welfareType;

        @ApiModelProperty("费用调整标识:如优惠券 ID 等")
        private String welfareId;

        @ApiModelProperty("在当前分期调整总金额")
        private String welfareAmount;

        @ApiModelProperty("费用变动描述")
        private String welfareDesc;

        @ApiModelProperty("在当前分期调整总金额:如优惠券 ID 等")
        private boolean adjustAvaliable;

        @ApiModelProperty("减免总金额(利息、保费、滞纳金、提前结清手续费)")
        private int reduceTotalAmount;

        @ApiModelProperty("减免利息")
        private int reduceFee;

        @ApiModelProperty("减免保费")
        private int reduceWarrantyFee;

        @ApiModelProperty("减免滞纳金")
        private int reduceSettleFee;

        @ApiModelProperty("减免提前结清手续费")
        private int reduceEarlySettleFee;
    }
}
