package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.user.CloseStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 获取融担渠道还款计划
 *
 * @author shaowei.duan
 * @date 2025/7/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class UserCloseRegisterResponse extends BaseResp {

    @ApiModelProperty("用户注销状态枚举")
    private CloseStatusEnum status;
}
