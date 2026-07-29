package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 离线撞库状态
 */
@Getter
@AllArgsConstructor
public enum OfflineAccessStatusEnum {
    INIT("初始化"),
    SUCCESS("成功"),
    REJECT("拒绝"),
    FAIL("失败"),
    ;


    private String desc;
}