package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nullable;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 业务上下文对象，仅存储业务流程中lendengine产生的通用数据，不得存储大对象
 * 上下文需实时更新最新的数据
 *
 * @author liMingLiang
 */
@Getter
@Setter
public class LendApplyBo {

    /**
     * 根业务流水号，关联上游业务流程，与用户请求流水号一致
     * <p>
     * 一般与入参BizSerial一致；
     * 额外的，当重建放款请求后，与入参BizSerial不一致
     */
    private String parentBizSerial;

    /**
     * 数据持久化业务对象，唯一关联一次放款，缓存内容：
     * 1. lendApply/lendRecord表中与资方相关的常用数据
     */
    private LendRecordDataBo lendRecordDataBo;

    /**
     * 额度账户，主要缓存在额度账户发生变化后的原始值
     * 额度账户发生变化后的实际值不应保存在该字段中
     */
    private Account account;

    /**
     * 时间相关
     */
    private Time time;

    /**
     * 金额相关
     */
    private Amount amount;

    /**
     * 闪付相关
     */
    private FlashPay flashPay;

    /**
     * 断直连资方信息
     */
    private CutLineInfo cutLineInfo;

    /**
     * 断直连模式
     */
    private String cutLineMode;

    /**
     * 风控审核
     */
    private LoanAudit loanAudit;

    /**
     * 资方路由
     */
    private BankRoute bankRoute;

    /**
     * 未知含义的字段
     */
    private ObsoleteField obsoleteField;

    /**
     * 申请编号
     */
    private String lendApplyNo;

    /**
     * le自产的orderNo
     */
    private String stageOrderNo;

    /**
     * le自产的cusOrderNo
     */
    private String cusOrderNo;

    /**
     * 分期
     */
    private Integer stage;

    /**
     * 借款来源
     */
    private String lendSource;

    /**
     * 借款渠道
     */
    private String channel;

    /**
     * 借款提交前，用户已有的借款订单数量
     * null: FLASH_PAY
     */
    private Long tnqBillCountBeforeLend;

    /**
     * 是否首借
     */
    private Boolean isFirstLend;

    /**
     * 借款结果原因，保持更新为最新最准确的借款结果原因
     */
    private String lendResultReason;

    /**
     * lendengine流程标识符，bizFLow流程识别所用
     */
    private String leFlowIdentifier;

    /**
     * 借款hold帐后，重建订单借款发起标识
     */
    private Boolean pollingHold;

    /**
     * 手动重建订单标识
     */
    private Boolean manualRebuildOrder;

    /**
     * 公共请求参数，一般是直接从 {@link cn.caijiajia.framework.threadlocal.ParameterThreadLocal} 中取得
     */
    private Map<String, Object> requestParam;

    /**
     * 大字段内容，不为空
     */
    private Map<String, Object> extField;

    /**
     * 重资产重建出的轻资产订单
     */
    private Boolean heavyToLightLight;

    /**
     * 走了重资产重建轻资产订单的原始重资产订单
     */
    private Boolean heavyToLightHeavy;

    /**
     * 权益信息
     */
    private EquityInfo equityInfo;

    /**
     * 订单hold信息
     */
    private OrderHoldInfo holdInfo;

    /**
     * 资方放款模式(断直连tag)
     */
    private String fundLendMode;


    /**
     * 重转轻流程中，重资产的券后利率
     */
    private String heavyActualAnnualFeeRate;


    /**
     * 已经轮询过的资方列表
     */
    private List<PollingBanksBo> pollingBanksBos;

    /**
     * 授信提交时间
     */
    private Date creditAuditSubmitTime;

    /**
     * 重转轻实验对照组灰度
     */
    private boolean heavyToLightTestGray;


    /**
     * 当前放款资方是否是amc资方
     */
    private Boolean amcAsset;


    /**
     * 当前放款资方amc公司
     */
    private String amcAssetCompany;


    // 合作主体
    private String collaborativeEntity;

    // 反担保主体
    private String reverseGuaranteeEntity;

    // 联合反担保主体
    private String unionMasterReverseGuaranteeEntity;

    // 联合担保联合反担保主体
    private String unionUnionReverseGuaranteeEntity;

    public void updateLendResultReason(String lendResultReason) {
        if (StringUtils.equals("null", lendResultReason)) {
            lendResultReason = "";
        }
        lendResultReason = StringUtils.trimToEmpty(lendResultReason);
        this.lendResultReason = lendResultReason;
    }

    public LoanAudit fetchLoanAudit() {
        if (loanAudit == null) {
            loanAudit = new LoanAudit();
        }
        return loanAudit;
    }

    public Account fetchAccount() {
        if (account == null) {
            account = new Account();
        }
        return account;
    }

