package cn.caijiajia.user.zhx.domain;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.util.Date;

/**
 * 用户实体类，包含用户的基本信息和状态。
 */
@Data
@Entity(name = "zhx_user")
public class ZhxUser {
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
     * 注册时间
     */
    @Column(name = "registered_at")
    private Date registeredAt;
    /**
     * 注销时间
     */
    @Column(name = "closed_at")
    private Date closedAt;
    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;
    /**
     * 更新人
     */
    @Column(name = "updated_by")
    private String updatedBy;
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
