package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LimitChangeEnum {
    UP("提额"),
    DOWN("降额");

    private String describe;
}