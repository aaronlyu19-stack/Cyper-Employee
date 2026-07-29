package cn.caijiajia.customeroperation.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：
 *
 * @author 刘豪
 * @date 2024/5/1 15:40
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SystemConfigVo {
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 信息编码，存储枚举Key
     */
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
    private Boolean enable;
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
    private String createdAt;
    /**
     * 更新时间
     */
    private String updatedAt;
}
