package cn.caijiajia.repayengine.domain.bo.wrapper;

import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderWrapper {

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 客户订单号（计划废弃，与 stageOrderNo 同义）
     */
    @Deprecated
    private String orderNo;
    /**
     * 客户订单号（与 orderNo 同义）
     */
    private String stageOrderNo;
    /**
     * 合同编号（新核心）
     */
    private String contractNo;
    /**
     * 所属账期（账期制）
     */
    private String billCycle;
    /**
     * 总分期数
     */
    private Integer totalStage;
    /**
     * 订单借款本金
     */
    private Integer principal;
    /**
     * 订单总金额：本息等各类费用总和
     */
    private Integer orderAmount;
    /**
     * 订单补偿退款金额（已补偿退款金额总和，不含还款返现金额）
     */
    private Integer compensateRefundedAmount;
    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 订单逾期状态
     */
    private String orderExceedStatus;
    /**
     * 订单起息日
     */
    private Date firstInterestDate;
    /**
     * 订单实际结清日期
     */
    private Date payOffDate;
    /**
     * 订单年华利率(6.7%记作6.7）
     */
    private BigDecimal annualFeeRate;
    /**
     * 用户年华利率(6.7%记作6.7）
     */
    private BigDecimal originalAnnualFeeRate;
    /**
     * 订单所属产品类型
     */
    private ProductEnum product;

    /**
     * 订单所属产品编码
     */
    private String productCd;
    /**
     * 订单业务类型
     */
    private BusinessTypeEnum businessType;
    /**
     * 账期制账单状态
     */
    private BillStatusEnum billStatus;
    /**
     * 放款资方
     */
    private BankEnum bank;
    /**
     * 资产包
     */
    private String assetId;

    /**
     * 资金标签，百信DCP提前还当前添加。
     * HOLDING：被资方hold账
     */
    private String fundTag;
    /**
     * 订单的资金成本
     */
    private BigDecimal capitalIRR;
    /**
     * 订单的放款渠道，如H5,APP等
     */
    private String channel;
    /**
     * 助贷方，数禾、数极
     */
    private String loanSubject;
    /**
     * 额度账户号（同一用户不用业务类型也会有不同的额度账户）
     */
    private String accountNo;
    /**
     * 订单所含分期明细（客户账务分期信息 loan.stage_plan 表）
     */
    private List<OrdersInfo.PlanInfo> planInfoList;

    /**
     * 是否为双保费订单
     */
    private Boolean bothWarrantyFeeOrder;
    /**
     * AMC机构
     */
    private String amcCode;

    /** *****************************************下字段不属于客户账成分，属于交易过程中传递需要新增的过程字段 ************************* */
    /**
     * 订单所含分期明细（还款引擎配合交易需要封装的分期信息）
     */
    private List<StagePlan> stagePlanList;
    /**
     * 订单本息是否已结清
     */
    private Boolean principalAndFeePayOff;
    /**
     * 资方提前结清金额，通过调用资方试算接口获取
     */
    private Integer bankEarlySettleTotalAmount;
    /**
     * 订单剩余金额总和 (剩余本息+各类剩余费用总和)
     */
    private Integer leftOrderAmount;
    /**
     * 提前结清减免时的计费规则（来自资金配置中心）
     */
    private String earlySettleFeeRule;
    /**
     * 订单的资方利率上限（来自资金配置中心）
     */
    private BigDecimal fundFeeLimit;
    /**
     * 资产属性：轻重资产标识（通过资金配置中心可以计算得出）
     */
    private String assetsAttribute;
    /**
     * 对于当次还款算费系统判断结果是否提前结清
     */
    private Boolean isEarlySettle;
    /**
     * 订单提前结清返现应返现金额相加和
     */
    private Integer schdRefundAmt;

    /**
     * 订单提前结清返现未返现金额相加和
     */
    private Integer schdLeftRefundAmt;

    /**
     * 订单提前结清返现已返现金额相加和
     */
    private Integer refundedAmt;

    /**
     * 所有分期优惠返现应返现金额相加和
     */
    private Integer schdRebateAmt;

    /**
     * 所有分期优惠返现未返现金额相加和
     */
    private Integer schdLeftRebateAmt;

    /**
     * 所有分期优惠返现已返现金额相加和
     */
    private Integer rebatedAmt;


    /**
     * 是否为协商还款订单
     */
    private Boolean negotiateOrder;

    /**
     * 是否为账单制订单
     */
    private Boolean billOrder;

    /**
     * 是否归档hbase
     */
    private Boolean isHbaseSource;

    /**
     * 总可退金额
     */
    private Integer totalRefundableAmt;

    /**
     * 还款返现可退金额
     */
    private Integer repayRefundableAmt;

    /**
     * 优惠返现可退金额
     */
    private Integer rebateRefundableAmt;

    /**
     * 订单配置信息（来自产品配置中心或产品工厂）
     * 已废弃
     */
    //@Deprecated
    //private ProductConfigWrapper productConfigWrapper;

    /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
    private CalculatorVersionEnum calculatorVersion;
    private SettleConfigs settleConfigs;

    /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlan {
        /**
         * 账期
         */
        private String billCycle;
        /**
         * 合同号
         */
        private String contractNo;
        /**
         * 分期号
         */
        private String stagePlanNo;
        /**
         * 订单号
         */
        private String stageOrderNo;
        /***
         * 额度账户号
         */
        private String accountNo;
        /**
         * 当前期数
         */
        private Integer stageNo;
        /**
         * 订单总期数
         */
        private Integer totalNo;
        /**
         * 分期状态
         */
        private String lendStatus;
        /**
         * 分期逾期状态
         */
        private String exceedStatus;
        /**
         * Docking 分期状态
         */
        private String hbStatus;

        /**
         * 分期起息日期
         */
        private Date firstInterestDate;
        /**
         * 最后计息日期
         */
        private Date lastCalInterestDate;
        /**
         * 分期应还日期
         */
        private Date repaymentDate;
        /**
         * 分期结清日期（结清不一定是通过还款结清）
         */
        private Date repaidAt;
        /**
         * 分期总金额
         */
        private Integer amount;
        /**
         * 剩余分期总金额
         */
        private Integer leftAmount;
        /**
         * 本金
         */
        private Integer principal;
        /**
         * 剩余本金
         */
        private Integer leftPrincipal;
        /**
         * 利息
         */
        private Integer fee;
        /**
         * 剩余利息
         */
        private Integer leftFee;
        /**
         * 资产咨询管理费
         */
        private Integer amcFee;
        /**
         * 剩余资产咨询管理费
         */
        private Integer leftAmcFee;
        /**
         * 保费
         */
        private Integer warrantyFee;
        /**
         * 剩余保费
         */
        private Integer leftWarrantyFee;
        /**
         * 滞纳金
         */
        private Integer lateFee;
        /**
         * 剩余滞纳金
         */
        private Integer leftLateFee;
        /**
         * 罚息
         */
        private Integer interest;
        /**
         * 剩余罚息
         */
        private Integer leftInterest;
        /**
         * 复利
         */
        private Integer compoundInterest;
        /**
         * 剩余复利
         */
        private Integer leftCompoundInterest;
        /**
         * 提前结清手续费
         */
        private Integer earlySettleFee;
        /**
         * 剩余提前结清手续费
         */
        private Integer leftEarlySettleFee;
        /**
         * 提前结清手续费 - 老核心 loan 中的字段名称
         */
        private Integer prepaymentFee;

        /**
         * 剩余提前结清手续费 - 老核心 loan 中的字段名称
         */
        private Integer leftPrepaymentFee;
        /**
         * 代偿状态 - 已转移其他系统
         */
        @Deprecated
        private String compensateStatus;

        /**
         * 分期代偿日- 已转移其他系统
         */
        @Deprecated
        private Date compensateDate;

        /**
         * 上一次还款方式
         */
        private String deductType;
        /**
         * 累计利息减免金额
         */
        private Integer feeFree;
        /**
         * 累计罚息减免金额
         */
        private Integer interestFree;
        /**
         * 累计违约金减免金额
         */
        private Integer lateFeeFree;
        /**
         * 累计服务费/保费减免金额
         */
        private Integer warrantyFeeFree;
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
         * 调减滞纳金金额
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
         * 过程标类型
         */
        private String processTagType;
        /**
         * 过程标打标时间
         */
        private Date processTagTime;
        /**
         * 过程标打标内容
         */
        private String processTagContent;
        /**
         * 处理标类型
         */
        private String handleTagType;
        /**
         * 过程标打标时间
         */
        private Date handleTagTime;
        /**
         * 处理标打标内容
         */
        private String handleTagContent;

        /** *****************************************下字段不属于客户账成分，属于交易过程中传递需要新增的过程字段 ************************* */


        /**
         * 还款试算规则
         */
        private JSONObject repayTrialConfig;

        /**
         * 分期所有余额成分优惠返现应返现金额（各种 bnpType(余额成分) 对应的 schdTotRebateAmt(应返现金额) 相加和）
         */
        private Integer schdRebateAmt;

        /**
         * 分期所有余额成分优惠返现未返现金额（各种 bnpType 对应的 leftRebateAmt(未返现金额) 相加和）
         */
        private Integer schdLeftRebateAmt;

        /**
         * 分期所有余额成分优惠返现已返现金额（各种 bnpType 对应的 rebatedAmt(已返现金额) 相加和）
         */
        private Integer rebatedAmt;
    }

}