    public LendRecordDataBo fetchLendRecordDataBo() {
        if (lendRecordDataBo == null) {
            lendRecordDataBo = new LendRecordDataBo();
        }
        return lendRecordDataBo;
    }

    public Time fetchTime() {
        if (time == null) {
            time = new Time();
        }
        return time;
    }

    public Amount fetchAmount() {
        if (amount == null) {
            amount = new Amount();
        }
        return amount;
    }

    public FlashPay fetchFlashPay() {
        if (flashPay == null) {
            flashPay = new FlashPay();
        }
        return flashPay;
    }

    public ObsoleteField fetchObsoleteField() {
        if (obsoleteField == null) {
            obsoleteField = new ObsoleteField();
        }
        return obsoleteField;
    }

    public BankRoute fetchBankRoute() {
        if (bankRoute == null) {
            bankRoute = new BankRoute();
            bankRoute.setLendFailedBankList(Lists.newArrayList());
        }
        return bankRoute;
    }

    public CutLineInfo fetchCutLineInfo() {
        if (cutLineInfo == null) {
            cutLineInfo = new CutLineInfo();
        }
        return cutLineInfo;
    }

    public List<PollingBanksBo> fetchPollingBanksBos() {
        if (pollingBanksBos == null) {
            pollingBanksBos = Lists.newArrayList();
        }
        return pollingBanksBos;
    }

    /**
     * 获取权益信息
     *
     * @return  权益信息
     */
    public EquityInfo fetchEquityInfo() {
        if (equityInfo == null) {
            equityInfo = new EquityInfo();
        }
        return equityInfo;
    }

    /**
     * 获取订单hold信息
     *
     * @return  订单hold信息
     */
    public OrderHoldInfo fetchOrderHoldInfo() {
        if (holdInfo == null) {
            holdInfo = new OrderHoldInfo();
        }
        return holdInfo;
    }

    @Getter
    @Setter
    public static class LoanAudit {

        /**
         * 风控审核结果
         */
        private LoanAuditStatusEnum loanAuditStatus;

        /**
         * 风控审核结果(断直连数禾风控)
         */
        private LoanAuditStatusEnum loanAuditInnerStatus;

        /**
         * 风控审核结果(断直连资方风控)
         */
        private LoanAuditStatusEnum loanAuditThirdPartyStatus;

        /**
         * 风控审核结果(二次风控)
         */
        private LeLoanAuditStatusEnum auditStatusAfterDockingFailed;

        /**
         * 风控审核提交失败
         */
        private Boolean auditSubmitFailed;

        /**
         * 是否审核中
         */
        private LendResultType lendResultType;

        /**
         * 消息是否生效
         */
        private Boolean msgValid;

        /**
         * 风控审核提交是否已补偿
         */
        private boolean reLoanAuditSubmitV2;

        /**
         * 风控返回字段
         */
        private Map<String, Object> extendResult;

        /**
         * 降额通过标识
         */
        private Boolean reduceLend;

        /**
         * 降额后的真实借款金额
         */
        private Integer lendAmountAfterReduce;

        /**
         * api风控审核外部渠道
         */
        private String apiRejectHlOwner;

        /**
         * 拒绝来源
         */
        private String rejectSource = "risk";


        public LoanAuditStatusEnum fetchAuditStatusBeforeDockingLend() {
            return loanAuditStatus;
        }

        public LoanAuditStatusEnum fetchAuditStatus(LoanAuditEnum loanAuditEnum) {
            switch (loanAuditEnum) {
                case CUT_LINE_INNER_AUDIT:
                    return loanAuditInnerStatus;
                case CUT_LINE_FUND_AUDIT:
                    return loanAuditThirdPartyStatus;
                default:
                    return loanAuditStatus;
            }
        }

        public void setAuditStatus(LoanAuditEnum loanAuditEnum, LoanAuditStatusEnum statusEnum) {
            switch (loanAuditEnum) {
                case CUT_LINE_INNER_AUDIT:
                    loanAuditInnerStatus = statusEnum;
                    break;
                case CUT_LINE_FUND_AUDIT:
                    loanAuditThirdPartyStatus = statusEnum;
                    break;
                default:
                    loanAuditStatus = statusEnum;
                    break;
            }
        }

        public Map<String, Object> fetchExtendResult() {
            if (extendResult == null) {
                extendResult = Maps.newHashMap();
            }
            return extendResult;
        }
    }

    @Getter
    @Setter
    public static class Time {

        /**
         * 借款申请提交时间
         */
        private Date applyTime;

        /**
         * 权益hold开始时间
         */
        private Date equityHoldBeginTime;

