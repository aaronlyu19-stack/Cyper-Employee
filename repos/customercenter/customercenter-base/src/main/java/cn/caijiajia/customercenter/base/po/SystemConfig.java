package cn.caijiajia.customercenter.base.po;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：系统约束枚举配置表
 *
 * @author 刘豪
 * @date 2024/4/30 16:11
 */
@Getter
@Setter
@Builder
@Table(name = "constraint_config")
public class SystemConfig {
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
     * 信息模板字段编
     */
    private String templateCode;
    /**
     * 信息编码，存储枚举Key
     */
    @Column(name = "constraint_key")
    private String key;
    /**
     * 信息名称, 存储枚举Name
     */
    private String name;
    /**
     * 配置分类,枚举的属性，如职业，收入，性别
     */
    private String templateType;
    /**
     * 启用状态， 0-启用，1-禁用
     */
    @Column(name = "is_enable")
    private Boolean enable;
    /**
     * 说明
     */
    private String description;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}

