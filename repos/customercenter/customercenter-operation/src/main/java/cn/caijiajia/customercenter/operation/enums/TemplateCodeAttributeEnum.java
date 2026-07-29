package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：客户属性模板
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum TemplateCodeAttributeEnum {
    /**
     * 信息模版属性枚举
     */
    CODE("code", "信息字段编码"),
    NAME("name", "信息字段名称"),
    TEMPLATE_TYPE("templateType", "信息分类"),
    LEVEL("level", "信息分级"),
    DESCRIPTION("description", "信息含义"),
    CHANNEL_DIFF("channelDiff", "是否区分渠道信息"),
    REQUIRED_AFTER_REAL_NAMED("requiredAfterRealNamed", "实名后必填"),
    CUSTOMER_NO_UNIQUE("customerNoUnique", "客户编号唯一"),
    UPDATE_LIMIT("updateLimit", "每天最大更新频率"),
    SENSITIVE_DATA("sensitiveData", "是否敏感数据"),
    SENSITIVE_DATA_LEVEL("sensitiveDataLevel", "敏感数据等级"),
    IS_ENUM_DATA_REQUIRED("enumDataRequired", "枚举值要求"),
    ENUM_DATA("enumDatas", "枚举值"),
    MAINTENANCE_DEPARTMENT("maintenanceDepartment", "来源部门"),
    REPORT_TYPE("reportType", "上报类型"),
    FEATURE_KEY("featureKey", "特征码"),
    FEATURE_KEY_DESCRIPTION("featureKeyDescription", "特征码描述"),


    ;
    private final String code;
    private final String desc;


    /**
     * 根据code获取描述信息
     *
     * @param code 客户属性字段
     * @return 描述
     */
    public static String getDesc(String code) {
        for (TemplateCodeAttributeEnum templateCodeAttributeEnum : TemplateCodeAttributeEnum.values()) {
            if (templateCodeAttributeEnum.getCode().equals(code)) {
                return templateCodeAttributeEnum.getDesc();
            }
        }
        return code;
    }

}
