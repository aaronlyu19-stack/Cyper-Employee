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
public enum HtjrVerifyResult {
    PASS("直接发起借款、还款"),
    REFUSE("不允许借款、还款"),
    VERIFY("鉴权后后可借款、还款"),
    ;
    private String desc;
}
