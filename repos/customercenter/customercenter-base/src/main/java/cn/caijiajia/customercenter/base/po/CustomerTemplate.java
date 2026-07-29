package cn.caijiajia.customercenter.base.po;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：客户信息模版表数据表操作mapper
 *
 * @author 刘豪
 * @date 2024/4/30 16:06
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "customer_template_properties")
public class CustomerTemplate {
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
     * 信息字段编码
     */
    private String code;
    /**
     * 信息字段名称
     */
    private String name;
    /**
     * 信息分类， 基本信息， 联系人信息， 工作信息， 地址信息
     */
    private String templateType;
    /**
     * 信息分级
     */
    private String level;
    /**
     * 信息含义
     */
    private String description;
    /**
     * 是否区分渠道
     */
    @Column(name = "is_channel_diff")
    private Boolean channelDiff;
    /**
     * 实名后必填
     */
    @Column(name = "is_required_after_real_named")
    private Boolean requiredAfterRealNamed;
    /**
     * 客户编号唯一
     */
    @Column(name = "is_customer_no_unique")
    private Boolean customerNoUnique;
    /**
     * 来源部门
     */
    private String maintenanceDepartment;
    /**
     * 枚举值要求
     */
    @Column(name = "is_enum_data_required")
    private Boolean enumDataRequired;
    /**
     * 最大更新频率（每天）
     */
    private Integer updateLimit;

    /**
     * 字段上报类型
     */
    private String reportType;
    /**
     * 是否敏感数据
     */
    @Column(name = "is_sensitive_data")
    private Boolean sensitiveData;
    /**
     * 敏感数据等级
     */
    private String sensitiveDataLevel;
    /**
     * 关联取值输入项Key
     */
    private String featureKey;
    /**
     * 输入项说明
     */
    private String featureKeyDescription;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 创建人UID
     */
    private String createdUid;
    /**
     * 更新人UID
     */
    private String updatedUid;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
