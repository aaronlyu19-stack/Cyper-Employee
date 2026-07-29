package cn.caijiajia.feecalculator.common.req.adjust.order;


import cn.caijiajia.feecalculator.common.bo.AdjustTrialOrderBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-05-15 10:24
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdjustTrialReq {

    @ApiModelProperty("调账订单信息")
    @NotEmpty(message = "调账订单不能为空")
    @Valid
    private List<AdjustTrialOrderBo> adjustTrialOrderBos;

}
