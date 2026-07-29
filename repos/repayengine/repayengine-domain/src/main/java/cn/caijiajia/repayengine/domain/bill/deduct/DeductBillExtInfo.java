package cn.caijiajia.repayengine.domain.bill.deduct;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/12/5
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeductBillExtInfo {
    /**
     * 临时存放业务上下文，注意使用后需要即刻清除，避免持久化异常
     */
    private List<StageOrderWrapper> stageOrderWrapperList;
    /**
     * BG的preRepay接口或repay接口，payment查询接口均会返回repayChannel，loan入账时需要
     */
    private String repayChannel;

    /**
     * 资金包「可能含有多个AssetId，只是随机选取了其中一个，请在业务逻辑中保证使用正确」
     */
    private String assetId;

    /**
     * 助贷方，数禾、数极
     */
    private String loanSubject;


    /**
     * 合作方code
     * AMC需求新增，并不只是AMC机构code，支持扩展任一合作方
     */
    private String partnerCode;

    /**
     * 资金标签
     */
    private String fundTag;

    /**
     * 微信支付入账需要传该值
     */
    private String weChatSubAppPayChannel;

    /**
     * 还款申请时间
     */
    private LocalDateTime repayApplyDate;

    /**
     * 还款请求来源
     */
    private String requestSource;

    /**
     * 溢缴款TCC方式支付需要传该值，doQuery用
     */
    @Deprecated
    private TccType tccType;

    /**
     * DCP级别，DCP接百信后，此值设为V2
     */
    private String dcpFlag;

    /**
     * 订单标签列表
     */
    private List<String> tagList;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 是否三方分账
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Boolean threePartySplitAccount;

    /**
     * 福琪华夏灰度
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Boolean fuqihxbV2;

    /**
     * 资方实分账金额
     */
    private Integer shareAmount;

    /**
     * 资方应分账金额
     * 仅限vh301流程使用
     */
    private Integer dueShareAmount;

    /**
     * 分账金额2「数禾应收」
     */
    private Integer shuheAmount;

    /**
     * 第三方支付流水号
     */
    private String thirdPartySerial;

    /**
     * 是否多方分账
     */
    private Boolean multiShare;

    /**
     * 扣款单处理结束，后续不可再更新
     */
    private Boolean handleFinished;

    /**
     * 还款试算配置信息
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private String repayTrialConfigs;

    /**
     * 数禾支付流水号
     */
    private String merchSerial;

    /**
     * 主商户号
     */
    private String merchId;

    /**
     * 结算商户号主体
     * 例如多方分账时，会结算到多个商户号
     */
    private List<String> shareMerchSubjectList;

    /**
     * 根据loan分期中记录的标签计算出的业务标记
     */
    private LoanTagCalcExport loanTagCalcExport;

    /**
     * 还款入账明细
     */
    @Deprecated //调用新入账后不再返回才对象。
    private List<RepayDetailBo.RepayDetailPlan> repayDetailList;

    /**
     * 本次还款还清分期列表
     */
    private List<String> settlePlans;

    /**
     * 扣款开始时间
     */
    private LocalDateTime deductStartedAt;
    /**
     * 扣款开始结束
     */
    private LocalDateTime deductEndedAt;
    /**
     * 入账结束时间
     */
    private LocalDateTime recordStartedAt;
    /**
     * 入账结束时间
     */
    private LocalDateTime recordEndedAt;
    /**
     * 本笔订单是否是提前结清
     * 是否提前结清不应作为RepaymentBill或DeductBill的属性
     * 已废弃：Vh3.1.0
     */

    /**
     * 资方实际入账结束时间
     */
    private LocalDateTime dockingIncomeDate;

    private Boolean earlySettle;
    /**
     * 注：针对一次还款行为是否希望结清指定分期，由于试算是整体行为，故对分期结清的判断应放在借款订单层级
     * 是否分期结清，仅内部使用，目前大地保险专用
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Boolean planSettle;

    /**
     * 本笔订单提前结清手续费
     */
    @Deprecated
    private Integer earlySettleFee;

    /**
     * 资金方实际扣款金额
     */
    @Deprecated
    private Integer repayAmount;

    /**
     * 扣款利息
     */
    @Deprecated
    private Integer interest;

    /**
     * doPay 返回交易流水号
     */
    private String tradeNo;

    /**
     * 轻资产
     * 是否是轻资产
     */
    private Boolean lightAsset;

    /**
     * 分期逾期状态
     * 已废弃，该状态不应该和deductBill和repaymentBill关联
     */
    @Deprecated
    private String exceedStatus;

    /**
     * 是否理赔，用于扣款时选择 BizCode 使用
     * 已废弃，该逻辑过于特殊
     */
    @Deprecated
    private Boolean claimed;

    /**
     * 每个订单的提前结清规则
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private String earlySettleFeeRule;

    /**
     * 每个订单的费率挡板
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private String fundFeeLimit;

    /**
     * 资方提前结清信息
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private String bankEarlySettleInfo;

    /**
     * 是否非足额代扣
     */
    @Deprecated
    private Boolean notFullWithHold;

    /**
     * 非足额代扣是最小金额
     */
    @Deprecated
    private Long minDeductionAmount;
    /**
     * 实还本金
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer principalAmount;
    /**
     * 实还手续费
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer feeAmount;
    /**
     * 实还担保费
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer warrantyFeeAmount;
    /**
     * 实还滞纳金
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer lateFeeAmount;
    /**
     * 实还罚息
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer interestAmount;
    /**
     * 实还复利
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer compoundInterestAmount;
    /**
     * 应还分期总金额
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private Integer plansAmount;
    /**
     * docking返回是否可以拆单
     */
    private Boolean canSplit;

    /**
     * 该扣款单失败后生产的兜底扣款单是否支持限额拆单
     * vh310使用。
     */
    private Boolean bottomCanSplit;

    /**
     * 是否已根据限额进行拆单
     */
    private Boolean splitFinishedByAmountLimit;

    /**
     * 关联的已废弃的deductBillNo
     */
    private String relationDeductBillNo;

    /**
     * 还款时关联的金额成分列表
     */
    private List<ComponentInfoEnum> componentsEnumList;
    /**
     * 扣款单金额对应类型
     */
    private String deductAmtType;

    /**
     * 还款时关联的分期维度金额成分
     * 账期制可能不准，账期制需要分账时，此处金额仅包含卡支付的金额
     */
    private List<DeductBillStageOrderComponent> repayStagePlanInfo;

    /**
     * 入账时关联的分期维度金额成分
     */
    private List<DeductBillStageOrderComponent> incomeStagePlanInfo;

    /**
     * 应还订单详情，仅用于分账v1/v2
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList;

    /**
     * payment扣款创建时间（只有大地资方使用）
     */
    private Date transChannelApplyTime;
    /**
     * 渠道扣款终态时间
     */
    private Date transChannelFinalTime;
    /**
     * 蚁盾扣款渠道策略选择返回的扣款bizCode
     */
    private String bizCode;
    /**
     * 扣款失败后是否payment兜底扣款
     */
    private Boolean paymentDeductForFailed;

    /**
     * payment兜底扣款时bizCode
     */
    private String ddkBizCode;

    /**
     * 是否需要资方校验扣款
     */
    private Boolean needFundCheckDeduct;

    /**
     * 兜底扣款标记，用于区分是否是兜底扣款单
     */
    private Boolean paymentDeductFlag;

    /**
     * 兜底扣款独有字段，原扣款单流水号。
     */
    private String originDeductBillNo;
    /**
     * 分账方式: THIRD_PARTY三方，FOUR_PARTY四方
     */
    private String splitProfitsType;
    /**
     * doPay返回message
     */
    private String message;
    /**
     * doPay OR doQuery返回失败code，仅失败时有值
     */
    private String code;

    /**
     * 标准code，根据code转化而来，仅失败时有值
     */
    private String standardCode;

    /**
     * 标准话术，策略输出
     */
    private String standardMessage;

    /**
     * 是否采用还款试算v3策略
     */
    private Boolean repayTrialV3StrategyUsedFlag;

    /**
     * authCode 甜橙金融api渠道走翼支付扣款必须参数。re透传。
     */
    private String authCode;

    /**
     * 外部扣款信息
     */
    private String chargeUpRecord;

    /**
     * 渠道方返回的还款卡号
     */
    private String repayCardNo;
    /**
     * bizSerial
     */
    private String bizSerial;

    /**
     * 渠道方返回的清结算流水号
     */
    private String settlementSerial;

    /**
     * DCP 提前还当前灰度参数
     */
    private Boolean dcpEarlyRepayCurrPlanFlag;


    /**
     * 银行流水号
     */
    private String bankSerial;
    /**
     * 挂账渠道
     */
    private String chargeUpChannel;
    /**
     * 挂账渠道类型
     */
    private String chargeUpChannelType;

    /**
     * 分账业务类型: DEFAULT-默认算法, AMC-AMC算法
     */
    private SplitBizType splitBizType;


    /**
     * 深复制当前对象，null safety
     */
    public static DeductBillExtInfo deepClone(DeductBillExtInfo extInfo) {
        if (extInfo == null) {
            return DeductBillExtInfo.builder().tagList(Collections.emptyList()).build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), DeductBillExtInfo.class);
    }

    public List<String> fetchTagList() {
        if (tagList == null) {
            tagList = Lists.newArrayList();
        }
        return tagList;
    }

    public enum TccType {
        /**
         * confirm
         */
        CONFIRM,
        /**
         * cancel
         */
        CANCEL
    }
}
