package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <pre>
 * 还款订单
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款订单")
@Accessors(chain = true)
public class RepayIncomeLoan {
    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    @JsonProperty
    private String billNo;
    /**
     * 还款分期列表
     */
    @Valid
    @ApiModelProperty("还款分期列表")
    @NotEmpty(message = "还款分期列表不能为空")
    @JsonProperty
    private List<RepayIncomeTerm> repayIncomeTermList;

    @Valid
    @ApiModelProperty("还款回灌明细")
    @JsonProperty
    private List<RepayTermRecharge> repayTermRechargeList;

}
