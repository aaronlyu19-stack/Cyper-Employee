package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import cn.sunline.cls.param.enums.TradeType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.DecimalMin;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 线下预约还款请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("线下预约还款请求")
public class OfflineReserveRepayReq extends LockReqInfo {

    private static final long serialVersionUID = -8455169459832100936L;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @Length(max = 36, message = "用户id长度不支持")
    @JsonProperty
    protected String uid;
    /**
     * 姓名
     */
    @ApiModelProperty("姓名")
    @Length(max = 100, message = "姓名长度不支持")
    @JsonProperty
    protected String name;
    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    @Length(max = 20, message = "手机号长度不支持")
    @JsonProperty
    protected String mobile;
    /**
     * 预约号
     */
    @ApiModelProperty("预约号")
    @Length(max = 45, message = "预约号长度不支持")
    @JsonProperty
    protected String reserveNo;
    /**
     * 预约渠道
     */
    @ApiModelProperty("预约渠道")
    @Length(max = 20, message = "预约渠道长度不支持")
    @JsonProperty
    protected String reserveChannel;
    /**
     * 预约时间
     */
    @ApiModelProperty("预约时间")
    @JsonProperty
    protected Date reserveDate;
    /**
     * 预约状态
     *
     * @see cn.sunline.cls.param.enums.ReserveStatus
     */
    @ApiModelProperty("预约状态")
    @Length(max = 20, message = "预约状态长度不支持")
    @JsonProperty
    protected String reserveStatus;
    /**
     * 应还金额
     */
    @ApiModelProperty("应还金额")
    @JsonProperty
    protected Integer amount;
    /**
     * 还款金额
     */
    @ApiModelProperty("还款金额")
    @JsonProperty
    protected Integer repayAmount;
    /**
     * 预约分期明细
     */
    @ApiModelProperty("预约分期明细")
    @JsonProperty
    protected List<ReserveTerm> reserveTerms;
    /**
     * 是否帐务调整
     *
     * @see cn.sunline.cls.param.enums.AccountAdjust
     */
    @ApiModelProperty("是否帐务调整")
    @JsonProperty
    @Length(max = 20, message = "是否账务调整长度不支持")
    protected String isAccountAdjust;
    /**
     * 调账方向
     */
    @ApiModelProperty("调账方向")
    @Length(max = 15, message = "调账方向长度不支持")
    @JsonProperty
    protected String accountAdjustType;
    /**
     * 调账金额
     */
    @ApiModelProperty("调账金额")
    @JsonProperty
    protected Integer accountAdjustAmount;
    /**
     * 调账原因
     */
    @ApiModelProperty("调账原因")
    @Length(max = 256, message = "调账原因长度不支持")
    @JsonProperty
    protected String accountAdjustReason;
    /**
     * 调账组
     */
    @ApiModelProperty("调账组")
    @Length(max = 100, message = "调账组长度不支持")
    @JsonProperty
    protected String adjustGroup;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Length(max = 256, message = "备注长度不支持")
    @JsonProperty
    protected String remark;
    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    @Length(max = 36, message = "操作人长度不支持")
    @JsonProperty
    protected String operator;
    /**
     * 扩展参数
     */
    @ApiModelProperty("扩展参数")
    @JsonProperty
    protected String extend;
    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @Length(max = 36, message = "创建人长度不支持")
    @JsonProperty
    protected String createdId;
    /**
     * 当前预约状态
     */
    @ApiModelProperty("当前预约状态")
    @Length(max = 20, message = "当前预约状态长度不支持")
    @JsonProperty
    protected String currentReserveStatus;
    /**
     * 错误码
     */
    @ApiModelProperty("错误码")
    @Length(max = 100, message = "错误码长度不支持")
    @JsonProperty
    protected String errorCode;
    /**
     * 错误信息
     */
    @ApiModelProperty("错误信息")
    @Length(max = 500, message = "错误信息长度不支持")
    @JsonProperty
    protected String errorMsg;
    /**
     * 是否部分还款：Y、N
     */
    @ApiModelProperty("是否部分还款")
    @Length(max = 20, message = "是否部分还款长度不支持")
    @JsonProperty
    protected String parRepaymentFlag;
    /**
     * 依赖预约单号
     */
    @ApiModelProperty("依赖预约单号")
    @Length(max = 45, message = "依赖预约单号长度不支持")
    @JsonProperty
    protected String superiorReserveNo;
    /**
     * 预约单提交金额
     */
    @ApiModelProperty("预约单提交金额")
    @JsonProperty
    @DecimalMin(value="0", message="预约单提交金额必须大于等于0")
    protected Integer submitAmount;
    /**
     * 交易类型
     * ORDER-订单，STMT-账单
     * @see TradeType
     */
    @ApiModelProperty("交易类型")
    @JsonProperty
    protected String tradeType;
    /**
     * 账期号
     * 交易类型为STMT必传
     */
    @ApiModelProperty("账期号")
    @JsonProperty
    protected List<String> stmtNos;

