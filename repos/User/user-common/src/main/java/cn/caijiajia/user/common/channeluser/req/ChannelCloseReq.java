package cn.caijiajia.user.common.channeluser.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 渠道用户注销请求
 * @author : claude
 * @date : 2025/10/29
 */
@Data
public class ChannelCloseReq {
    /**
     * 渠道
     */
    private String channel;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String uid;
}
