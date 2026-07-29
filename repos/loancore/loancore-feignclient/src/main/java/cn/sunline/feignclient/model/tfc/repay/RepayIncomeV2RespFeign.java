package cn.sunline.feignclient.model.tfc.repay;

import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 还款入账响应体
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "还款入账响应体")
public class RepayIncomeV2RespFeign extends RespInfo {
    private static final long serialVersionUID = 1L;

    public static final String SUCCESS_REPAY_STATUS = "成功";

    /**
     * 响应成功标识
     *
     * @see SuccessType
     */
    @ApiModelProperty("响应成功标识 Y|成功 N|失败")
    @JsonProperty
    private String successInd;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @JsonProperty
    private String uid;
    /**
     * 还款总金额
     */
    @ApiModelProperty(value = "还款总金额")
    @JsonProperty
    private Integer repayAmount;
    /**
     * 实际入账总金额
     */
    @ApiModelProperty(value = "实际入账总金额")
    @JsonProperty
    private Integer incomeAmount;
    /**
     * 还款入账状态
     */
    @ApiModelProperty(value = "还款入账状态")
    @JsonProperty
    private String repayStatus;
    /**
     * 入账时间
     */
    @ApiModelProperty(value = "入账时间")
    @JsonProperty
    private Date incomeDate;
    /**
     * 结清账期列表
     */
    @ApiModelProperty(value = "结清账期列表")
    @JsonProperty
    private List<String> settleStmtList;
    /**
     * 还款结清订单信息
     */
    @ApiModelProperty(value = "还款结清订单信息")
    @JsonProperty
    private List<String> settleLoanList;
    /**
     * 还款结清分期信息
     */
    @ApiModelProperty(value = "还款结清分期信息")
    @JsonProperty
    private List<String> settleTermList;
    /**
     * 还款入账试算信息
     */
    @ApiModelProperty(value = "还款入账试算信息")
    @JsonProperty
    private RepayIncomeTrialFeign repayIncomeTrial;
    /**
     * 是否幂等入账
     */
    @ApiModelProperty(value = "是否幂等入账")
    @JsonProperty
    private Boolean repayIdempotent =false;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

    public Integer getIncomeAmount() {
        return incomeAmount;
    }

    public void setIncomeAmount(Integer incomeAmount) {
        this.incomeAmount = incomeAmount;
    }

    public String getRepayStatus() {
        return repayStatus;
    }

    public void setRepayStatus(String repayStatus) {
        this.repayStatus = repayStatus;
    }

    public Date getIncomeDate() {
        return incomeDate;
    }

    public void setIncomeDate(Date incomeDate) {
        this.incomeDate = incomeDate;
    }

    public List<String> getSettleStmtList() {
        return settleStmtList;
    }

    public void setSettleStmtList(List<String> settleStmtList) {
        this.settleStmtList = settleStmtList;
    }

    public List<String> getSettleLoanList() {
        return settleLoanList;
    }

    public void setSettleLoanList(List<String> settleLoanList) {
        this.settleLoanList = settleLoanList;
    }

    public List<String> getSettleTermList() {
        return settleTermList;
    }

    public void setSettleTermList(List<String> settleTermList) {
        this.settleTermList = settleTermList;
    }

    public String getSuccessInd() {
        return successInd;
    }

    public void setSuccessInd(String successInd) {
        this.successInd = successInd;
    }

    public RepayIncomeTrialFeign getRepayIncomeTrial() {
        return repayIncomeTrial;
    }

    public void setRepayIncomeTrial(RepayIncomeTrialFeign repayIncomeTrial) {
        this.repayIncomeTrial = repayIncomeTrial;
    }

    public Boolean getRepayIdempotent() {
        return repayIdempotent;
    }

    public void setRepayIdempotent(Boolean repayIdempotent) {
        this.repayIdempotent = repayIdempotent;
    }
}
