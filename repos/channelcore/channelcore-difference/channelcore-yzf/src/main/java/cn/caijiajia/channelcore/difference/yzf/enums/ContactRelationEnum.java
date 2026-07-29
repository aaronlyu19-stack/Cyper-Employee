package cn.caijiajia.channelcore.difference.yzf.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContactRelationEnum {
    RELATION01("配偶"),
    RELATION02("父母"),
    RELATION03("子女"),
    RELATION04("兄弟"),
    RELATION05("姐妹"),
    RELATION06("朋友"),
    RELATION07("其他");
    private String desc;
}
