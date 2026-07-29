package cn.caijiajia.channelcoreapi.constants.applycenter;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * tradengine 联系人类型枚举
 *
 * @author liuchenglong
 * @date 2025-10-16 17:30
 */
@Getter
@AllArgsConstructor
public enum TradEngineContactType {

    /**
     * 联系人类型：一般联系人、亲密联系人、紧急联系人
     */
    COMMON_CONTACT("一般联系人"),
    CLOSE_CONTACT("亲密联系人"),
    EMERGENCY_CONTACT("紧急联系人");

    /**
     * 联系人类型
     */
    private final String type;

}
