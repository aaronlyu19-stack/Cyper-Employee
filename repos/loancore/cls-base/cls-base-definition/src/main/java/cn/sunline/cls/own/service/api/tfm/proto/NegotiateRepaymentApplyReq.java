package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 10:37
 */
@ApiModel("协商还款申请请求")
public class NegotiateRepaymentApplyReq extends LockReqInfo {

    private static final long serialVersionUID = -1619752694445707321L;

    @ApiModelProperty("订单号")
    @JsonProperty
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("协商还款金额")
    @JsonProperty
    @NotNull(message = "协商还款金额不能为空")
    @DecimalMin(value="0", inclusive=false, message="协商还款金额必须大于0")
    private Integer negotiateAmount;

    @ApiModelProperty("协商还款期数")
    @JsonProperty
    @NotNull(message = "协商还款期数不能为空")
    @DecimalMin(value="0", inclusive=false, message="协商还款期数必须大于0")
    private Integer negotiateStage;

    @ApiModelProperty("首次还款日期")
    @JsonProperty
    @NotNull(message = "首次还款日期不能为空")
    private Date firstRepaymentDate;

    @ApiModelProperty("申请流水号")
    @JsonProperty
    @NotNull(message = "申请流水号不能为空")
    private String bizSerial;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getNegotiateAmount() {
        return negotiateAmount;
    }

    public void setNegotiateAmount(Integer negotiateAmount) {
        this.negotiateAmount = negotiateAmount;
    }

    public Integer getNegotiateStage() {
        return negotiateStage;
    }

    public void setNegotiateStage(Integer negotiateStage) {
        this.negotiateStage = negotiateStage;
    }

    public Date getFirstRepaymentDate() {
        return firstRepaymentDate;
    }

    public void setFirstRepaymentDate(Date firstRepaymentDate) {
        this.firstRepaymentDate = firstRepaymentDate;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }
}
