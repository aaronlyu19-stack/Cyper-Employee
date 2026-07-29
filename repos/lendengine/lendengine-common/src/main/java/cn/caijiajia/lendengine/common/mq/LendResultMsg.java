package cn.caijiajia.lendengine.common.mq;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.base.BaseLendengineMsg;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/6/15 11:16
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendResultMsg extends BaseLendengineMsg {
    //用户编码
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 最近一次放款的业务流水号
     */
    private String lastLendRecordBizSerial;

    /**
     * 提交流水号，上游请求流水号
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String submitBizSerial;

    //借款金额
    private Integer lendAmount;
    //分期数
    private Integer stage;
    //借款订单数
    private Integer lendOrders;
    //订单号
    private String orderNo;
    //订单号 第一笔创建的订单号
    private String firstOrderNo;
    //借款时间
    private Date lendTime;
    //借款结果时间
    private Date lendResultTime;
    //借款卡尾号
    private String lendCardTailNo;
    //还款卡尾号
    private String repayCardTailNo;
    //还款时间
    private String repayDate;
    //还款金额
    private String repayAmount;
    //借款卡银行名称
    private String lendCardBankName;
    // 触发器
    private String trigger;
    //业务类型
    private String bizType;
    //可用额度
    private Integer availableLimit;
    //轻资产可用额度
    private Integer creditAvailableLimit;
    //放款方
    private String assetBank;
    //放款产品
    private String assetProductId;
    //放款机构名称
    private String assetBankName;


    //下次还款日期
    private String nextRepayDateStr;
    //下次还款金额
    private String nextRepayAmount;
    //借款状态
    private LendStatusCode lendStatus;
    //借款失败原因
    private String failedReason;

    //是否是导流借款
    private boolean dlLend;
    //是否是审核超时
    private boolean auditedOvertime;
    //借款来源渠道
    private String lendSource;
    //扩展字段
    private Map<String, Object> extField;

    //借款卡ID
    private String lendCardId;
    //还款卡ID
    private String repayCardId;
    //借款交易编号
    private String lendTransId;

    //返现金额
    private Integer rewardAmount;
    //借款利率
    private BigDecimal lendFeeRate;
    //客户IRR
    private BigDecimal customerIRR;
    //借款申请时间
    private Date applyTime;
    //订单类型   NORMAL("普通订单"), PARENT("父订单"),CHILD("子订单");
    private String orderType;
    //轻重资产
    private String assetType;

    /**
     * 借款金额  单位：元
     */
    private String lendAmountByYuan;

    /**
     * 还款金额 单位：元
     */
    private String repayAmountByYuan;

    /**
     * 借款类型，对应枚举值
     *
     * @see cn.caijiajia.lendengine.constant.LendTypeCode
     */
    private String lendType;

    /**
     * 风控实时降额标识 0：非降额标识  1：是降额标识
     */
    @lombok.Builder.Default
    private String riskTeFlag = "0";

    ////////////协议增加字段////////////////


    /**
     * 贷款人（甲方）
     */
    @Deprecated
    private String lenderName;

    /**
     * 法定代表人
     */
    @Deprecated
    private String lenderLegalRepresentative;

    /**
     * 注册地址
     */
    @Deprecated
    private String registerAddr;

    /**
     * 借款人姓名
     */
    private String userName;

    /**
     * 借款人身份证号
     */
    private String idNo;

    /**
     * 借款人邮箱
     */
    private String userEmail;

    /**
     * 借款人地址
     */
    private String contactAddr;

    /**
     * 借款人手机号
     */
    private String mobile;

    /**
     * 借款开始期限
     */
    @Deprecated
    private String loanStartDate;

    /**
     * 借款结束期限
     */
    @Deprecated
    private String loanEndDate;

    /**
     * 借款金额（元）
     */
    @Deprecated
    private String loanAmount;

    /**
     * 月利率
     */
    @Deprecated
    private String fixedMonthlyRate;

    /**
     * 折合年化利率
     */
    @Deprecated
    private String interestAprRate;

    @Deprecated
    private String newContractTemplateFlag;

    /**
     * 放款卡卡号
     */
    @Deprecated
    private String cardNo;

    /**
     * 放款卡银行
     */
    @Deprecated
    private String cardBank;

    /**
     * 签订日期
     */
    @Deprecated
    private String signDay;

    /**
     * 签订年
     */
    @Deprecated
    private String startYear;

    /**
     * 签订月
     */
    @Deprecated
    private String startMonth;

    /**
     * 签订日
     */
    @Deprecated
    private String startDay;

    @Deprecated
    private String useStep;

    /**
     * 协议生成新方式
     */
    private boolean newGenerateFlag = false;

    @Deprecated
    private String userAuthorizedAgent;

    @Deprecated
    private String lenderAuthorizedAgent;

    @Deprecated
    private String orderFeeRate;

    /**
     * 小贷利率
     */
    @Deprecated
    private String focusLoanFeeRate;

    /**
     * 小贷逾期罚息利率
     */
    private String focusLoanExceedFeeRate;

    /**
     * 小贷担保费
     */
    private String totalWarrantyFee;

    /**
     * 小贷担保期数
     */
    private Integer warrantyStage;


    /**
     * 还款卡卡号
     */
    @Deprecated
    private String repayCardNo;

    /**
     * 还款卡银行
     */
    @Deprecated
    private String repayCardBank;

    /**
     * 还款日
     */
    private String repayDay;

    /**
     * 资方成本
     */
    private String fundCostIntRate;

    /**
     * 申请金额
     */
    private Integer applyPrincipal;
    /**
     * 减免金额
     */
    private Integer reducePrincipal;

    private String couponType;

    private String cardAfterFour;

    @Deprecated
    private String product;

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
     * 闪付卡号后4位
     */
    private String flashPayTailNumber;

    /**
     * 闪付银行名称
     */
    private String flashPayBankName;

    /**
     * 闪付商户名称
     */
    private String flashPayMerchantName;

    /**
     * 闪付交易时间 tradeDate + tradeTime
     */
    private String flashPayTradeTime;

    /**
     * 闪付商品信息
     */
    private String flashPayGoodsName;

    /**
     * 优惠券生效类型
     * REDUCE("减免"),
     * REBATE("返现"),
     */
    private String couponEffectiveType;

    /**
     * 优惠券优惠金额(单位分)
     */
    private Integer couponAmount;

    /**
     * bizTypeTag
     */
    private String bizTypeTag;

    /**
     * 重转轻标识
     * "0" 非重转轻，"1" 重转轻
     */
    private String heavyToLight;

    /**
     * 权益产品编码
     */
    private String equityProductCd;

    /**
     * 权益 token
     */
    private String equityToken;

    /**
     * 权益hold开始时间
     */
    private Date equityHoldStartTime;

    /**
     * 权益hold结束时间
     */
    private Date equityHoldEndTime;

    /**
     * 资金放款担保模式
     */
    private String fundLendMode;

}
