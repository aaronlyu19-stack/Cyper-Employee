package cn.caijiajia.channelcore.difference.didi.enums;

import lombok.Getter;

@Getter
public enum DidiContractTypeEnum {

    CREDIT("授信申请(信贷)"),
    APPLY("支用申请(信贷)"),
    CHANGE_CARD("换绑卡页面(信贷)");

    DidiContractTypeEnum(String desc) {
        this.desc = desc;
    }

    private String desc;
}
