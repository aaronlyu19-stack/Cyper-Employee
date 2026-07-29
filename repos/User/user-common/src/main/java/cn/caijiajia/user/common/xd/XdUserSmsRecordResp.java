package cn.caijiajia.user.common.xd;

import lombok.Data;

import java.util.Date;

/**
 * 用户短信记录返回对象
 */
@Data
public class XdUserSmsRecordResp {
    /**
     * id
     */
    private Long id;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 接收手机号
     */
    private String mobile;
    /**
     * 发送模版
     */
    private String templateCode;
    /**
     * 发送内容
     */
    private String content;
    /**
     * 发送状态
     */
    private String sentStatus;
    /**
     * 触达状态
     */
    private String touchStatus;
    /**
     * 发送时间
     */
    private Date sentAt;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