        /**
         * 风控审核提交时间
         */
        private Date doLendAuditTime;

        /**
         * 订单是否审核超时
         */
        private Boolean lendAuditOvertime;

        /**
         * 借款请求发送到Docking的时间
         */
        private Date doLendTime;

        /**
         * 查询资方放款结果次数
         */
        private int dockingLendResultQueryCount;


    }

    @Getter
    @Setter
    public static class LendRecordDataBo {

        /**
         * 一次真实放款交易的流水号
         */
        private String bizSerial;

        /**
         * 放款方
         */
        private String bank;

        /**
         * 资产包
         */
        private String assetId;

        /**
         * 资产类型
         */
        private UserAccTypeCode userAccType;

        /**
         * 借款卡 Id
         * DCP为空
         */
        private String lendCardId;

        /**
         * 还款卡 Id
         */
        private String repayCardId;

        /**
         * 是否为重新轮询的资方
         */
        private Boolean reselectBank;

        /**
         * 设定年化费率，用户定价，无时设为空字符串
         * 例：36%，取值36
         */
        private String annualFeeRate;

        /**
         * 真实使用的年化费率「一般为优惠券打折后」，无时设为0
         * 例：36%，取值36
         */
        private String actualAnnualFeeRate;

        /**
         * 资方放款结果信息
         */
        private DockingResult dockingResult;
        /**
         * 实际放款机构
         */
        private String lendFundCode;
        /**
         * 海尔消金
         */
        private BankStageOrderBo bankStageOrderBo;
        /**
         * 放款成功日期
         */
        private Date bizDate;

        public DockingResult fetchDockingResult() {
            if (dockingResult == null) {
                dockingResult = new DockingResult();
            }
            return dockingResult;
        }

        @Getter
        @Setter
        public static class DockingResult {

            /**
             * 是否需要银企直联打款
             */
            private Boolean needCmbcMerchPay;

            /**
             * 资方原始结果描述，此值不可随意改变
             */
            private String rawReason;

            /**
             * 实际放款机构
             */
            private String lendFundCode;

            /**
             * 海尔消金
             */
            private BankStageOrderBo bankStageOrderBo;

            /**
             * 放款成功日期
             */
            private Date bizDate;

            /**
             * 每期应还金额
             */
            private Integer eachPeriodPayable;

            /**
             * 客服电话
             */
            private String serviceCall;

            /**
             * 年利率
             */
            private BigDecimal interestRate;

            /**
             * 出资银行
             */
            private String coopName;

            /**
             * 担保费率
             */
            private BigDecimal insuFeeRate;

            /**
             * 担保方
             */
            private String insuName;

            /**
             * 资方利率，取tradeSatus接口返回
             */
            private BigDecimal fundInterestRate;

            /**
             * 是否浮动利率 取tradeSatus接口返回
             */
            private Boolean isVariableInterestRate;

        }
    }

    @Getter
    @Setter
    public static class Account {

        /**
         * 借款类型，此字段已废弃，不建议使用
         * <p>
         * 建议使用字段：{@link #accountType}
         */
        @NotNull
        private BizTypeCode bizType;

        @Nullable
        private ProductEnum product;

        /**
         * 产品号
         */
        @Nullable
        private String productCd;

        /**
         * 账户类型，来自于 {@link #productCd}，仅作为性能优化
         * 此值一定是额度体系中的叶子节点「真实额度账户」
         * 「pricing中通过productCd映射得到的额度账户一定是叶子节点」
         * 轻资产时赋值TRAFFIC_TRANSFER、TT_CASH
         */
        @NotNull
        private String accountType;

        /**
         * 额度锁定前的总额度
         */
        private Integer preLimit;

        /**
         * 额度锁定前的可用额度
         */
        private Integer preAvailableLimit;

        /**
         * 额度锁定前的一级账户可用额度（ACL1重资产）
         */
        private Integer lv1PreAvailableLimit;

        /**
         * 额度锁定前的二级账户可用额度（ACL2重资产）
         */
        private Integer lv2PreAvailableLimit;

        /**
         * 账户是否冻结
         */
        private Boolean frozen;

        /**
         * 对客额度
         */
        private Integer customerAvailableLimit;

        /**
         * 锁额流水号
         */
        private String deductLimitSerial;

    }

    @Getter
    @Setter
    public static class Amount {

        /**
         * 实际借款金额
         */
        private Integer lendAmount;

        /**
         * 借款申请金额，一般与 {@link LendApplyCommitInput#getLendAmount()} 一致
         */
        private Integer applyPrincipal;

        /**
         * 减免金额
         */
        private Integer reducePrincipal;
    }

    @Getter
    @Setter
    public static class FlashPay {

