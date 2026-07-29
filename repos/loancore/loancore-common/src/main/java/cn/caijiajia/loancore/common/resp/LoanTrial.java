package cn.caijiajia.loancore.common.resp;

import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 试算订单
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/15
 */
@Getter
@Setter
@ApiModel("试算订单")
@Accessors(chain = true)
public class LoanTrial {

    /**
     * 订单年化利率(通过核心接口获取最终定价)
     */
    @ApiModelProperty("订单年化利率(通过核心接口获取最终定价)")
    @JsonProperty
    private BigDecimal interestRate;
    /**
     * APR口径年化利率(名义年化)
     */
    @ApiModelProperty("APR口径年化利率(名义年化)")
    @JsonProperty
    private BigDecimal aprIntRate;
    /**
     * 总金额
     */
    @ApiModelProperty("总金额")
    @JsonProperty
    private Integer totalAmt;
    /**
     * 总本金
     */
    @ApiModelProperty("总本金")
    @JsonProperty
    private Integer totalPrincipal;
    /**
     * 总利息
     */
    @ApiModelProperty("总利息")
    @JsonProperty
    private Integer totalInterest;
    /**
     * 总担保费
     */
    @ApiModelProperty("总担保费")
    @JsonProperty
    private Integer totalGuaranteeFee;
    /**
     * 总优惠金额
     */
    @ApiModelProperty("总优惠金额")
    @JsonProperty
    private Integer totalCouponAmt;
    /**
     * 总调整金额
     */
    @ApiModelProperty("总调整金额")
    @JsonProperty
    private Integer totalAdjAmt;
    /**
     * 还款计划列表
     */
    @ApiModelProperty("还款计划列表")
    @JsonProperty
    private List<TermTrial> termList;
    /**
     * 联合贷子借据信息
     */
    @ApiModelProperty("联合贷子借据信息")
    @JsonProperty
    private List<JointSubLoanTrial> jointSubLoanTrialList;
}
