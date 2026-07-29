package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鉴权场景
 *
 * @author wuxiaoxing
 * @date 2024/7/4 17:49
 */
@Getter
@AllArgsConstructor
public enum HtjrVerifySceneType {
    LOAN("借款"),
    REPAY("还款"),
    ;
    private String desc;
}
