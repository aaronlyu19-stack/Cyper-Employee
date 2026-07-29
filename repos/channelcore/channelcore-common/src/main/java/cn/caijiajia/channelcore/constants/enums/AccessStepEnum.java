package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AccessStepEnum {

    ACCESS("准入环节"),
    CREDIT_APPLY("进件环节")
    ;

    private String desc;

}
