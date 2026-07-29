package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.type.DeductType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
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
public class RepayLoan {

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
    private List<RepayTerm> repayTermList;

}
