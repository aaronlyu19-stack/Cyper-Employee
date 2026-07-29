package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author handian
 * @Date 2021/12/6 11:42
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单信息查询响应")
public class QueryOrderInfoResp {

    @ApiModelProperty(value = "订单信息列表")
    private List<OrderInfoBo> orderInfoBos;
}
