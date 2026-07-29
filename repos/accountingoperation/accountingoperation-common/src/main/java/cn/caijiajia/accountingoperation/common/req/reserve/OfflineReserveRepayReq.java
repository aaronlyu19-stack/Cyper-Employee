package cn.caijiajia.accountingoperation.common.req.reserve;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.DecimalMin;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveRepayReq implements Serializable {
    private static final long serialVersionUID = -2075640273472230516L;

    @ApiModelProperty("用户id")
    @Length(max = 36, message = "用户id长度不支持")
    protected String uid;

    @ApiModelProperty("姓名")
    @Length(max = 100, message = "姓名长度不支持")
    protected String name;

    @ApiModelProperty("手机号")
    @Length(max = 20, message = "手机号长度不支持")
    protected String mobile;

    @ApiModelProperty("预约号")
    @Length(max = 45, message = "预约号长度不支持")
    protected String reserveNo;

    @ApiModelProperty("预约渠道")
    @Length(max = 20, message = "预约渠道长度不支持")
    protected String reserveChannel;
    @ApiModelProperty("预约时间")
    protected Date reserveDate;

    @ApiModelProperty("预约状态")
    @Length(max = 20, message = "预约状态长度不支持")
    protected String reserveStatus;
    @ApiModelProperty("应还金额")
    protected Integer amount;
    @ApiModelProperty("还款金额")
    protected Integer repayAmount;
    @ApiModelProperty("预约分期明细")
    protected List<ReserveTerm> reserveTerms;

    @ApiModelProperty("是否帐务调整")
    @Length(max = 20, message = "是否账务调整长度不支持")
    protected String isAccountAdjust;

    @ApiModelProperty("调账方向")
    @Length(max = 15, message = "调账方向长度不支持")
    protected String accountAdjustType;
    @ApiModelProperty("调账金额")
    protected Integer accountAdjustAmount;

    @ApiModelProperty("调账原因")
    @Length(max = 256, message = "调账原因长度不支持")
    protected String accountAdjustReason;
    @ApiModelProperty("调账组")
    @Length(
            max = 100,
            message = "调账组长度不支持"
    )
    protected String adjustGroup;

    @ApiModelProperty("备注")
    @Length(max = 256, message = "备注长度不支持")
    protected String remark;

    @ApiModelProperty("操作人")
    @Length(max = 36, message = "操作人长度不支持")
    protected String operator;

    @ApiModelProperty("外部操作人")
    @Length(max = 32, message = "外部操作人长度不支持")
    private String extraOperator;

    @ApiModelProperty("扩展参数")
    protected String extend;

    @ApiModelProperty("创建人")
    @Length(max = 36, message = "创建人长度不支持")
    protected String createdId;

    @ApiModelProperty("当前预约状态")
    @Length(max = 20, message = "当前预约状态长度不支持")
    protected String currentReserveStatus;

    @ApiModelProperty("错误码")
    @Length(max = 100, message = "错误码长度不支持")
    protected String errorCode;

    @ApiModelProperty("错误信息")
    @Length(max = 500, message = "错误信息长度不支持")
    protected String errorMsg;

    @ApiModelProperty("是否部分还款")
    @Length(max = 20, message = "是否部分还款长度不支持")
    protected String parRepaymentFlag;

    @ApiModelProperty("依赖预约单号")
    @Length(max = 45, message = "依赖预约单号长度不支持")
    protected String superiorReserveNo;

    @ApiModelProperty("预约单提交金额")
    @DecimalMin(value = "0", message = "预约单提交金额必须大于等于0")
    protected Integer submitAmount;

    @ApiModelProperty("交易类型")
    protected String tradeType;

    @ApiModelProperty("账期号")
    protected List<String> stmtNos;

    @ApiModel("预约分期明细")
    @Data
    public static class ReserveTerm {
        @ApiModelProperty("订单号")
        @Length(max = 45, message = "订单号长度不支持")
        protected String orderNo;

        @ApiModelProperty("分期号")
        @Length(max = 45, message = "分期号长度不支持")
        protected String stagePlanNo;

        @ApiModelProperty("期数")
        protected Integer stageNo;
        @ApiModelProperty("应还金额")
        protected Integer amount;
        @ApiModelProperty("还款金额")
        protected Integer repayAmount;
        @ApiModelProperty("还款日期")
        protected Date repayDate;
        @ApiModelProperty("扩展参数")
        protected String extend;
        @ApiModelProperty("账期")
        protected String stmtNo;
    }

}
