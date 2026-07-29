package cn.sunline.feignclient.model.yer;

import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.sunline.common.enums.Indicator;
import cn.sunline.feignclient.model.tfc.CouponFeign;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.TransStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.Valid;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 支付回调请求信息
 */
public class PushReqFeign extends ReqInfo implements Serializable {

    private static final long serialVersionUID = 5415843535427705783L;

    /**
     * 支付机构
     */
    @JsonProperty
    protected String payOrg;

    /**
     * 订单号
     */
    @JsonProperty
    protected String orderId;

    /**
     * 外部业务流水号
     */
    @JsonProperty
    @NotBlank(message = "外部业务流水号[exBizOrderId]不能为空")
    protected String exBizOrderId;

    /**
     * 资方名称
     */
    @JsonProperty
    protected String bank;

    /**
     * 资产ID
     */
    @JsonProperty
    protected String assetId;

    /**
     * 业务类型
     */
    @JsonProperty
    protected String lendFundCode;

    /**
     * 借款卡ID
     */
    @JsonProperty
    protected String bankCardId;

    /**
     * 算费方式
     */
    @JsonProperty
    protected String calculationMethod;

    /**
     * 交易金额
     */
    @JsonProperty
    protected Integer transAmt;

    /**
     * 成功日期
     */
    @JsonProperty
    @NotNull(message = "成功日期不能为空")
    protected Date dealTime;

    /**
     * 通道
     */
    @JsonProperty
    protected String channel;

    /**
     * 返回码
     */
    @JsonProperty
    @NotBlank(message = "返回码不能为空")
    protected String respCode;

    /**
     * 返回描述
     */
    @JsonProperty
    @NotBlank(message = "返回描述不能为空")
    protected String respDesc;

    /**
     * 外部交易流水号
     */
    @JsonProperty
    protected String exTxnSeq;

    /**
     * 交易工单类型
     */
    @JsonProperty
    protected String workOrderType;

    /**
     * 基准利率
     */
    @Digits(integer = 12, fraction = 8)
    @JsonProperty
    private BigDecimal interestRate;

    /**
     * 客户风险定价
     */
    @Digits(integer = 12, fraction = 8)
    @JsonProperty
    private BigDecimal riskIntRate;

    /**
     * 资金方靠档利率
     */
    @Digits(integer = 12, fraction = 8)
    @JsonProperty
    private BigDecimal fundDepIntRate;

    /**
     * 资金方成本利率
     */
    @Digits(integer = 12, fraction = 8)
    @JsonProperty
    private BigDecimal fundCostIntRate;

    /**
     * 借据号
     */
    @JsonProperty
    protected String billNo;

    /**
     * 合同号
     */
    @JsonProperty
    protected String contrNo;

    /**
     * 还款计划列表
     */
    @Valid
    @JsonProperty
    protected List<ScheduleReqFeign> scheduleList;

    /**
     * 优惠券信息信息
     */
    @JsonProperty
    protected CouponFeign coupon;

    @JsonProperty
    protected LoanConfigs loanConfigs;
    /**
     * 营销金额
     */
    @JsonProperty
    private Integer marketingAmt;
    /**
     * 用户真实借款本金
     */
    @JsonProperty
    private Integer applyPrincipal;

    /**
     * 外部风险机构
     */
    @JsonProperty
    private String outerRiskCode;

    @ApiModelProperty("合作主体")
    @JsonProperty
    private String collaborativeEntity;
    @ApiModelProperty("反担保主体")
    @JsonProperty
    private String reverseGuaranteeEntity;
    @ApiModelProperty("联合反担保主体")
    @JsonProperty
    private String unionMasterReverseGuaranteeEntity;
    @ApiModelProperty("联合担保联合反担保主体")
    @JsonProperty
    private String unionUnionReverseGuaranteeEntity;

    /**
     * 是否为联合贷
     * Y:是
     * N:否
     */
    @ApiModelProperty(value = "是否为联合贷")
    @JsonProperty
    private Indicator jointLoan;

    /**
     * 是否为AMC放款
     * Y:是
     * N:否
     */
    @ApiModelProperty(value = "是否为AMC放款")
    @JsonProperty
    private Indicator whetherAmc;
    /**
     * amc主体
     */
    @ApiModelProperty(value = "amc主体")
    @JsonProperty
    private String amcCompany;


    @ApiModelProperty("子还款计划列表")
    @Valid
    @JsonProperty
    private List<SubLoanReqFeign> subLoanList;

    public List<SubLoanReqFeign> getSubLoanList() {
        return subLoanList;
    }

    public void setSubLoanList(List<SubLoanReqFeign> subLoanList) {
        this.subLoanList = subLoanList;
    }

    public Indicator getJointLoan() {
        return jointLoan;
    }

    public void setJointLoan(Indicator jointLoan) {
        this.jointLoan = jointLoan;
    }

    public String getOuterRiskCode() {
        return outerRiskCode;
    }

    public void setOuterRiskCode(String outerRiskCode) {
        this.outerRiskCode = outerRiskCode;
    }


    public PushReqFeign() {
    }

    public PushReqFeign(PayReqFeign req) {
        this.payOrg = req.getPayOrg();
        this.orderId = req.getOrderId();
        this.transAmt = req.getTransAmt();
    }

