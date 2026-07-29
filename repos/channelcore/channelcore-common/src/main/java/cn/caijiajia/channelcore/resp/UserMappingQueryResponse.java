package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 用户映射关系查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/7/19
 */
@Getter
@Setter
@ApiModel("用户映射关系查询响应")
public class UserMappingQueryResponse {

    @ApiModelProperty("渠道用户id")
    private String cuid;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("订单映射关系列表")
    private List<OrderMappingInfo> orderMappingInfoList;
}
