package cn.caijiajia.hbloandeal.repay.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Set;

/**
 * 功能描述：为成功获取账单bo
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/5/28 11:14 上午
 */


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingPageUnloadBo {


    @ApiModelProperty("未加载订单信息")
    private Set<String> unloadOrders;

    @ApiModelProperty("未加载分期信息")
    private Set<String> unloadPlans;
}
