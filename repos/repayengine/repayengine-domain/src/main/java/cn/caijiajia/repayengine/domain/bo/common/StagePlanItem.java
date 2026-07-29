package cn.caijiajia.repayengine.domain.bo.common;

/**
 * @desc：TODO @date：2019-08-02 14:13
 * @author：lujie
 */

import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/11/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StagePlanItem {

    /** 合同号 */
    private String contractNo;
    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * AMC机构
     */
    private String amcCode;
    /**
     * 分期号
     */
    private String stagePlanNo;
    /**
     * 账期号
     */
    private String billCycle;
    /**
     * 总期数
     */
    private short totalStageNo;

    /** 分期状态 */
    private String lendStatus;

    /**
     * 分期号(当前期数)
     */
    private short stageNo;
    /**
     * 起息日
     */
    private Date firstInterestDate;

    /**
     * 是否为协商还款订单
     */
    private Boolean negotiateOrder;
    /**
     * 订单状态
     */
    private String orderStatus;

    /**
     * 该分期是否已理赔/代偿
     */
    private Boolean claimed;

    /**
     * 分期状态
     */
    private String status;
    /**
     * 分期逾期状态
     */
    private String exceedStatus;

    /**
     * 分期应还款日
     */
    private Date repaymentDate;

    /**
     * 订单层级-业务类型
     */
    private BusinessTypeEnum businessType;

    /**
     * 订单层级-产品
     */
    private ProductEnum product;

    /**
     * 订单层级-账单状态 是否已出账等
     */
    private BillStatusEnum billStatus;

    /**
     * 订单层级-银行
     */
    private BankEnum assetBank;

    /**
     * assetId
     */
    private String assetId;

    /**
     * 订单层级-渠道
     */
    private String channel;

    /**
     * 助贷方，数禾、数极
     */
    private String loanSubject;
    /**
     * 分期还款总金额
     */
    private Integer amount;

    /**
     * 分期总金额
     * 此字段用于计算全额直接结清标识，该标识应由算费直接算出
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer planTotalAmount;

    /**
     * 剩余总金额
     */
    @Deprecated
    private Integer leftAmount;

    /**
     * 本息
     */
    @Deprecated
    private Integer principalFee;

    /**
     * 剩余本息
     */
    @Deprecated
    private Integer leftPrincipalFee;

    /**
     * 本金
     */
    @Deprecated
    private Integer principal;

    /**
     * 剩余本金
     */
    @Deprecated
    private Integer leftPrincipal;

    /**
     * 利息
     */
    @Deprecated
    private Integer fee;
    /**
     * 剩余利息
     */
    @Deprecated
    private Integer leftFee;

    /**
     * 担保费
     */
    @Deprecated
    private Integer warrantyFee;
    /**
     * 剩余保费
     */
    @Deprecated
    private Integer leftWarrantyFee;
    /**
     * 复利
     */
    @Deprecated
    private Integer compoundInterest;
    /**
     * 剩余复利
     */
    @Deprecated
    private Integer leftCompoundInterest;
    /**
     * 滞纳金
     */
    @Deprecated
    private Integer lateFee;
    /**
     * 剩余滞纳金
     */
    @Deprecated
    private Integer leftLateFee;

    /**
     * 罚息
     */
    @Deprecated
    private Integer interest;

    /**
     * 剩余罚息
     */
    @Deprecated
    private Integer leftInterest;

    /**
     * 是否提前结清
     * 提前结清应为拆单后的订单维度属性
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Boolean isEarlySettle;
    /**
     * 提前结清手续费
     */
    @Deprecated
    private Integer earlySettleFee;
    /**
     * 剩余提前结清手续费
     */
    @Deprecated
    private Integer leftEarlySettleFee;
    /**
     * 优惠券可调成分
     */
    @Deprecated
    private List<ComponentsEnum> allowCouponComponents;

    /**
     * 优惠券可用类型
     */
    private List<String> allowCouponTypeList;

    /**
     * 调减本金金额
     */
    private Integer workOrderPrincipalDownAmount;
    /**
     * 调减手续费金额
     */
    private Integer workOrderFeeDownAmount;

    /**
     * 调减保费金额
     */
    private Integer workOrderWarrantyFeeDownAmount;

    /**
     * 调减罚息金额
     */
    private int workOrderInterestDownAmount;

    /**
     * 工单调减滞纳金金额
     */
    private int workOrderLateFeeDownAmount;

    /**
     * 调减提前结清手续费金额
     */
    private Integer workOrderEarlySettleFeeDownAmount;

    /**
     * 调减资产管理咨询费金额
     */
    private Integer workOrderAmcFeeDownAmount;

    /**
     * 是否为双保费订单
     */
    private Boolean bothWarrantyFeeOrder;

    /**
     * 还款场景
     * fc 还款试算接口返回
     *
     * 提前结清（EARLY_SETTLE）
     * 逾期还款（OVERDYE_REPAY）
     * 到期还款（DUE_REPAY）
     * 提前还款（EARLY_REPAY）
     * 未来期还款（AFTER_EARLY_REPAY）
     */
    private String repayScene;

    /**
     * 回灌类型
     * fc 还款试算接口返回
     *
     * NORMAL-常规
     * ALL_RECHARGE-全回灌
     * PF_RECHARGE-本息回灌
     */
    private String rechargeType;

    /**
     * 资金订单信息，分期是否结清，true-已结清，false-未结清
     * 使用场景：还款模式策略入参
     */
    private Boolean fundPayOff;

    /**
     * 资金订单信息，分期扣款方式标识
     * 使用场景：扣款策略入参
     */
    private String fundDeductFlag;
}
