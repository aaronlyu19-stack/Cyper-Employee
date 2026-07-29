package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 实名认证状态
 *
 * @author liuchenglong
 * @date 2025-08-12 17:18
 */
@Getter
@AllArgsConstructor
public enum RealNameStatus {


    /**
     * 实名认证状态
     */
    NOT_NEED("不需要实名"),
    NEED("需要实名"),
    PROCESSING("实名中"),
    SUCCESS("实名成功"),
    FAIL("实名失败"),
    ;

    private final String desc;
}
