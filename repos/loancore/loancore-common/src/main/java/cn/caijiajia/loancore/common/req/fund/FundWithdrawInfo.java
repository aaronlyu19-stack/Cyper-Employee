package cn.caijiajia.loancore.common.req.fund;

import cn.caijiajia.loancore.common.req.WithdrawInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <pre>
 * 放款对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("放款对象")
public class FundWithdrawInfo extends WithdrawInfo {
    /**
     * 真实资金成本，资方配置
     */
    @ApiModelProperty("真实资金成本")
    @JsonProperty
    @NotNull(message = "真实资金成本")
    private BigDecimal realFundCostIntRate;

}
