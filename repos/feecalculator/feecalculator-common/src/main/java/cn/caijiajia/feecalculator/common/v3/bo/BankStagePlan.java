package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 资方回灌或/commonRepayTrial接口结果
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankStagePlan {

    @ApiModelProperty("分期号")
    @NotNull(message = "stageNo不能为空")
    private Integer stageNo;

    @ApiModelProperty("余额成分")
    @Valid
    private Map<ComponentsEnum, BankComponentAmount> componentAmountMap;

}