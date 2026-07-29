package cn.caijiajia.hbloandeal.bo.enjoylend;

import lombok.Getter;

/**
 * Created by Terry on 2019/11/27.
 */
public enum CardType {
    PRIMARY("主卡片"), SECONDARY("次卡片"), NO_OPEN("账户未开通");

    CardType(String desc) {
        this.desc = desc;
    }

    @Getter
    private String desc;
}
