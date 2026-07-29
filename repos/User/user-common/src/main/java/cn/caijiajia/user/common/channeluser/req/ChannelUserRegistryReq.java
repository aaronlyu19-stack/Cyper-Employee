package cn.caijiajia.user.common.channeluser.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 渠道用户注册请求
 * @author : claude
 * @date : 2025/10/29
 */
@Data
public class ChannelUserRegistryReq {
    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    /**
     * 用户ID（非必填，不传则自动生成）
     */
    private String uid;
}