    /**
     * 预约分期明细
     */
    @ApiModel("预约分期明细")
    public static class ReserveTerm {

        /**
         * 订单号
         */
        @ApiModelProperty("订单号")
        @Length(max = 45, message = "订单号长度不支持")
        @JsonProperty
        protected String orderNo;
        /**
         * 分期号
         */
        @ApiModelProperty("分期号")
        @Length(max = 45, message = "分期号长度不支持")
        @JsonProperty
        protected String stagePlanNo;
        /**
         * 期数
         */
        @ApiModelProperty("期数")
        @JsonProperty
        protected Integer stageNo;
        /**
         * 应还金额
         */
        @ApiModelProperty("应还金额")
        @JsonProperty
        protected Integer amount;
        /**
         * 还款金额
         */
        @ApiModelProperty("还款金额")
        @JsonProperty
        protected Integer repayAmount;
        /**
         * 还款日期
         */
        @ApiModelProperty("还款日期")
        @JsonProperty
        protected Date repayDate;
        /**
         * 扩展参数
         */
        @ApiModelProperty("扩展参数")
        @JsonProperty
        protected String extend;
        /**
         * 账期
         */
        @ApiModelProperty("账期")
        @JsonProperty
        protected String stmtNo;

        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public String getStagePlanNo() {
            return stagePlanNo;
        }

        public void setStagePlanNo(String stagePlanNo) {
            this.stagePlanNo = stagePlanNo;
        }

        public Integer getStageNo() {
            return stageNo;
        }

        public void setStageNo(Integer stageNo) {
            this.stageNo = stageNo;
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

        public Date getRepayDate() {
            return repayDate;
        }

        public void setRepayDate(Date repayDate) {
            this.repayDate = repayDate;
        }

        public String getExtend() {
            return extend;
        }

        public void setExtend(String extend) {
            this.extend = extend;
        }

        public String getStmtNo() {
            return stmtNo;
        }

        public void setStmtNo(String stmtNo) {
            this.stmtNo = stmtNo;
        }
    }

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

    public List<ReserveTerm> getReserveTerms() {
        return reserveTerms;
    }

    public void setReserveTerms(List<ReserveTerm> reserveTerms) {
        this.reserveTerms = reserveTerms;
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

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getReserveNo() {
        return reserveNo;
    }

    public void setReserveNo(String reserveNo) {
        this.reserveNo = reserveNo;
    }

    public String getReserveStatus() {
        return reserveStatus;
    }

    public void setReserveStatus(String reserveStatus) {
        this.reserveStatus = reserveStatus;
    }

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
    }

    public String getCreatedId() {
        return createdId;
    }

    public void setCreatedId(String createdId) {
        this.createdId = createdId;
    }

    public String getCurrentReserveStatus() {
        return currentReserveStatus;
    }

    public void setCurrentReserveStatus(String currentReserveStatus) {
        this.currentReserveStatus = currentReserveStatus;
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

    public String getAdjustGroup() {
        return adjustGroup;
    }

    public void setAdjustGroup(String adjustGroup) {
        this.adjustGroup = adjustGroup;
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

    public List<String> getStmtNos() {
        return stmtNos;
    }

    public void setStmtNos(List<String> stmtNos) {
        this.stmtNos = stmtNos;
    }
}
