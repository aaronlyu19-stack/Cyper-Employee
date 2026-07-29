package cn.sunline.cls.own.service.api.tfc.repay.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * <pre>
 * 线下预约还款预约信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/24
 */
@ApiModel("线下预约还款预约信息")
public class OfflineRepayReserveInfoItem {

    @ApiModelProperty("用户id")
    @JsonProperty
    private String uid;

    @ApiModelProperty("用户名")
    @JsonProperty
    private String name;

    @ApiModelProperty("手机")
    @JsonProperty
    private String mobile;

    @ApiModelProperty("预约单号")
    @JsonProperty
    private String reserveNo;

    @ApiModelProperty("预约渠道")
    @JsonProperty
    private String reserveChannel;

    @ApiModelProperty("预约日期")
    @JsonProperty
    private Date reserveDate;

    @ApiModelProperty("预约状态")
    @JsonProperty
    private String reserveStatus;

    @ApiModelProperty("应还金额")
    @JsonProperty
    private Integer amount;

    @ApiModelProperty("实还金额")
    @JsonProperty
    private Integer repayAmount;

    @ApiModelProperty("是否调账")
    @JsonProperty
    private String isAccountAdjust;

    @ApiModelProperty("调账方向")
    @JsonProperty
    private String accountAdjustType;

    @ApiModelProperty("调账金额")
    @JsonProperty
    private Integer accountAdjustAmount;

    @ApiModelProperty("调账原因")
    @JsonProperty
    private String accountAdjustReason;

    @ApiModelProperty("调账组")
    @JsonProperty
    protected String adjustGroup;

    @ApiModelProperty("备注")
    @JsonProperty
    private String remark;

    @ApiModelProperty("扩展字段")
    @JsonProperty
    private String extend;

    @ApiModelProperty("创建人的uid")
    @JsonProperty
    private String creatorId;

    @ApiModelProperty("操作人")
    @JsonProperty
    private String operator;

    @ApiModelProperty("错误码")
    @JsonProperty
    private String errorCode;

    @ApiModelProperty("错误信息")
    @JsonProperty
    private String errorMsg;

    @ApiModelProperty("是否部分还款")
    @JsonProperty
    protected String parRepaymentFlag;

    @ApiModelProperty("依赖预约单号")
    @JsonProperty
    protected String superiorReserveNo;

    @ApiModelProperty("预约单提交金额")
    @JsonProperty
    protected Integer submitAmount;

    @ApiModelProperty("交易类型")
    @JsonProperty
    protected String tradeType;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getReserveNo() {
        return reserveNo;
    }

    public void setReserveNo(String reserveNo) {
        this.reserveNo = reserveNo;
    }

    public String getReserveChannel() {
        return reserveChannel;
    }

    public void setReserveChannel(String reserveChannel) {
        this.reserveChannel = reserveChannel;
    }

    public Date getReserveDate() {
        return reserveDate;
    }

    public void setReserveDate(Date reserveDate) {
        this.reserveDate = reserveDate;
    }

    public String getReserveStatus() {
        return reserveStatus;
    }

    public void setReserveStatus(String reserveStatus) {
        this.reserveStatus = reserveStatus;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

    public String getIsAccountAdjust() {
        return isAccountAdjust;
    }

    public void setIsAccountAdjust(String isAccountAdjust) {
        this.isAccountAdjust = isAccountAdjust;
    }

    public String getAccountAdjustType() {
        return accountAdjustType;
    }

    public void setAccountAdjustType(String accountAdjustType) {
        this.accountAdjustType = accountAdjustType;
    }

    public Integer getAccountAdjustAmount() {
        return accountAdjustAmount;
    }

    public void setAccountAdjustAmount(Integer accountAdjustAmount) {
        this.accountAdjustAmount = accountAdjustAmount;
    }

    public String getAccountAdjustReason() {
        return accountAdjustReason;
    }

    public void setAccountAdjustReason(String accountAdjustReason) {
        this.accountAdjustReason = accountAdjustReason;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getAdjustGroup() {
        return adjustGroup;
    }

    public void setAdjustGroup(String adjustGroup) {
        this.adjustGroup = adjustGroup;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public String getParRepaymentFlag() {
        return parRepaymentFlag;
    }

    public void setParRepaymentFlag(String parRepaymentFlag) {
        this.parRepaymentFlag = parRepaymentFlag;
    }

    public String getSuperiorReserveNo() {
        return superiorReserveNo;
    }

    public void setSuperiorReserveNo(String superiorReserveNo) {
        this.superiorReserveNo = superiorReserveNo;
    }

    public Integer getSubmitAmount() {
        return submitAmount;
    }

    public void setSubmitAmount(Integer submitAmount) {
        this.submitAmount = submitAmount;
    }

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }
}
