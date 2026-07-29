package cn.caijiajia.user.zhx.domain;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.util.Date;

/**
 * 用户短信记录
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity(name = "zhx_user_sms_record")
public class ZhxUserSmsRecord {
    /**
     * 自增长ID
     */
    @Id
    @Column(name = "id")
    private long id;
    /**
     * 用户ID，唯一标识
     */
    @Column(name = "uid")
    private String uid;
    /**
     * 消息ID
     */
    @Column(name = "msg_id")
    private String msgId;
    /**
     * 手机号，敏感字段
     */
    @Column(name = "mobile")
    private String mobile;
    /**
     * 手机号MD5
     */
    @Column(name = "mobile_md5")
    private String mobileMd5;
    /**
     * 模板编码
     */
    @Column(name = "template_code")
    private String templateCode;

    /**
     * 模板内容
     */
    @Column(name = "template_content")
    private String templateContent;

    /**
     * 短信内容
     */
    @Column(name = "content")
    private String content;

    /**
     * 发送时间
     */
    @Column(name = "sent_at")
    private Date sentAt;

    /**
     * 发送状态
     */
    @Column(name = "sent_status")
    private String sentStatus;

    /**
     * 触达状态
     */
    @Column(name = "touch_status")
    private String touchStatus;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private Date updatedAt;
}
