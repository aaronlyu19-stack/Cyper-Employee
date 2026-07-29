package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <pre>
 * 更新预约线下还款明细请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("更新预约线下还款明细请求")
public class OfflineReserveDetailReq extends LockReqInfo {

    private static final long serialVersionUID = 6708587621805625907L;
    /**
     * 预约号
     */
    @ApiModelProperty("预约号")
    @Length(max = 45, message = "预约号长度不支持")
    @JsonProperty
    @NotBlank(message = "预约号不能为空")
    protected String reserveNo;
    /**
     * 还款金额
     */
    @ApiModelProperty("还款金额")
    @JsonProperty
    @NotNull(message = "预约还款金额不能为空")
    @DecimalMin(value="0", inclusive=false, message="预约还款金额（实际）必须大于0")
    protected Integer repayAmount;
    /**
     * 预约分期明细
     */
    @ApiModelProperty("预约分期明细")
    @JsonProperty
    @NotNull(message = "预约分期明细不能为空")
    @Valid
    protected List<ReserveDetail> reserveDetails;

    /**
     * 预约分期明细
     */
    @ApiModel("预约分期明细")
    public static class ReserveDetail {

        /**
         * 分期号
         */
        @ApiModelProperty("分期号")
        @JsonProperty
        @NotBlank(message = "预约分期号不能为空")
        protected String stagePlanNo;
        /**
         * 还款金额
         */
        @ApiModelProperty("还款金额")
        @JsonProperty
        @NotNull(message = "预约还款金额不能为空")
        @DecimalMin(value="0", message="预约还款金额（实际）必须大于等于0")
        protected Integer repayAmount;

        public String getStagePlanNo() {
            return stagePlanNo;
        }

        public void setStagePlanNo(String stagePlanNo) {
            this.stagePlanNo = stagePlanNo;
        }

        public Integer getRepayAmount() {
            return repayAmount;
        }

        public void setRepayAmount(Integer repayAmount) {
            this.repayAmount = repayAmount;
        }
    }

    public String getReserveNo() {
        return reserveNo;
    }

    public void setReserveNo(String reserveNo) {
        this.reserveNo = reserveNo;
    }

    public List<ReserveDetail> getReserveDetails() {
        return reserveDetails;
    }

    public void setReserveDetails(List<ReserveDetail> reserveDetails) {
        this.reserveDetails = reserveDetails;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }
}
