package cn.caijiajia.hbloandeal.common.bo.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * by订单号还账期制bo
 * @date 2023/12/25
 * @author cyt
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillByOrderBo {

    @ApiModelProperty("订单号")
    private String orderNo;
}
