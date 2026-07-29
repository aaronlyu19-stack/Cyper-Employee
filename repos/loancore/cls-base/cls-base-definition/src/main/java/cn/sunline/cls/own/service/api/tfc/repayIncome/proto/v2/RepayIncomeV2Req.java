package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.sunline.cls.own.service.api.common.LockReqInfo;
import cn.sunline.cls.param.enums.RepayExtraKey;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款锁分期请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "还款入账请求体")
public class RepayIncomeV2Req extends LockReqInfo {
    private static final long serialVersionUID = 1L;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotBlank(message = "用户id不能为空")
    @JsonProperty
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 还款流水号
     */
    @ApiModelProperty("还款流水号")
    @NotBlank(message = "还款流水号不能为空")
    @JsonProperty
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String origExtBizOrderId;
    /**
     * 还款日期
     */
    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    @JsonProperty
    private Date repayDate;
    /**
     * 还款总金额
     */
    @ApiModelProperty("还款总金额")
    @NotNull(message = "还款总金额不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "还款总金额必须大于0")
    @JsonProperty
    private Integer totalAmount;
    /**
     * 可用溢缴金额
     */
    @ApiModelProperty("可用溢缴金额")
    @JsonProperty
    private Integer overPayAmount;
    /**
     * 优惠券信息
     */
    @ApiModelProperty("优惠券信息")
    @JsonProperty
    private RepayCoupon repayCoupon;
    /**
     * 订单还款相关配置
     */
    @ApiModelProperty("订单还款相关配置")
    @JsonProperty
    private Map<String, OrderConfigsBo> orderConfigsBoMap;
    /**
     * 还款账期
     */
    @ApiModelProperty("还款账期")
    @JsonProperty
    private List<String> repayStmts;
    /**
     * 还款订单信息
     */
    @ApiModelProperty("还款订单信息")
    @JsonProperty
    private List<RepayLoanInfo> repayLoanInfos;
    /**
     * 扣款入账明细(试算前)
     */
    @ApiModelProperty("扣款入账明细(试算前)")
    @JsonProperty
    private List<IncomeDetail> incomeDetails;
    /**
     * 还款扩展信息
     * @see RepayExtraKey
     */
    @ApiModelProperty("还款扩展信息")
    @JsonProperty
    private Map<String, String> repayExtraInfo;
    /**
     * 扣款入账明细(试算后)
     */
    @ApiModelProperty("扣款入账明细(试算后)")
    @JsonProperty
    private List<RepaymentDetail> repaymentDetails;

    @ApiModelProperty("还款后订单终态信息")
    @JsonProperty
    private Map<String,RepaymentLoanResult> repaymentLoanResults;

    @ApiModelProperty("还款后订单终态信息(新)")
    @JsonProperty
    private Map<String,RepaymentLoanResult> repaymentLoanResultsNew;

    /**
     * 还款入账试算
     */
    @ApiModelProperty("还款入账试算")
    @JsonProperty
    private Boolean incomeTrial = false;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOrigExtBizOrderId() {
        return origExtBizOrderId;
    }

    public void setOrigExtBizOrderId(String origExtBizOrderId) {
        this.origExtBizOrderId = origExtBizOrderId;
    }

    public Date getRepayDate() {
        return repayDate;
    }

    public void setRepayDate(Date repayDate) {
        this.repayDate = repayDate;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<IncomeDetail> getIncomeDetails() {
        return incomeDetails;
    }

    public void setIncomeDetails(List<IncomeDetail> incomeDetails) {
        this.incomeDetails = incomeDetails;
    }

    public Integer getOverPayAmount() {
        return overPayAmount;
    }

    public void setOverPayAmount(Integer overPayAmount) {
        this.overPayAmount = overPayAmount;
    }

    public Map<String, OrderConfigsBo> getOrderConfigsBoMap() {
        return orderConfigsBoMap;
    }

    public void setOrderConfigsBoMap(Map<String, OrderConfigsBo> orderConfigsBoMap) {
        this.orderConfigsBoMap = orderConfigsBoMap;
    }

    public List<String> getRepayStmts() {
        return repayStmts;
    }

    public void setRepayStmts(List<String> repayStmts) {
        this.repayStmts = repayStmts;
    }

    public List<RepayLoanInfo> getRepayLoanInfos() {
        return repayLoanInfos;
    }

    public void setRepayLoanInfos(List<RepayLoanInfo> repayLoanInfos) {
        this.repayLoanInfos = repayLoanInfos;
    }

    public RepayCoupon getRepayCoupon() {
        return repayCoupon;
    }

    public void setRepayCoupon(RepayCoupon repayCoupon) {
        this.repayCoupon = repayCoupon;
    }

    public Map<String, String> getRepayExtraInfo() {
        return repayExtraInfo;
    }

    public void setRepayExtraInfo(Map<String, String> repayExtraInfo) {
        this.repayExtraInfo = repayExtraInfo;
    }

    public List<RepaymentDetail> getRepaymentDetails() {
        return repaymentDetails;
    }

    public void setRepaymentDetails(List<RepaymentDetail> repaymentDetails) {
        this.repaymentDetails = repaymentDetails;
    }

    public Boolean getIncomeTrial() {
        return incomeTrial;
    }

    public void setIncomeTrial(Boolean incomeTrial) {
        this.incomeTrial = incomeTrial;
    }

    public Map<String, RepaymentLoanResult> getRepaymentLoanResults() {
        return repaymentLoanResults;
    }

    public void setRepaymentLoanResults(Map<String, RepaymentLoanResult> repaymentLoanResults) {
        this.repaymentLoanResults = repaymentLoanResults;
    }

    public Map<String, RepaymentLoanResult> getRepaymentLoanResultsNew() {
        return repaymentLoanResultsNew;
    }

    public void setRepaymentLoanResultsNew(Map<String, RepaymentLoanResult> repaymentLoanResultsNew) {
        this.repaymentLoanResultsNew = repaymentLoanResultsNew;
    }
}
