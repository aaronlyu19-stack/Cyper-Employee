package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款试算状态
 *
 * @author liuchenglong
 * @date 2025-02-20 14:24
 */
@Getter
@AllArgsConstructor
public enum LendTrialStatus {

    FAIL("试算失败"),
    SUCCESS("试算成功"),
    ;
    private final String message;
}
