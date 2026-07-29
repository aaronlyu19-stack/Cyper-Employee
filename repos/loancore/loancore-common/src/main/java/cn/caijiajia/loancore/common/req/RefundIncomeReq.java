package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 退款入账请求
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@ApiModel("退款入账请求对象")
@Accessors(chain = true)
public class RefundIncomeReq {

    /**
     * 借据号
     */
    @ApiModelProperty("借据号")
    @NotBlank(message="借据号不能为空")
    @JsonProperty
    private String billNo;

    /**
     * uid
     */
    @ApiModelProperty("uid")
    @NotBlank(message="uid不能为空")
    @JsonProperty
    private String uid;

    /**
     * 退款流水号
     */
    @ApiModelProperty("退款流水号")
    @NotBlank(message="退款流水号不能为空")
    @JsonProperty
    private String refundSerNo;

    /**
     * 应退金额
     */
    @ApiModelProperty("应退金额")
    @JsonProperty
    private BigDecimal schRefundAmt;

    /**
     * 实退金额
     */
    @ApiModelProperty("实退金额")
    @JsonProperty
    private BigDecimal refundAmt;

    /**
     * 退款成功渠道
     */
    @ApiModelProperty("退款成功渠道")
    @JsonProperty
    private String refundChannel;

    /**
     *交易时间
     */
    @ApiModelProperty("交易时间")
    @JsonProperty
    private Date transDate;

    /**
     * 退款类型
     */
    @ApiModelProperty("退款类型")
    @JsonProperty
    private String refundType;

    /**
     * 返现明细
     */
    @ApiModelProperty("返现明细")
    @JsonProperty
    private List<RebateDetail> rebateDetails = new ArrayList<>();

    /**
     * 返现分期
     */
    public static class RebateDetail {

        /**
         * 分期号
         */
        private String termId;
        /**
         * 期数
         */
        private Integer termNo;
        /**
         * 返现金额
         */
        private Integer rebateAmt;

    }

}
