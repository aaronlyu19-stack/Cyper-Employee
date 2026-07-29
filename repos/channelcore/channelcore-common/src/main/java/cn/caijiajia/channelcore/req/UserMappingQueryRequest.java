package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;

/**
 * <pre>
 * 用户映射关系查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/7/19
 */
@Getter
@Setter
@ApiModel("用户映射关系查询请求")
public class UserMappingQueryRequest {

    @ApiModelProperty("渠道: SHHB(还呗)")
    @NotEmpty(message = "渠道不能为空")
    private String channel;

    @ApiModelProperty("渠道用户id")
    private String cuid;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("是否查询订单映射: Y(是),N(否)")
    private String queryOrderMapping;
}
