package cn.caijiajia.hbloandeal.lend.v2.confirmlend;

import cn.caijiajia.hbloandeal.lend.v2.common.RiskResultNextStepEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shijiahui
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanRiskResultsResp {
    @ApiModelProperty("下一步")
    private RiskResultNextStepEnum nextStep;

    @ApiModelProperty("贷中风控拒绝跳转的H5引导链接")
    private String rejectedUrl;

    @ApiModelProperty("是否有风控审核结果")
    private Boolean riskResult;

}
