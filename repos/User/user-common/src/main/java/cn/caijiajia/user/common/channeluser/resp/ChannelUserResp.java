package cn.caijiajia.user.common.channeluser.resp;

import lombok.Data;

import java.util.Date;

/**
 * 渠道用户响应
 * @author : claude
 * @date : 2025/10/29
 */
@Data
public class ChannelUserResp {
    /**
     * 用户ID
     */
    private String uid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 手机号MD5
     */
    private String mobileMd5;

    /**
     * 用户状态
     */
    private String status;

    /**
     * 用户是否可用
     */
    private Boolean userAvailable;

    /**
     * 注册时间
     */
    private Date registerAt;

    /**
     * 注销时间
     */
    private Date closeAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
