package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.common.annotation.LogicalName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * <pre>
 * 线下预约还款查询预约明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/24
 */
@ApiModel("线下预约还款查询预约明细")
public class OfflineRepayReserveDetailItem {

    @ApiModelProperty("预约单号")
    @JsonProperty
    private String reserveNo;

    @ApiModelProperty("订单号")
    @JsonProperty
    private String orderNo;

    @ApiModelProperty("分期号")
    @JsonProperty
    private String stagePlanNo;

    @ApiModelProperty("期数")
    @JsonProperty
    private Integer stageNo;

    @ApiModelProperty("应还金额")
    @JsonProperty
    private Integer amount;

    @ApiModelProperty("实还金额")
    @JsonProperty
    private Integer repayAmount;

    @LogicalName("还款日期")
    @JsonProperty
    private Date repayDate;

    @ApiModelProperty("扩展字段")
    @JsonProperty
    private String extend;

    @ApiModelProperty("账期")
    @JsonProperty
    protected String stmtNo;

    public String getReserveNo() {
        return reserveNo;
    }

    public void setReserveNo(String reserveNo) {
        this.reserveNo = reserveNo;
    }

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
