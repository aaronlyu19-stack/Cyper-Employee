package cn.caijiajia.feecalculator.common.req.adjust.order;

import cn.caijiajia.feecalculator.common.bo.AdjustOrderBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-17 16:59
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReduceFeeAdjustReq {

    @NotNull
    @Valid
    @ApiModelProperty("订单信息列表")
    private List<AdjustOrderBo> orderBoList;


}
