package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鉴权结果
 *
 * @author wuxiaoxing
 * @date 2024/7/4 17:49
 */
@Getter
@AllArgsConstructor
public enum LimitType {
    CIRCLE("循环额度"),
    UNCIRCLE("非循环额度"),
    ;
    private String desc;
}
