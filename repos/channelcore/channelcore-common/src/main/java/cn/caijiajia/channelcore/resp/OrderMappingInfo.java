package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 订单映射关系
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/7/19
 */
@Getter
@Setter
@ApiModel("订单映射关系")
public class OrderMappingInfo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("渠道订单号")
    private String channelOrderNo;
}
