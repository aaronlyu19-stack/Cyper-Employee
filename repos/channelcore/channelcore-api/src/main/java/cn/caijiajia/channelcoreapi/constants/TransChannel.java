package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发码渠道
 *
 * @author 黄士民
 * @date 2025/2/13 10:11
 */
@Getter
@AllArgsConstructor
public enum TransChannel {

    /**
     * 还呗绑卡系统
     */
    PAYMENT("还呗绑卡系统"),
    /**
     * 还呗动码系统
     */
    VCODE("还呗动码系统"),
    ;

    private final String desc;
}
