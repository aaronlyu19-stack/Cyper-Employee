package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <pre>
 * 试算分期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("试算分期")
@Accessors(chain = true)
public class JointSubTermTrial {

    /**
     * 期数
     */
    @ApiModelProperty("期数")
    @JsonProperty
    private Integer termNo;
    /**
     * 还款日
     */
    @ApiModelProperty("还款日")
    @JsonProperty
    private Date repaymentDate;
    /**
     * 原始总金额
     */
    @ApiModelProperty("原始总金额")
    @JsonProperty
    private Integer originalTotalAmount;
    /**
     * 原始本金
     */
    @ApiModelProperty("原始本金")
    @JsonProperty
    private Integer originalPrincipal;
    /**
     * 原始利息
     */
    @ApiModelProperty("原始利息")
    @JsonProperty
    private Integer originalInterest;
    /**
     * 原始担保费
     */
    @ApiModelProperty("原始担保费")
    @JsonProperty
    private Integer originalGuaranteeFee;
    /**
     * 应还总金额
     */
    @ApiModelProperty("应还总金额")
    @JsonProperty
    private Integer totalAmount;
    /**
     * 应还本金
     */
    @ApiModelProperty("应还本金")
    @JsonProperty
    private Integer principal;
    /**
     * 应还利息
     */
    @ApiModelProperty("应还利息")
    @JsonProperty
    private Integer interest;
    /**
     * 应还担保费
     */
    @ApiModelProperty("应还担保费")
    @JsonProperty
    private Integer guaranteeFee;
    /**
     * 优惠利息
     */
    @ApiModelProperty("优惠利息")
    @JsonProperty
    private Integer couponInterest;
    /**
     * 优惠担保费
     */
    @ApiModelProperty("优惠担保费")
    @JsonProperty
    private Integer couponGuaranteeFee;
    /**
     * 调整本金
     */
    @ApiModelProperty("调整本金")
    @JsonProperty
    private Integer adjustPrincipal;
    /**
     * 调整利息
     */
    @ApiModelProperty("调整利息")
    @JsonProperty
    private Integer adjustInterest;
    /**
     * 调整担保费
     */
    @ApiModelProperty("调整担保费")
    @JsonProperty
    private Integer adjustGuaranteeFee;
}