    public void put(String channel, String respCode, String respDesc) {
        this.channel = channel;
        this.respCode = respCode;
        this.respDesc = respDesc;
    }

    public void put(String channel, TransStatus status, String respCode, String respDesc) {
        this.channel = channel;
        this.respCode = respCode;
        this.respDesc = respDesc;
    }

    public String getPayOrg() {
        return payOrg;
    }

    public void setPayOrg(String payOrg) {
        this.payOrg = payOrg;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getExBizOrderId() {
        return exBizOrderId;
    }

    public void setExBizOrderId(String exBizOrderId) {
        this.exBizOrderId = exBizOrderId;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getLendFundCode() {
        return lendFundCode;
    }

    public void setLendFundCode(String lendFundCode) {
        this.lendFundCode = lendFundCode;
    }

    public String getBankCardId() {
        return bankCardId;
    }

    public void setBankCardId(String bankCardId) {
        this.bankCardId = bankCardId;
    }

    public String getCalculationMethod() {
        return calculationMethod;
    }

    public void setCalculationMethod(String calculationMethod) {
        this.calculationMethod = calculationMethod;
    }

    public Integer getTransAmt() {
        return transAmt;
    }

    public void setTransAmt(Integer transAmt) {
        this.transAmt = transAmt;
    }

    public Date getDealTime() {
        return dealTime;
    }

    public void setDealTime(Date dealTime) {
        this.dealTime = dealTime;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getRespCode() {
        return respCode;
    }

    public void setRespCode(String respCode) {
        this.respCode = respCode;
    }

    public String getRespDesc() {
        return respDesc;
    }

    public void setRespDesc(String respDesc) {
        this.respDesc = respDesc;
    }

    public String getExTxnSeq() {
        return exTxnSeq;
    }

    public void setExTxnSeq(String exTxnSeq) {
        this.exTxnSeq = exTxnSeq;
    }

    public String getWorkOrderType() {
        return workOrderType;
    }

    public void setWorkOrderType(String workOrderType) {
        this.workOrderType = workOrderType;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public BigDecimal getRiskIntRate() {
        return riskIntRate;
    }

    public void setRiskIntRate(BigDecimal riskIntRate) {
        this.riskIntRate = riskIntRate;
    }

    public BigDecimal getFundDepIntRate() {
        return fundDepIntRate;
    }

    public void setFundDepIntRate(BigDecimal fundDepIntRate) {
        this.fundDepIntRate = fundDepIntRate;
    }

    public BigDecimal getFundCostIntRate() {
        return fundCostIntRate;
    }

    public void setFundCostIntRate(BigDecimal fundCostIntRate) {
        this.fundCostIntRate = fundCostIntRate;
    }

    public String getBillNo() {
        return billNo;
    }

    public Integer getApplyPrincipal() {
        return applyPrincipal;
    }

    public void setApplyPrincipal(Integer applyPrincipal) {
        this.applyPrincipal = applyPrincipal;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }

    public List<ScheduleReqFeign> getScheduleList() {
        return scheduleList;
    }

    public void setScheduleList(List<ScheduleReqFeign> scheduleList) {
        this.scheduleList = scheduleList;
    }

    public CouponFeign getCoupon() {
        return coupon;
    }

    public void setCoupon(CouponFeign coupon) {
        this.coupon = coupon;
    }

    public LoanConfigs getLoanConfigs() {
        return loanConfigs;
    }

    public void setLoanConfigs(LoanConfigs loanConfigs) {
        this.loanConfigs = loanConfigs;
    }

    public Integer getMarketingAmt() {
        return marketingAmt;
    }

    public void setMarketingAmt(Integer marketingAmt) {
        this.marketingAmt = marketingAmt;
    }

    @Override
    public String toString() {
        return ReflectionToStringBuilder.toString(this, ToStringStyle.SHORT_PREFIX_STYLE);
    }

    public String getCollaborativeEntity() {
        return collaborativeEntity;
    }

    public void setCollaborativeEntity(String collaborativeEntity) {
        this.collaborativeEntity = collaborativeEntity;
    }

    public String getReverseGuaranteeEntity() {
        return reverseGuaranteeEntity;
    }

    public void setReverseGuaranteeEntity(String reverseGuaranteeEntity) {
        this.reverseGuaranteeEntity = reverseGuaranteeEntity;
    }

    public String getUnionMasterReverseGuaranteeEntity() {
        return unionMasterReverseGuaranteeEntity;
    }

    public void setUnionMasterReverseGuaranteeEntity(String unionMasterReverseGuaranteeEntity) {
        this.unionMasterReverseGuaranteeEntity = unionMasterReverseGuaranteeEntity;
    }

    public String getUnionUnionReverseGuaranteeEntity() {
        return unionUnionReverseGuaranteeEntity;
    }

    public void setUnionUnionReverseGuaranteeEntity(String unionUnionReverseGuaranteeEntity) {
        this.unionUnionReverseGuaranteeEntity = unionUnionReverseGuaranteeEntity;
    }

    public Indicator getWhetherAmc() {
        return whetherAmc;
    }

    public void setWhetherAmc(Indicator whetherAmc) {
        this.whetherAmc = whetherAmc;
    }

    public String getAmcCompany() {
        return amcCompany;
    }

    public void setAmcCompany(String amcCompany) {
        this.amcCompany = amcCompany;
    }
}
