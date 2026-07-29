package cn.caijiajia.channelcore.openapi.constant.lxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 短信场景
 * </pre>
 */
@Getter
@AllArgsConstructor
public enum SmsScene {
    /**
     * 借款短信
     */
    LEND("01"),
    /**
     * 还款短信
     */
    REPAY("02"),
    ;

    String code;

    public static SmsScene valueFrom(String code) {
        return Arrays.stream(SmsScene.values())
                .filter(smsScene -> smsScene.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
