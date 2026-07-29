package cn.caijiajia.channelcore.difference.zhongan.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContactRelationEnum {
    RELATION01("1","父母"),
    RELATION02("2","配偶"),
    RELATION03("3","子女"),
    RELATION04("4","其他亲戚"),
    RELATION05("5","同事"),
    RELATION06("6","朋友");

    private String code;
    private String desc;
}
