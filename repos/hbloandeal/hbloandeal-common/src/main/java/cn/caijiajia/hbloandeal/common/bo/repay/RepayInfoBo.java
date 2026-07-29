package cn.caijiajia.hbloandeal.common.bo.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.bo.repay
 * @date:2020/8/26
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayInfoBo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("分期号")
    private Integer stageNo;
}
