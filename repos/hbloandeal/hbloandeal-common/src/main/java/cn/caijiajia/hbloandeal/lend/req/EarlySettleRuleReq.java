package cn.caijiajia.hbloandeal.lend.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 提前结清规则req
 *
 * @author cyt
 * @date 2023/06/29
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EarlySettleRuleReq{

    @ApiModelProperty("还款方式")
    @NotNull(message = "还款方式不能为空")
    private String repaymentWayType;

    @ApiModelProperty("借款生命周期")
    @NotNull(message = "借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户uid")
    @NotNull(message = "uid不能为空")
    private String uid;
}

