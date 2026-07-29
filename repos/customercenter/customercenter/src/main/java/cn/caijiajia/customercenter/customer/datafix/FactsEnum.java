package cn.caijiajia.customercenter.customer.datafix;

import lombok.Getter;

/**
 * facets 的枚举
 *
 * @author 付晓飞
 * @date 2025/4/2 09:41
 */
@Getter
public enum FactsEnum {

    /**
     * 输入类上下文key枚举
     */
    CHECK_DATA_INDEX_INPUT("check_data_index", "审核数据列表索引"),
    CUSTOMER_MAIN_INFO_INPUT("customer_main_info", "客户主信息"),
    CUSTOMER_CHECK_STOP_INPUT("customer_check_stop", "客户打标结束标识"),
    CUSTOMER_UID_INPUT("uid", "客户uid"),
    CUSTOMER_CREATED_TIME_INPUT("customer_created_time", "客户创建时间"),
    CUSTOMER_UPDATED_TIME_INPUT("customer_updated_time", "客户修改时间"),
    CUSTOMER_REALNAME_TIME_INPUT("customer_realname_time", "客户修改时间"),

    /**
     * 输出类上下文key枚举
     */
    CUSTOMER_MAIN_INFO_FIXED_OUTPUT("customer_main_info_fixed", "客户主信息"),
    CUSTOMER_ERROR_TAGS_OUTPUT("customer_error_tags", "客户异常标签"),
    CUSTOMER_ERROR_TAGS_FIXED_OUTPUT("customer_error_tags_fixed", "修复的客户异常数据标签"),
    CUSTOMER_ERROR_FIELDS_OUTPUT("customer_error_fields", "客户异常数据"),
    CUSTOMER_ERROR_FIELDS_FIXED_OUTPUT("customer_error_fields_fixed", "修复的客户异常数据"),
    ;

    FactsEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

    /**
     * key
     */
    private final String key;

    /**
     * 描述
     */
    private final String desc;
}
