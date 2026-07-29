package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname CardOperateTypeEnum
 * @Description 卡操作类型枚举
 */
@Getter
@AllArgsConstructor
public enum CardOperateTypeEnum {
    BIND("绑卡"),
    UNBIND("解绑卡"),
;
    private String describe;
}