        /**
         * 交易结果回调是否已处理
         */
        private Boolean callbackResolved;

        /**
         * 交易是否成功
         */
        private Boolean tradeSuccess;
    }

    @Getter
    @Setter
    public static class ObsoleteField {

        /**
         * 遗留字段
         */
        private String totalWarrantyFee;

        /**
         * 遗留字段
         */
        private Integer warrantyStage;

        /**
         *
         */
        private String scene;

    }

    @Getter
    @Setter
    public static class BankRoute {

        /**
         * 借款失败资方列表
         */
        private List<RouteBankInfo> lendFailedBankList;

        /**
         * 当前活跃的资方
         */
        private RouteBankInfo bankInfo;

        /**
         * 停止轮询的原因
         */
        private String stopPollingReason;

        @EqualsAndHashCode(callSuper = true)
        @Data
        public static class RouteBankInfo extends SimpleBankInfo {

            /**
             * 路由该资方时，使用的流水号
             */
            private String bizSerial;

            /**
             * 资方选择失败的原因
             */
            private String selectFailedReason;

            /**
             * 资方是否可用，是否可以进行放款
             */
            private Boolean valid;

            /**
             * 资方放款模式(断直连tag)
             */
            private String fundLendMode;

            /**
             * 轻资产年华利率
             */
            private BigDecimal annualFeeRate;

            /**
             * 是否是轻资产预借款资方
             */
            private Boolean isLightPreLoan;

            /**
             * 是否可以使用权益
             */
            private Boolean canUseEquity;
        }
    }

    @Getter
    @Setter
    public static class CutLineInfo {

        /**
         * 断直连资方
         */
        private String cutLineBank;

        /**
         * 断直连资金包
         */
        private String cutLineAssetId;

        /**
         * 断直连审核参数
         */
        private Map<String, Object> cutLineCreditParam;

        /**
         * 断直连虚拟放款的流水号
         */
        private String cutLineLendBizSerial;

    }

    @Getter
    @Setter
    public static class EquityInfo {

        /**
         * 是否可以使用权益
         */
        private boolean canUseEquity;

        /**
         * 是否已使用权益
         */
        private boolean hasUsedEquity;

        /**
         * 是否正在hold中
         */
        private boolean equityHolding;

        /**
         * 是否权益通知触发（权益通知时为true，处理完成后需要置为false）
         */
        private boolean equityNotice;

        /**
         * 权益产品编码
         */
        private String equityProductCd;

        /**
         * 开通场景所在资源位
         */
        private String sceneType;

        /**
         * 权益token
         */
        private String equityToken;

        /**
         * 曝光的权益类型
         */
        private String exposeEquityProductClass;

        /**
         * 权益订单号
         */
        private String equityOrderNo;

        /**
         * 权益包价值(分)
         */
        private Integer equityValue;

        /**
         * 权益生成重试次数
         */
        private int createRetryTimes;

        /**
         * 生成的权益类型
         */
        private String createEquityType;

        /**
         * 权益hold单结束时间
         */
        private Date equityHoldStartTime;

        /**
         * 权益hold单结束时间
         */
        private Date equityHoldEndTime;

    }

    /**
     * 订单hold信息
     */
    @Getter
    @Setter
    public static class OrderHoldInfo {

        /**
         * 订单hold场景
         */
        private OrderHoldTypeEnum orderHoldScene;

        /**
         * 是否hold过单
         */
        private boolean held;

        /**
         * hold结束
         */
        private boolean holdReleased;

        /**
         * hold开始时间
         */
        private Date holdStartTime;

        /**
         * hold结束时间
         */
        private Date holdEndTime;

        /**
         * 当前订单状态（hold结束后为结束后的状态）
         */
        private LendApplyStatus currentApplyStatus;

        /**
         * hold原因
         */
        private String holdReason;

        /**
         * 清空hold信息
         */
        public void notHold(OrderHoldTypeEnum orderHoldScene) {
            if (this.orderHoldScene == orderHoldScene) {
                this.holdReleased = true;
                return;
            }
            this.orderHoldScene = orderHoldScene;
            this.held = false;
            this.holdReleased = true;
            this.holdStartTime = null;
            this.holdEndTime = null;
            this.holdReason = null;
        }

        /**
         * 释放hold信息
         */
        public void release() {
            this.holdReleased = true;
            this.holdEndTime = new Date();
        }

        /**
         * 初始化hold信息
         * @param orderHoldScene    订单hold场景
         */
        public void init(OrderHoldTypeEnum orderHoldScene) {
            this.orderHoldScene = orderHoldScene;
            this.held = true;
            this.holdReleased = false;
            this.holdStartTime = new Date();
            this.holdEndTime = null;
        }

    }

}

