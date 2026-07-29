package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 撞库方式
 */
@Getter
@AllArgsConstructor
public enum AccessWayEnum {
    OFFLINE("离线"),
    ONLINE("线上"),

    ;

    private String desc;



}
