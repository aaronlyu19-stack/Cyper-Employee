package cn.caijiajia.customercenter.operation.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：敏感信息访问日志表
 *
 * @author 刘豪
 * @date 2024/4/30 16:18
 */
@Getter
@Setter
@Table(name = "sensitive_access_log")
public class SensitiveAccessLog {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 客户UID
     */
    private String uid;
    /**
     * 内部访问用户UID
     */
    private String accessUid;
    /**
     * 访问BPM工单
     */
    private String accessBpm;
    /**
     * 访问说明
     */
    private String description;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
