package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RepayTrialStatusEnum {
    FAIL("试算失败"),
    SUCCESS("试算成功");

    private String describe;
}