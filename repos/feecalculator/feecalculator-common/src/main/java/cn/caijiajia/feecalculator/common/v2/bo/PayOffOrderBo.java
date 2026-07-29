package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-02-26 21:03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayOffOrderBo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("分期号列表")
    private List<String> stagePlanNos;
}
