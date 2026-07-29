package cn.caijiajia.user.channeluser.domain;

import lombok.Data;

import java.util.Date;

/**
 * 渠道用户表
 * @author : claude
 * @date : 2025/10/29
 */
@Data
public class ChannelUser {
    /**
     * 自增主键
     */
    private Long id;

    /**
     * UUID类型的用户ID
     */
    private String uid;

    /**
     * 合作渠道
     */
    private String channel;

    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 手机号的MD5值
     */
    private String mobileMd5;

    /**
     * channel和mobile的MD5值(用于唯一键)
     */
    private String channelMobileMd5;

    /**
     * 用户状态 NORMAL:正常状态|CLOSED:注销状态|CREATED:已创建|CHANGE_MOBILE:修改手机号
     */
    private String status;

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
