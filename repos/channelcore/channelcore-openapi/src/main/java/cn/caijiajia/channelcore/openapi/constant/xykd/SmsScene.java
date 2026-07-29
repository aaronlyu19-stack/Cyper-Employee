package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 短信发送场景
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
public enum SmsScene {
    /**
     * 交易鉴权场景
     */
    VERIFY,
    /**
     * 主动还款场景
     */
    REPAY,
    /**
     * 还款支持换卡时切换银行卡
     */
    REPAY_CHANGE,
    /**
     * 还款支持换卡时还款确认
     */
    REPAY_CONFIRM
    ;

    public static SmsScene valueFrom(String code) {
        return Arrays.stream(SmsScene.values())
                .filter(smsScene -> smsScene.name().equals(code))
                .findFirst()
                .orElse(null);
    }
}
