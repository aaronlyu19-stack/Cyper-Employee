package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 职业烈性
 * @author wuxiaoxing
 * @date 2023/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum HtjrInterfaceCodeEnum {
    QUERY_LEND_CONDITION("queryLendCondition", "借款条件查询"),

    ;
    private final String code;
    private final String desc;

}

