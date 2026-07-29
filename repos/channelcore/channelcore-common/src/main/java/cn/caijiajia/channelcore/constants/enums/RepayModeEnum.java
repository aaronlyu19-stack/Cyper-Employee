package cn.caijiajia.channelcore.constants.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum RepayModeEnum {
    SINGLE("按期顺序还款试算"),
    PAYOFF("提前结清"),
    MULTI("多期还款");

    private final String caption;
}
