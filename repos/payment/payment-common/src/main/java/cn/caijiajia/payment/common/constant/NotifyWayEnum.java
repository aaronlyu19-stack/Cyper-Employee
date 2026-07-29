package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 通知方式
 */
@Getter
public enum NotifyWayEnum {

    DINGDING("钉钉通知"),
    ;

    private String desc;

    NotifyWayEnum(String desc) {
        this.desc = desc;
    }
}
