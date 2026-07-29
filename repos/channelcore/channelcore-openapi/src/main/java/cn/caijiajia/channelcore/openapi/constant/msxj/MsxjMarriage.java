package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 婚姻
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjMarriage {

    MARRIAGE_1("1", "已婚"),
    MARRIAGE_2("2", "未婚"),
    MARRIAGE_4("4", "离婚"),
    MARRIAGE_5("5", "丧偶");

    private final String code;
    private final String msg;
}
