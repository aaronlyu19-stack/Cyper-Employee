package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.constants.enums.CloseStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户注销响应对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ApiModel("用户注销响应对象")
public class UserCloseResponse extends BaseResp {

    @ApiModelProperty("用户注销状态枚举")
    private CloseStatusEnum status;
}
