package cn.caijiajia.user.common.channeluser.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 渠道用户修改手机号请求
 * @author : claude
 * @date : 2025/10/29
 */
@Data
public class ChannelChangeMobileReq {
    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String uid;

    /**
     * 新手机号
     */
    @NotBlank(message = "新手机号不能为空")
    private String newMobile;
}
