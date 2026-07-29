package cn.caijiajia.channelcore.constants.enums;

import lombok.Getter;

@Getter
public enum TradeModel {
    FBP("特定小贷放款"),
    NORMAL("标准放款");

    private final String desc;

    private TradeModel(String desc) {
        this.desc = desc;
    }
}
