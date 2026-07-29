package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangxin
 * @date 2020-03-02 16:40
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayOffPlanBo {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

}
