
package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款来源
 * 1:API还款 (嘉银测发起的)
 * 2.渠道还款
 */
@Getter
@AllArgsConstructor
public enum NwdRepaySource {
    /**
     * API还款
     */
    API(1, "API还款"),
    /**
     * 渠道还款
     */
    CHANNEL(2, "渠道还款");
    private final Integer code;
    private final String msg;

}
